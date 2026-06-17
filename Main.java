import escrims.controller.ScrimmageController;
import escrims.domain.Equipo;
import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.Rango;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.command.GestorDeAcciones;
import escrims.domain.command.SwapJugadoresCommand;
import escrims.domain.event.DomainEventBus;
import escrims.domain.strategy.MatchmakingLatenciaStrategy;
import escrims.domain.strategy.MatchmakingRangoStrategy;
import escrims.facade.ScrimmageFacade;
import escrims.notification.NotificacionObserver;
import escrims.notification.NotificacionService;
import escrims.notification.factory.DevNotifierFactory;
import escrims.service.MatchmakingService;
import escrims.service.ScrimmageSchedulerService;
import escrims.service.ScrimmageService;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class Main {

    public static void main(String[] args) {

        separador("SETUP — Datos del dominio");

        // Juego y región
        Juego  cs2        = new Juego(1L, "CS2");
        Region sudamerica = new Region(1L, "Sudamérica", "SA", "sa.escrims.com");

        // Formato 3v3: 3 jugadores por equipo, 2 equipos = 6 cupos
        FormatoJuego formato3v3 = new FormatoJuego(1L, "3v3", 3, 2);

        // Rangos
        Rango plata   = new Rango(1L, "Plata",   0,    999);
        Rango oro     = new Rango(2L, "Oro",   1000,  1999);
        Rango platino = new Rango(3L, "Platino", 2000, 2999);
        RangoPermitido rangoPermitido = new RangoPermitido(plata, platino);

        // Roles
        Rol rifle   = new Rol(1L, "Rifle",   cs2);
        Rol soporte = new Rol(2L, "Soporte", cs2);

        // Organizador (no juega, solo crea el scrimmage)
        Usuario organizador = new Usuario(1L, "organizador", "org@escrims.com");
        organizador.verificarEmail();

        // 6 jugadores verificados con rango Oro en CS2 y latencia 40 ms
        List<Usuario> jugadores = new ArrayList<Usuario>();
        for (int i = 1; i <= 6; i++) {
            Usuario u = new Usuario(Long.valueOf(i + 1),
                                    "jugador" + i,
                                    "jugador" + i + "@escrims.com");
            u.verificarEmail();
            u.getPerfil().setJuegoPrincipal(cs2);
            u.getPerfil().actualizarRango(cs2, oro);
            u.getPerfil().actualizarLatenciaPromedio(40);
            jugadores.add(u);
        }

        // ── Infraestructura ──────────────────────────────────────────────────────
        separador("SETUP — Infraestructura");

        DevNotifierFactory      factory             = new DevNotifierFactory();
        NotificacionService     notificacionService = new NotificacionService(factory);
        DomainEventBus          eventBus            = new DomainEventBus();
        NotificacionObserver    observer            = new NotificacionObserver(notificacionService);
        eventBus.agregarObserver(observer);

        ScrimmageService        scrimmageService    = new ScrimmageService(eventBus);
        MatchmakingService      matchmakingService  = new MatchmakingService(
                                                          new MatchmakingRangoStrategy());
        ScrimmageSchedulerService schedulerService  = new ScrimmageSchedulerService(
                                                          scrimmageService);
        GestorDeAcciones        gestor              = new GestorDeAcciones();

        ScrimmageFacade facade = new ScrimmageFacade(
            scrimmageService, matchmakingService,
            notificacionService, schedulerService, gestor
        );
        ScrimmageController controller = new ScrimmageController(facade);

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 1: Crear scrimmage");

        Scrimmage scrimmage = controller.crearScrimmage(
            6, formato3v3, sudamerica, 100,
            LocalDateTime.now().plusHours(2), 60,
            cs2, rangoPermitido, organizador
        );
        System.out.println("Estado actual: " + scrimmage.obtenerEstado().obtenerNombre());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 2: Postulaciones (6 usuarios)");
        // Al 6to postulante el lobby se completa → STATE → OBSERVER → ADAPTER

        for (int i = 0; i < 6; i++) {
            Rol rolElegido = (i % 2 == 0) ? rifle : soporte;
            controller.postularse(scrimmage.getId(), jugadores.get(i), rolElegido);
        }
        System.out.println("Estado actual: " + scrimmage.obtenerEstado().obtenerNombre());
        System.out.println("Jugadores en scrimmage: " + scrimmage.obtenerCantidadJugadores());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 3: Confirmaciones");
        // Al último jugador el estado pasa a Confirmado

        for (Usuario jugador : jugadores) {
            controller.confirmarParticipacion(scrimmage.getId(), jugador);
        }
        System.out.println("Estado actual: " + scrimmage.obtenerEstado().obtenerNombre());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 4: Command — Swap de jugadores");

        List<Equipo> equipos   = scrimmage.getEquipos();
        Equipo       equipoAzul = equipos.get(0);  // Equipo AZUL
        Equipo       equipoRojo = equipos.get(1);  // Equipo ROJO

        Usuario jugadorAzul = equipoAzul.obtenerJugadores().get(0);
        Usuario jugadorRojo = equipoRojo.obtenerJugadores().get(0);

        System.out.println("Antes del swap:");
        System.out.println("  " + equipoAzul.getNombre() + ": " + equipoAzul.obtenerJugadores());
        System.out.println("  " + equipoRojo.getNombre() + ": " + equipoRojo.obtenerJugadores());

        SwapJugadoresCommand swap = new SwapJugadoresCommand(
            jugadorAzul, jugadorRojo, equipoAzul, equipoRojo
        );
        controller.ejecutarAccion(swap, scrimmage);

        System.out.println("Después del swap:");
        System.out.println("  " + equipoAzul.getNombre() + ": " + equipoAzul.obtenerJugadores());
        System.out.println("  " + equipoRojo.getNombre() + ": " + equipoRojo.obtenerJugadores());

        System.out.println("¿Puede deshacer? " + gestor.puedeDeshacer());
        controller.deshacerAccion(scrimmage);

        System.out.println("Después del undo:");
        System.out.println("  " + equipoAzul.getNombre() + ": " + equipoAzul.obtenerJugadores());
        System.out.println("  " + equipoRojo.getNombre() + ": " + equipoRojo.obtenerJugadores());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 5: Iniciar scrimmage");

        controller.iniciarScrimmage(scrimmage.getId());
        System.out.println("Estado actual: " + scrimmage.obtenerEstado().obtenerNombre());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 6: Finalizar scrimmage");

        controller.finalizarScrimmage(scrimmage.getId());
        System.out.println("Estado actual: " + scrimmage.obtenerEstado().obtenerNombre());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 7: Cambio de estrategia de matchmaking");

        matchmakingService.cambiarEstrategia(new MatchmakingLatenciaStrategy());
        List<Usuario> aptos = matchmakingService.emparejar(jugadores, scrimmage);
        System.out.println("Jugadores aptos según nueva estrategia: " + aptos.size());

        // ════════════════════════════════════════════════════════════════════════
        separador("DEMO 8: Strategy filtra candidato no apto");

        // Candidato con rango Bronce (fuera del rango permitido Plata-Platino)
        // y latencia 200 ms (supera el latenciaMax de 100 ms del scrimmage)
        Rango bronce = new Rango(4L, "Bronce", 0, 499);
        Usuario noApto = new Usuario(99L, "noApto", "noapto@escrims.com");
        noApto.verificarEmail();
        noApto.getPerfil().setJuegoPrincipal(cs2);
        noApto.getPerfil().actualizarRango(cs2, bronce);
        noApto.getPerfil().actualizarLatenciaPromedio(200);

        // Lista mixta: 6 jugadores originales + 1 no apto = 7 candidatos
        List<Usuario> candidatosMixtos = new ArrayList<Usuario>(jugadores);
        candidatosMixtos.add(noApto);
        System.out.println("Candidatos totales: " + candidatosMixtos.size()
                           + " (6 aptos + 1 no apto)");
        System.out.println("  No apto -> rango: " + bronce.getNombre()
                           + ", latencia: " + noApto.getPerfil().getLatenciaPromedio() + " ms");

        // Rango permitido del scrimmage: Plata (0-999) a Platino (2000-2999)
        // Bronce (0-499): valorMMRMax=499 <= 2999 pero valorMMRMin=0 >= 0 => SI entra...
        // Espera: Bronce tiene MMR 0-499. Plata tiene MMR 0-999.
        // estaDentroDelRango(plata, platino): 0 >= 0 && 499 <= 2999 => true
        // Para diferenciarlo claramente usamos rango Diamante (fuera por arriba)
        Rango diamante = new Rango(5L, "Diamante", 3000, 3999);
        noApto.getPerfil().actualizarRango(cs2, diamante);
        System.out.println("  (ajustado a Diamante 3000-3999 para quedar fuera del rango)");

        System.out.println("\n-- MatchmakingRangoStrategy --");
        matchmakingService.cambiarEstrategia(new MatchmakingRangoStrategy());
        List<Usuario> aptosRango = matchmakingService.emparejar(candidatosMixtos, scrimmage);
        System.out.println("  Entraron: " + aptosRango.size()
                           + " | Excluidos: " + (candidatosMixtos.size() - aptosRango.size()));
        System.out.println("  noApto incluido: " + aptosRango.contains(noApto));

        System.out.println("\n-- MatchmakingLatenciaStrategy --");
        // Restablecer rango a oro para que solo falle por latencia
        noApto.getPerfil().actualizarRango(cs2, oro);
        System.out.println("  (rango de noApto restablecido a Oro, solo falla por latencia 200ms)");
        matchmakingService.cambiarEstrategia(new MatchmakingLatenciaStrategy());
        List<Usuario> aptosLatencia = matchmakingService.emparejar(candidatosMixtos, scrimmage);
        System.out.println("  Entraron: " + aptosLatencia.size()
                           + " | Excluidos: " + (candidatosMixtos.size() - aptosLatencia.size()));
        System.out.println("  noApto incluido: " + aptosLatencia.contains(noApto));

        separador("FIN DEL DEMO");
    }

    private static void separador(String titulo) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + titulo);
        System.out.println("=".repeat(60));
    }
}
