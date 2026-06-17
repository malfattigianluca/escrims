import escrims.controller.ScrimmageController;
import escrims.domain.BusquedaScrimmage;
import escrims.domain.AlertaScrimmage;
import escrims.domain.Equipo;
import escrims.domain.Estadistica;
import escrims.domain.FormatoJuego;
import escrims.domain.ReporteConducta;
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
import escrims.domain.strategy.MatchmakingHistorialStrategy;
import escrims.domain.strategy.MatchmakingLatenciaStrategy;
import escrims.domain.strategy.MatchmakingRangoStrategy;
import escrims.domain.strategy.MatchmakingStrategy;
import escrims.facade.ScrimmageFacade;
import escrims.notification.AlertaScrimmageObserver;
import escrims.notification.NotificacionObserver;
import escrims.notification.NotificacionService;
import escrims.notification.factory.DevNotifierFactory;
import escrims.notification.factory.ProdNotifierFactory;
import escrims.service.MatchmakingService;
import escrims.service.ScrimmageSchedulerService;
import escrims.service.ScrimmageService;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.Scanner;

public class Main {

    // ── Infraestructura ───────────────────────────────────────────────────────
    static ScrimmageController     controller;
    static MatchmakingService      matchmakingService;
    static GestorDeAcciones        gestor;
    static AlertaScrimmageObserver alertaObserver;

    // ── Datos del dominio ─────────────────────────────────────────────────────
    static List<Usuario>                  usuarios                = new ArrayList<Usuario>();
    static List<Scrimmage>                scrimmages              = new ArrayList<Scrimmage>();
    static Map<Long, List<Estadistica>>   estadisticasPorScrimmage = new HashMap<Long, List<Estadistica>>();
    static List<ReporteConducta>          reportes                = new ArrayList<ReporteConducta>();

    static Juego  cs2;
    static Juego  valorant;
    static Region sudamerica;
    static Region norteamerica;

    static FormatoJuego f1v1;
    static FormatoJuego f2v2;
    static FormatoJuego f3v3;
    static FormatoJuego f5v5;

    static Rango hierro;
    static Rango plata;
    static Rango oro;
    static Rango platino;
    static Rango diamante;
    static Rango radiant;

    static Rol rifleCS2;
    static Rol soporteCS2;
    static Rol sniperCS2;
    static Rol duelistVal;
    static Rol controllerVal;
    static Rol initiatorVal;

    // ═════════════════════════════════════════════════════════════════════════
    public static void main(String[] args) {
        sep("eScrims — Organizador de Scrimmages Competitivos");
        inicializarInfraestructura();
        cargarDataset();
        sep("Sistema listo | " + usuarios.size() + " usuarios | "
            + scrimmages.size() + " scrimmages cargados");

        Scanner sc = new Scanner(System.in);
        boolean activo = true;
        while (activo) {
            mostrarMenu();
            int op = leerInt(sc, "Opcion: ");
            System.out.println();
            activo = ejecutarOpcion(op, sc);
        }
        sc.close();
        System.out.println("Hasta la proxima!");
    }

    // ── Inicializacion de infraestructura ─────────────────────────────────────
    static void inicializarInfraestructura() {
        ProdNotifierFactory factory         = new ProdNotifierFactory();
        NotificacionService   notifSvc    = new NotificacionService(factory);
        DomainEventBus        eventBus    = new DomainEventBus();
        NotificacionObserver  observer    = new NotificacionObserver(notifSvc);
        alertaObserver                    = new AlertaScrimmageObserver();
        eventBus.agregarObserver(observer);
        eventBus.agregarObserver(alertaObserver);

        ScrimmageService          scrimmSvc = new ScrimmageService(eventBus);
        matchmakingService                  = new MatchmakingService(new MatchmakingRangoStrategy());
        ScrimmageSchedulerService schedSvc  = new ScrimmageSchedulerService(scrimmSvc);
        gestor                              = new GestorDeAcciones();

        ScrimmageFacade facade = new ScrimmageFacade(
            scrimmSvc, matchmakingService, notifSvc, schedSvc, gestor
        );
        controller = new ScrimmageController(facade);
    }

    // ── Dataset amplio ────────────────────────────────────────────────────────
    static void cargarDataset() {

        // Juegos
        cs2      = new Juego(1L, "CS2");
        valorant = new Juego(2L, "Valorant");

        // Regiones
        sudamerica   = new Region(1L, "Sudamerica",   "SA", "sa.escrims.com");
        norteamerica = new Region(2L, "Norteamerica", "NA", "na.escrims.com");

        // Formatos
        f1v1 = new FormatoJuego(1L, "1v1", 1, 2);
        f2v2 = new FormatoJuego(2L, "2v2", 2, 2);
        f3v3 = new FormatoJuego(3L, "3v3", 3, 2);
        f5v5 = new FormatoJuego(4L, "5v5", 5, 2);

        // Rangos (MMR)
        hierro   = new Rango(1L, "Hierro",   0,    499);
        plata    = new Rango(2L, "Plata",  500,    999);
        oro      = new Rango(3L, "Oro",   1000,   1999);
        platino  = new Rango(4L, "Platino", 2000, 2999);
        diamante = new Rango(5L, "Diamante", 3000, 3999);
        radiant  = new Rango(6L, "Radiant",  4000, 9999);

        // Roles CS2
        rifleCS2   = new Rol(1L, "Rifle",   cs2);
        soporteCS2 = new Rol(2L, "Soporte", cs2);
        sniperCS2  = new Rol(3L, "Sniper",  cs2);

        // Roles Valorant
        duelistVal    = new Rol(4L, "Duelist",    valorant);
        controllerVal = new Rol(5L, "Controller", valorant);
        initiatorVal  = new Rol(6L, "Initiator",  valorant);

        // ── Usuarios ──────────────────────────────────────────────────────────
        // 1. Organizador (crea scrimmages)
        Usuario org = mkUsuario(1L,  "organizador",   "malfattigianluca7+org@gmail.com",      cs2,     platino, 30,  true);

        // 2-7. Jugadores de CS2 (verificados, buena reputacion)
        Usuario u2  = mkUsuario(2L,  "AlphaWolf",     "malfattigianluca7+alpha@gmail.com",    cs2,     oro,     45,  true);
        Usuario u3  = mkUsuario(3L,  "NightStar",     "malfattigianluca7+night@gmail.com",    cs2,     platino, 60,  true);
        Usuario u4  = mkUsuario(4L,  "ZeroHour",      "malfattigianluca7+zero@gmail.com",     cs2,     oro,     35,  true);
        Usuario u5  = mkUsuario(5L,  "IceBreaker",    "malfattigianluca7+ice@gmail.com",      cs2,     plata,   80,  true);
        Usuario u6  = mkUsuario(6L,  "ThunderX",      "malfattigianluca7+thunder@gmail.com",  cs2,     oro,     55,  true);
        Usuario u7  = mkUsuario(7L,  "CrimsonK",      "malfattigianluca7+crimson@gmail.com",  cs2,     platino, 40,  true);

        // 8-10. Jugadores de Valorant (verificados, buena reputacion)
        Usuario u8  = mkUsuario(8L,  "ValoQueen",     "malfattigianluca7+vq@gmail.com",       valorant, platino, 50, true);
        Usuario u9  = mkUsuario(9L,  "EchoStrike",    "malfattigianluca7+echo@gmail.com",     valorant, diamante,70, true);
        Usuario u10 = mkUsuario(10L, "ShadowVal",     "malfattigianluca7+shadow@gmail.com",   valorant, oro,     45, true);

        // 11. Jugador CS2 con rango Diamante (fuera de rango en scrimmages Plata-Platino)
        Usuario rankOutlier = mkUsuario(11L, "GodTier",   "malfattigianluca7+god@gmail.com",    cs2, diamante, 40, true);

        // 12. Jugador CS2 con alta latencia (falla filtro de latencia)
        Usuario lagg = mkUsuario(12L, "LaggingGuy", "malfattigianluca7+lagg@gmail.com",   cs2, oro,   250, true);

        // 13. Jugador CS2 con strikes (TrustFactor MEDIO tras 3 strikes)
        Usuario tilted = mkUsuario(13L, "TiltedPlayer", "malfattigianluca7+tilted@gmail.com", cs2, oro, 60, true);
        tilted.getReputacion().registrarStrike();
        tilted.getReputacion().registrarStrike();
        tilted.getReputacion().registrarStrike();

        // 14. Jugador con TrustFactor BAJO (4 strikes → excluido por HistorialStrategy)
        Usuario toxic = mkUsuario(14L, "ToxicUser",  "malfattigianluca7+toxic@gmail.com",  cs2, oro,  60, true);
        toxic.getReputacion().registrarStrike();
        toxic.getReputacion().registrarStrike();
        toxic.getReputacion().registrarStrike();
        toxic.getReputacion().registrarStrike();

        // 15. Usuario sin verificar (no puede postularse)
        Usuario ghost = new Usuario(15L, "Ghost", "malfattigianluca7+ghost@gmail.com");
        ghost.getPerfil().setJuegoPrincipal(cs2);
        ghost.getPerfil().actualizarRango(cs2, oro);
        ghost.getPerfil().actualizarLatenciaPromedio(50);

        usuarios.add(org);
        usuarios.add(u2);
        usuarios.add(u3);
        usuarios.add(u4);
        usuarios.add(u5);
        usuarios.add(u6);
        usuarios.add(u7);
        usuarios.add(u8);
        usuarios.add(u9);
        usuarios.add(u10);
        usuarios.add(rankOutlier);
        usuarios.add(lagg);
        usuarios.add(tilted);
        usuarios.add(toxic);
        usuarios.add(ghost);

        // ── Scrimmages ────────────────────────────────────────────────────────
        // Scrim 1: CS2 3v3 SA | Plata-Platino | lat max 100 ms  (6 cupos)
        Scrimmage s1 = controller.crearScrimmage(
            6, f3v3, sudamerica, 100,
            LocalDateTime.now().plusHours(2), 60,
            cs2, new RangoPermitido(plata, platino), org
        );

        // Scrim 2: CS2 1v1 SA | Oro-Diamante  | lat max 80 ms   (2 cupos)
        Scrimmage s2 = controller.crearScrimmage(
            2, f1v1, sudamerica, 80,
            LocalDateTime.now().plusHours(3), 30,
            cs2, new RangoPermitido(oro, diamante), org
        );

        // Scrim 3: Valorant 2v2 NA | Plata-Diamante | lat max 150 ms (4 cupos)
        Scrimmage s3 = controller.crearScrimmage(
            4, f2v2, norteamerica, 150,
            LocalDateTime.now().plusHours(1), 45,
            valorant, new RangoPermitido(plata, diamante), org
        );

        // Scrim 4: CS2 5v5 SA | abierto (Hierro-Radiant) | lat max 200 ms (10 cupos)
        Scrimmage s4 = controller.crearScrimmage(
            10, f5v5, sudamerica, 200,
            LocalDateTime.now().plusHours(4), 90,
            cs2, new RangoPermitido(hierro, radiant), org
        );

        scrimmages.add(s1);
        scrimmages.add(s2);
        scrimmages.add(s3);
        scrimmages.add(s4);
    }

    static Usuario mkUsuario(Long id, String username, String email,
                              Juego juego, Rango rango, int latencia, boolean verificado) {
        Usuario u = new Usuario(id, username, email);
        if (verificado) u.verificarEmail();
        u.getPerfil().setJuegoPrincipal(juego);
        u.getPerfil().actualizarRango(juego, rango);
        u.getPerfil().actualizarLatenciaPromedio(latencia);
        return u;
    }

    // ── Menu ──────────────────────────────────────────────────────────────────
    static void mostrarMenu() {
        System.out.println("\n" + "-".repeat(56));
        System.out.println("  MENU ESCRIMS");
        System.out.println("-".repeat(56));
        System.out.println("  USUARIOS");
        System.out.println("   1. Listar usuarios");
        System.out.println("   2. Ver perfil de usuario");
        System.out.println("  SCRIMMAGES");
        System.out.println("   3. Listar scrimmages");
        System.out.println("   4. Ver detalle de scrimmage");
        System.out.println("   5. Crear nuevo scrimmage");
        System.out.println("   6. Postularse a un scrimmage            [STATE]");
        System.out.println("   7. Confirmar participacion              [STATE]");
        System.out.println("   8. Iniciar scrimmage                    [STATE]");
        System.out.println("   9. Finalizar scrimmage                  [STATE]");
        System.out.println("  10. Cancelar scrimmage                   [STATE]");
        System.out.println("  MATCHMAKING");
        System.out.println("  11. Emparejar candidatos                 [STRATEGY]");
        System.out.println("  12. Cambiar estrategia de matchmaking    [STRATEGY]");
        System.out.println("  COMMANDS");
        System.out.println("  13. Swap de jugadores entre equipos      [COMMAND]");
        System.out.println("  14. Deshacer ultima accion               [COMMAND]");
        System.out.println("  ALERTAS / REPORTES / SCHEDULER");
        System.out.println("  20. Iniciar scrimmages programados       [SCHEDULER]");
        System.out.println("  21. Registrar alerta de scrimmage        [OBSERVER]");
        System.out.println("  22. Listar alertas activas");
        System.out.println("  23. Reportar conducta de jugador         [REPORTE]");
        System.out.println("  24. Ver reportes y sancionar");
        System.out.println("  DEMOS AUTOMATICOS");
        System.out.println("  15. Demo: Flujo completo de scrimmage    [STATE+OBSERVER]");
        System.out.println("  16. Demo: Error de estado y cancelacion  [STATE]");
        System.out.println("  17. Demo: Estrategias de matchmaking     [STRATEGY]");
        System.out.println("  18. Demo: Swap de jugadores + Deshacer   [COMMAND]");
        System.out.println("  19. Demo: Alertas + Reportes conducta    [OBSERVER+REPORTE]");
        System.out.println("-".repeat(56));
        System.out.println("   0. Salir");
    }

    static boolean ejecutarOpcion(int op, Scanner sc) {
        try {
            switch (op) {
                case 1:  listarUsuarios();              break;
                case 2:  verPerfil(sc);                 break;
                case 3:  listarScrimmages();            break;
                case 4:  verDetalle(sc);                break;
                case 5:  crearScrimmage(sc);            break;
                case 6:  postularse(sc);                break;
                case 7:  confirmar(sc);                 break;
                case 8:  iniciar(sc);                   break;
                case 9:  finalizar(sc);                 break;
                case 10: cancelar(sc);                  break;
                case 11: emparejar(sc);                 break;
                case 12: cambiarEstrategia(sc);         break;
                case 13: swap(sc);                      break;
                case 14: deshacer(sc);                  break;
                case 15: demo1FlujoCicloVida(sc);       break;
                case 16: demo2CancelacionEstado(sc);    break;
                case 17: demo3Matchmaking(sc);          break;
                case 18: demo4Comando(sc);              break;
                case 19: demo5AlertasReportes(sc);      break;
                case 20: iniciarProgramados();          break;
                case 21: registrarAlerta(sc);           break;
                case 22: listarAlertas();               break;
                case 23: reportarConducta(sc);          break;
                case 24: verReportes(sc);               break;
                case 0:  return false;
                default: System.out.println("Opcion invalida.");
            }
        } catch (RuntimeException e) {
            System.out.println("[ERROR] " + e.getMessage());
        }
        return true;
    }

    // ── Opciones: Usuarios ────────────────────────────────────────────────────
    static void listarUsuarios() {
        sep("USUARIOS (" + usuarios.size() + ")");
        System.out.printf("  %-3s %-15s %-11s %-6s %-10s %-8s %s%n",
            "#", "Username", "Verificado", "TF", "Rango", "Lat(ms)", "Juego");
        System.out.println("  " + "-".repeat(65));
        for (int i = 0; i < usuarios.size(); i++) {
            Usuario u   = usuarios.get(i);
            Juego   j   = u.getPerfil().getJuegoPrincipal();
            Rango   r   = (j != null) ? u.getPerfil().obtenerRango(j) : null;
            String verif = u.estaVerificado()  ? "SI"  : "NO";
            String trust = u.getReputacion().getTrustFactor().toString();
            String rango = (r != null) ? r.getNombre() : "-";
            String juego = (j != null) ? j.getNombre()  : "-";
            System.out.printf("  %-3d %-15s %-11s %-6s %-10s %-8d %s%n",
                i + 1, u.getUsername(), verif, trust, rango,
                u.getPerfil().getLatenciaPromedio(), juego);
        }
    }

    static void verPerfil(Scanner sc) {
        listarUsuarios();
        Usuario u = seleccionarUsuario(sc);
        if (u == null) return;
        sep("PERFIL — " + u.getUsername());
        System.out.println("  Email:       " + u.getEmail());
        System.out.println("  Verificado:  " + u.estaVerificado());
        System.out.println("  TrustFactor: " + u.getReputacion().getTrustFactor());
        System.out.println("  Strikes:     " + u.getReputacion().getStrikes());
        System.out.println("  Cooldown:    " + u.getReputacion().tieneCooldown());
        System.out.println("  Puede postularse: " + u.puedePostularse());
        Juego j = u.getPerfil().getJuegoPrincipal();
        if (j != null) {
            Rango r = u.getPerfil().obtenerRango(j);
            System.out.println("  Juego:       " + j.getNombre());
            System.out.println("  Rango:       " + (r != null
                ? r.getNombre() + "  [MMR " + r.getValorMMRMin() + " - " + r.getValorMMRMax() + "]"
                : "-"));
        }
        System.out.println("  Latencia:    " + u.getPerfil().getLatenciaPromedio() + " ms");
    }

    // ── Opciones: Scrimmages ──────────────────────────────────────────────────
    static void listarScrimmages() {
        sep("SCRIMMAGES (" + scrimmages.size() + ")");
        System.out.printf("  %-3s %-4s %-10s %-5s %-14s %-18s %s%n",
            "#", "ID", "Juego", "Fmt", "Region", "Estado", "Jugadores");
        System.out.println("  " + "-".repeat(70));
        for (int i = 0; i < scrimmages.size(); i++) {
            Scrimmage s = scrimmages.get(i);
            System.out.printf("  %-3d %-4d %-10s %-5s %-14s %-18s %d/%d%n",
                i + 1, s.getId(),
                s.getJuego().getNombre(),
                s.getFormato().getNombre(),
                s.getRegion().getNombre(),
                s.obtenerEstado().obtenerNombre(),
                s.obtenerCantidadJugadores(), s.getCupos());
        }
    }

    static void verDetalle(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;
        sep("DETALLE — Scrimmage #" + s.getId());
        System.out.println("  Juego:        " + s.getJuego().getNombre());
        System.out.println("  Formato:      " + s.getFormato().getNombre());
        System.out.println("  Region:       " + s.getRegion().getNombre());
        System.out.println("  Estado:       " + s.obtenerEstado().obtenerNombre());
        System.out.println("  Jugadores:    " + s.obtenerCantidadJugadores() + " / " + s.getCupos());
        System.out.println("  Latencia max: " + s.getLatenciaMax() + " ms");
        System.out.println("  Rango min:    " + s.getRangoPermitido().getRangoMin().getNombre()
            + " [MMR " + s.getRangoPermitido().getRangoMin().getValorMMRMin()
            + " - " + s.getRangoPermitido().getRangoMin().getValorMMRMax() + "]");
        System.out.println("  Rango max:    " + s.getRangoPermitido().getRangoMax().getNombre()
            + " [MMR " + s.getRangoPermitido().getRangoMax().getValorMMRMin()
            + " - " + s.getRangoPermitido().getRangoMax().getValorMMRMax() + "]");
        System.out.println("  Creador:      " + s.getCreador().getUsername());
        System.out.println("  Fecha/Hora:   " + s.getFechaHora());
        if (!s.getEquipos().isEmpty()) {
            System.out.println("  Equipos:");
            for (Equipo e : s.getEquipos()) {
                List<Usuario> jug = e.obtenerJugadores();
                System.out.println("    " + e.getNombre() + " (" + jug.size()
                    + "/" + e.getCapacidadMaxima() + "): "
                    + (jug.isEmpty() ? "(vacio)" : jug.toString()));
            }
        }
        List<Estadistica> stats = estadisticasPorScrimmage.containsKey(s.getId())
            ? estadisticasPorScrimmage.get(s.getId()) : new ArrayList<Estadistica>();
        if (!stats.isEmpty()) {
            System.out.println("  Estadisticas:");
            System.out.printf("    %-15s %5s %5s %5s %7s %s%n",
                "Jugador", "K", "A", "D", "KDA", "");
            System.out.println("    " + "-".repeat(42));
            for (Estadistica st : stats) {
                System.out.printf("    %-15s %5d %5d %5d %7.2f %s%n",
                    st.getUsuario().getUsername(),
                    st.getKills(), st.getAssists(), st.getDeaths(),
                    st.calcularKDA(), st.isMvp() ? "★MVP" : "");
            }
        }
    }

    static void crearScrimmage(Scanner sc) {
        sep("CREAR SCRIMMAGE");

        System.out.println("  Juego:   1=CS2   2=Valorant");
        Juego juego = leerInt(sc, "  -> ") == 2 ? valorant : cs2;

        System.out.println("  Region:  1=Sudamerica   2=Norteamerica");
        Region region = leerInt(sc, "  -> ") == 2 ? norteamerica : sudamerica;

        System.out.println("  Formato: 1=1v1   2=2v2   3=3v3   4=5v5");
        FormatoJuego formato;
        switch (leerInt(sc, "  -> ")) {
            case 2:  formato = f2v2; break;
            case 3:  formato = f3v3; break;
            case 4:  formato = f5v5; break;
            default: formato = f1v1; break;
        }

        System.out.println("  Rango minimo: 1=Hierro  2=Plata  3=Oro  4=Platino  5=Diamante  6=Radiant");
        Rango rMin = elegirRango(leerInt(sc, "  -> "));
        System.out.println("  Rango maximo: 1=Hierro  2=Plata  3=Oro  4=Platino  5=Diamante  6=Radiant");
        Rango rMax = elegirRango(leerInt(sc, "  -> "));

        int latMax    = leerInt(sc, "  Latencia maxima (ms): ");
        int duracion  = leerInt(sc, "  Duracion (minutos):   ");

        listarUsuarios();
        Usuario org = seleccionarUsuario(sc);
        if (org == null) return;

        Scrimmage nuevo = controller.crearScrimmage(
            formato.calcularCuposTotales(), formato, region, latMax,
            LocalDateTime.now().plusHours(2), duracion,
            juego, new RangoPermitido(rMin, rMax), org
        );
        scrimmages.add(nuevo);
        System.out.println("Scrimmage #" + nuevo.getId() + " creado  [" + nuevo.obtenerEstado().obtenerNombre() + "]");
    }

    // ── Opciones: Ciclo de vida ───────────────────────────────────────────────
    static void postularse(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;

        List<Usuario> disponibles = new ArrayList<Usuario>();
        for (Usuario u : usuarios) {
            if (!estaEnScrimActivo(u)) disponibles.add(u);
        }

        if (disponibles.isEmpty()) {
            System.out.println("No hay jugadores disponibles (todos estan en un lobby activo).");
            return;
        }

        listarUsuariosDisponibles(disponibles);
        int idx = leerInt(sc, "  Seleccionar usuario (#): ") - 1;
        if (idx < 0 || idx >= disponibles.size()) {
            System.out.println("Indice invalido.");
            return;
        }
        Usuario u = disponibles.get(idx);

        boolean esCS2 = s.getJuego().getId().equals(cs2.getId());
        System.out.println("  Rol: 1=" + (esCS2 ? "Rifle" : "Duelist")
            + "   2=" + (esCS2 ? "Soporte" : "Controller")
            + "   3=" + (esCS2 ? "Sniper"  : "Initiator"));
        Rol rol;
        switch (leerInt(sc, "  -> ")) {
            case 2:  rol = esCS2 ? soporteCS2 : controllerVal; break;
            case 3:  rol = esCS2 ? sniperCS2  : initiatorVal;  break;
            default: rol = esCS2 ? rifleCS2   : duelistVal;    break;
        }

        controller.postularse(s.getId(), u, rol);
        System.out.println("Estado: " + s.obtenerEstado().obtenerNombre()
            + "  |  Jugadores: " + s.obtenerCantidadJugadores() + "/" + s.getCupos());
    }

    static void confirmar(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;

        listarUsuarios();
        Usuario u = seleccionarUsuario(sc);
        if (u == null) return;

        controller.confirmarParticipacion(s.getId(), u);
        System.out.println("Estado: " + s.obtenerEstado().obtenerNombre());
    }

    static void iniciar(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;
        controller.iniciarScrimmage(s.getId());
        System.out.println("Estado: " + s.obtenerEstado().obtenerNombre());
    }

    static void finalizar(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;
        controller.finalizarScrimmage(s.getId());
        generarEstadisticas(s);
        System.out.println("Estado: " + s.obtenerEstado().obtenerNombre());
    }

    static void cancelar(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;
        System.out.println("  (Debe ser el creador: " + s.getCreador().getUsername() + ")");
        listarUsuarios();
        Usuario u = seleccionarUsuario(sc);
        if (u == null) return;
        controller.cancelarScrimmage(s.getId(), u);
        System.out.println("Estado: " + s.obtenerEstado().obtenerNombre());
    }

    // ── Opciones: Matchmaking ─────────────────────────────────────────────────
    static void emparejar(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;

        System.out.println("  Candidatos disponibles: todos los usuarios (" + usuarios.size() + ")");
        List<Usuario> candidatos = new ArrayList<Usuario>(usuarios);
        List<Usuario> aptos = matchmakingService.emparejar(candidatos, s);

        System.out.println();
        System.out.println("  APTOS: " + aptos.size() + " / " + candidatos.size());
        for (Usuario u : aptos) {
            Rango r = u.getPerfil().obtenerRango(s.getJuego());
            System.out.println("    + " + u.getUsername()
                + "  rango=" + (r != null ? r.getNombre() : "-")
                + "  lat=" + u.getPerfil().getLatenciaPromedio() + "ms"
                + "  TF=" + u.getReputacion().getTrustFactor());
        }
        List<Usuario> excluidos = new ArrayList<Usuario>(candidatos);
        excluidos.removeAll(aptos);
        if (!excluidos.isEmpty()) {
            System.out.println("  EXCLUIDOS: " + excluidos.size());
            for (Usuario u : excluidos) {
                Rango r = u.getPerfil().obtenerRango(s.getJuego());
                System.out.println("    - " + u.getUsername()
                    + "  rango=" + (r != null ? r.getNombre() : "-")
                    + "  lat=" + u.getPerfil().getLatenciaPromedio() + "ms"
                    + "  TF=" + u.getReputacion().getTrustFactor()
                    + "  verif=" + u.estaVerificado());
            }
        }
    }

    static void cambiarEstrategia(Scanner sc) {
        System.out.println("  1=Rango   2=Latencia   3=Historial");
        MatchmakingStrategy nueva;
        switch (leerInt(sc, "  -> ")) {
            case 2:  nueva = new MatchmakingLatenciaStrategy();  break;
            case 3:  nueva = new MatchmakingHistorialStrategy(); break;
            default: nueva = new MatchmakingRangoStrategy();     break;
        }
        matchmakingService.cambiarEstrategia(nueva);
    }

    // ── Opciones: Commands ────────────────────────────────────────────────────
    static void swap(Scanner sc) {
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;

        List<Equipo> equipos = s.getEquipos();
        if (equipos.size() < 2) {
            System.out.println("El scrimmage no tiene 2 equipos formados.");
            return;
        }

        Equipo eA = equipos.get(0);
        Equipo eR = equipos.get(1);
        List<Usuario> jugA = eA.obtenerJugadores();
        List<Usuario> jugR = eR.obtenerJugadores();

        if (jugA.isEmpty() || jugR.isEmpty()) {
            System.out.println("Uno de los equipos esta vacio.");
            return;
        }

        System.out.println("  " + eA.getNombre() + ":");
        for (int i = 0; i < jugA.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + jugA.get(i).getUsername());
        }
        int idxA = leerInt(sc, "  Jugador de " + eA.getNombre() + " (num): ") - 1;

        System.out.println("  " + eR.getNombre() + ":");
        for (int i = 0; i < jugR.size(); i++) {
            System.out.println("    " + (i + 1) + ". " + jugR.get(i).getUsername());
        }
        int idxR = leerInt(sc, "  Jugador de " + eR.getNombre() + " (num): ") - 1;

        if (idxA < 0 || idxA >= jugA.size() || idxR < 0 || idxR >= jugR.size()) {
            System.out.println("Indice invalido.");
            return;
        }

        SwapJugadoresCommand swap = new SwapJugadoresCommand(
            jugA.get(idxA), jugR.get(idxR), eA, eR
        );
        controller.ejecutarAccion(swap, s);

        System.out.println("Despues del swap:");
        System.out.println("  " + eA.getNombre() + ": " + eA.obtenerJugadores());
        System.out.println("  " + eR.getNombre() + ": " + eR.obtenerJugadores());
    }

    static void deshacer(Scanner sc) {
        if (!gestor.puedeDeshacer()) {
            System.out.println("No hay acciones para deshacer.");
            return;
        }
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;
        controller.deshacerAccion(s);
        System.out.println("Accion deshecha.");
        for (Equipo e : s.getEquipos()) {
            System.out.println("  " + e.getNombre() + ": " + e.obtenerJugadores());
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────
    static Usuario seleccionarUsuario(Scanner sc) {
        int idx = leerInt(sc, "  Seleccionar usuario (#): ") - 1;
        if (idx < 0 || idx >= usuarios.size()) {
            System.out.println("Indice invalido.");
            return null;
        }
        return usuarios.get(idx);
    }

    static Scrimmage seleccionarScrimmage(Scanner sc) {
        int idx = leerInt(sc, "  Seleccionar scrimmage (#): ") - 1;
        if (idx < 0 || idx >= scrimmages.size()) {
            System.out.println("Indice invalido.");
            return null;
        }
        return scrimmages.get(idx);
    }

    static Rango elegirRango(int op) {
        switch (op) {
            case 2:  return plata;
            case 3:  return oro;
            case 4:  return platino;
            case 5:  return diamante;
            case 6:  return radiant;
            default: return hierro;
        }
    }

    static boolean estaEnScrimActivo(Usuario usuario) {
        for (Scrimmage s : scrimmages) {
            String estado = s.obtenerEstado().obtenerNombre();
            if (estado.equals("Cancelado") || estado.equals("Finalizado")) continue;
            for (Usuario j : s.obtenerTodosLosJugadores()) {
                if (j.getId().equals(usuario.getId())) return true;
            }
        }
        return false;
    }

    static void listarUsuariosDisponibles(List<Usuario> disponibles) {
        sep("JUGADORES DISPONIBLES (" + disponibles.size() + ")");
        System.out.printf("  %-3s %-15s %-11s %-6s %-10s %-8s %s%n",
            "#", "Username", "Verificado", "TF", "Rango", "Lat(ms)", "Juego");
        System.out.println("  " + "-".repeat(65));
        for (int i = 0; i < disponibles.size(); i++) {
            Usuario u = disponibles.get(i);
            Juego   j = u.getPerfil().getJuegoPrincipal();
            Rango   r = (j != null) ? u.getPerfil().obtenerRango(j) : null;
            String verif = u.estaVerificado()  ? "SI"  : "NO";
            String trust = u.getReputacion().getTrustFactor().toString();
            String rango = (r != null) ? r.getNombre() : "-";
            String juego = (j != null) ? j.getNombre()  : "-";
            System.out.printf("  %-3d %-15s %-11s %-6s %-10s %-8d %s%n",
                i + 1, u.getUsername(), verif, trust, rango,
                u.getPerfil().getLatenciaPromedio(), juego);
        }
    }

    static int leerInt(Scanner sc, String prompt) {
        System.out.print(prompt);
        while (!sc.hasNextInt()) {
            sc.next();
            System.out.print(prompt);
        }
        int v = sc.nextInt();
        sc.nextLine();
        return v;
    }

    static void sep(String titulo) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + titulo);
        System.out.println("=".repeat(60));
    }

    // ── Alertas / Reportes / Scheduler ───────────────────────────────────────

    static void iniciarProgramados() {
        controller.iniciarScrimmagesProgramados();
    }

    static void registrarAlerta(Scanner sc) {
        sep("REGISTRAR ALERTA DE SCRIMMAGE");
        listarUsuarios();
        Usuario u = seleccionarUsuario(sc);
        if (u == null) return;

        System.out.println("  Juego:   1=CS2   2=Valorant");
        Juego juego = leerInt(sc, "  -> ") == 2 ? valorant : cs2;

        System.out.println("  Region:  1=Sudamerica   2=Norteamerica");
        Region region = leerInt(sc, "  -> ") == 2 ? norteamerica : sudamerica;

        System.out.println("  Rango minimo: 1=Hierro  2=Plata  3=Oro  4=Platino  5=Diamante  6=Radiant");
        Rango rMin = elegirRango(leerInt(sc, "  -> "));
        System.out.println("  Rango maximo: 1=Hierro  2=Plata  3=Oro  4=Platino  5=Diamante  6=Radiant");
        Rango rMax = elegirRango(leerInt(sc, "  -> "));

        int latMax = leerInt(sc, "  Latencia maxima (ms): ");

        BusquedaScrimmage busqueda = new BusquedaScrimmage(
            (long)(alertaObserver.getAlertas().size() + 1),
            u, juego, f2v2, region, rMin, rMax, latMax
        );
        AlertaScrimmage alerta = new AlertaScrimmage(u, busqueda);
        alertaObserver.registrarAlerta(alerta);
        System.out.println("Alerta #" + alerta.getId() + " registrada.");
        System.out.println("Se activará cuando se cree un scrimmage de "
            + juego.getNombre() + " en " + region.getNombre()
            + " (rango " + rMin.getNombre() + "-" + rMax.getNombre() + ").");
    }

    static void listarAlertas() {
        List<AlertaScrimmage> alertas = alertaObserver.getAlertas();
        sep("ALERTAS ACTIVAS (" + alertas.size() + ")");
        if (alertas.isEmpty()) {
            System.out.println("  No hay alertas registradas.");
            return;
        }
        System.out.printf("  %-4s %-15s %-10s %-14s %-12s %-12s %-8s%n",
            "#", "Usuario", "Juego", "Region", "Rango min", "Rango max", "Activa");
        System.out.println("  " + "-".repeat(75));
        for (AlertaScrimmage a : alertas) {
            BusquedaScrimmage b = a.getBusqueda();
            System.out.printf("  %-4d %-15s %-10s %-14s %-12s %-12s %-8s%n",
                a.getId(), a.getUsuario().getUsername(),
                b.getJuego().getNombre(), b.getRegion().getNombre(),
                b.getRangoMin().getNombre(), b.getRangoMax().getNombre(),
                a.isActiva() ? "SI" : "NO");
        }
    }

    static void reportarConducta(Scanner sc) {
        sep("REPORTAR CONDUCTA");
        listarScrimmages();
        Scrimmage s = seleccionarScrimmage(sc);
        if (s == null) return;

        List<Usuario> jugadores = s.obtenerTodosLosJugadores();
        if (jugadores.isEmpty()) {
            System.out.println("El scrimmage no tiene jugadores.");
            return;
        }

        System.out.println("  Jugadores del scrimmage:");
        for (int i = 0; i < jugadores.size(); i++) {
            System.out.println("  " + (i + 1) + ". " + jugadores.get(i).getUsername());
        }

        int idxR = leerInt(sc, "  Reportante (#): ") - 1;
        int idxD = leerInt(sc, "  Reportado  (#): ") - 1;
        if (idxR < 0 || idxR >= jugadores.size() || idxD < 0 || idxD >= jugadores.size()) {
            System.out.println("Indice invalido.");
            return;
        }
        if (idxR == idxD) {
            System.out.println("Un usuario no puede reportarse a si mismo.");
            return;
        }

        ReporteConducta reporte = new ReporteConducta(s, jugadores.get(idxR), jugadores.get(idxD));
        reportes.add(reporte);
        System.out.println("[REPORTE] #" + reporte.getId() + " | "
            + jugadores.get(idxR).getUsername() + " reportó a " + jugadores.get(idxD).getUsername()
            + " (scrimmage #" + s.getId() + ") | Estado: " + reporte.getEstado());
        System.out.println("Reporte #" + reporte.getId() + " creado | Estado: "
            + reporte.getEstado());
    }

    static void verReportes(Scanner sc) {
        sep("REPORTES DE CONDUCTA (" + reportes.size() + ")");
        if (reportes.isEmpty()) {
            System.out.println("  No hay reportes registrados.");
            return;
        }
        for (ReporteConducta r : reportes) {
            System.out.printf("  #%-3d  %s → %s  |  Estado: %s%n",
                r.getId(), r.getReportante().getUsername(),
                r.getReportado().getUsername(), r.getEstado());
        }
        System.out.println("\n  Opciones:");
        System.out.println("   1. Aprobar reporte y aplicar sancion (strike)");
        System.out.println("   2. Rechazar reporte");
        System.out.println("   0. Volver");
        int op = leerInt(sc, "  -> ");
        if (op == 0) return;

        int idx = leerInt(sc, "  Numero de reporte (#): ") - 1;
        if (idx < 0 || idx >= reportes.size()) {
            System.out.println("Indice invalido.");
            return;
        }
        ReporteConducta r = reportes.get(idx);
        if (op == 1) {
            r.aprobar();
            r.aplicarSancion("Strike registrado por conducta inapropiada");
            System.out.println("Reporte aprobado. Strike aplicado a "
                + r.getReportado().getUsername()
                + " | TF actual: " + r.getReportado().getReputacion().getTrustFactor());
        } else if (op == 2) {
            r.rechazar();
            System.out.println("Reporte rechazado.");
        }
    }

    // ── Demos automáticos ─────────────────────────────────────────────────────

    static void demo1FlujoCicloVida(Scanner sc) {
        demoTitulo("DEMO 1 — Ciclo de vida completo de un Scrimmage",
                   "State Pattern + Observer Pattern + Adapter Pattern");
        System.out.println("  Flujo: BuscandoJugadores → LobbyArmado → Confirmado → EnJuego → Finalizado");
        System.out.println("  Usuarios: AlphaWolf, NightStar, ZeroHour, CrimsonK");

        Usuario creador = usuarios.get(1); // AlphaWolf
        Usuario jug2    = usuarios.get(2); // NightStar
        Usuario jug3    = usuarios.get(3); // ZeroHour
        Usuario jug4    = usuarios.get(6); // CrimsonK

        paso(1, "Crear scrimmage CS2 · 2v2 · Sudamerica  (creador: " + creador.getUsername() + ")");
        pausa(sc);
        Scrimmage s = controller.crearScrimmage(
            4, f2v2, sudamerica, 250,
            LocalDateTime.now().plusHours(1), 30,
            cs2, new RangoPermitido(hierro, radiant), creador
        );
        scrimmages.add(s);
        estadoScrimmage(s);

        paso(2, "Postular " + creador.getUsername() + " (Rifle)  →  ocupa el primer cupo del Equipo AZUL");
        pausa(sc);
        controller.postularse(s.getId(), creador, rifleCS2);
        estadoScrimmage(s);

        paso(3, "Postular " + jug2.getUsername() + " (Sniper)  →  segundo cupo del Equipo AZUL");
        pausa(sc);
        controller.postularse(s.getId(), jug2, sniperCS2);
        estadoScrimmage(s);

        paso(4, "Postular " + jug3.getUsername() + " (Soporte)  →  primer cupo del Equipo ROJO");
        pausa(sc);
        controller.postularse(s.getId(), jug3, soporteCS2);
        estadoScrimmage(s);

        paso(5, "Postular " + jug4.getUsername() + " (Rifle)  →  ULTIMO CUPO: lobby completo\n"
            + "         [State] BuscandoJugadores detecta que estaCompleto() == true\n"
            + "                 → cambia estado a LobbyArmado\n"
            + "         [Observer] DomainEventBus publica CambioEstadoEvent y LobbyCompletoEvent\n"
            + "         [Adapter] NotificacionObserver despacha cada evento via EmailNotifier");
        pausa(sc);
        controller.postularse(s.getId(), jug4, rifleCS2);
        estadoScrimmage(s);
        mostrarEquipos(s);

        paso(6, "Confirmar participacion de cada jugador\n"
            + "         [State] LobbyArmadoState.confirmar() acumula Confirmaciones\n"
            + "                 → cuando todosConfirmaron() == true cambia a Confirmado");
        pausa(sc);
        for (Usuario jug : s.obtenerTodosLosJugadores()) {
            controller.confirmarParticipacion(s.getId(), jug);
        }
        estadoScrimmage(s);

        paso(7, "Iniciar el scrimmage  [ConfirmadoState → EnJuegoState]");
        pausa(sc);
        controller.iniciarScrimmage(s.getId());
        estadoScrimmage(s);

        paso(8, "Finalizar el scrimmage  [EnJuegoState → FinalizadoState]  (estado terminal)\n"
            + "         Al finalizar, Main genera estadisticas K/A/D/KDA para cada jugador");
        pausa(sc);
        controller.finalizarScrimmage(s.getId());
        generarEstadisticas(s);
        estadoScrimmage(s);

        System.out.println("\n  ✓ DEMO 1 COMPLETA");
    }

    static void demo2CancelacionEstado(Scanner sc) {
        demoTitulo("DEMO 2 — Transiciones invalidas y Cancelacion",
                   "State Pattern (operaciones no permitidas por estado)");
        System.out.println("  Demuestra que el State bloquea operaciones fuera de orden.");
        System.out.println("  Usuarios: ThunderX (creador), IceBreaker");

        Usuario creador = usuarios.get(5); // ThunderX
        Usuario otro    = usuarios.get(4); // IceBreaker

        paso(1, "Crear scrimmage CS2 · 1v1 · Sudamerica  (creador: " + creador.getUsername() + ")");
        pausa(sc);
        Scrimmage s = controller.crearScrimmage(
            2, f1v1, sudamerica, 200,
            LocalDateTime.now().plusHours(1), 20,
            cs2, new RangoPermitido(hierro, radiant), creador
        );
        scrimmages.add(s);
        estadoScrimmage(s);

        paso(2, "Postular " + creador.getUsername() + " (Rifle)  →  1/2 jugadores");
        pausa(sc);
        controller.postularse(s.getId(), creador, rifleCS2);
        estadoScrimmage(s);

        paso(3, "INTENTAR INICIAR en estado 'Buscando jugadores'  →  debe fallar");
        pausa(sc);
        try {
            controller.iniciarScrimmage(s.getId());
        } catch (RuntimeException e) {
            System.out.println("  [ERROR ESPERADO] " + e.getMessage());
            System.out.println("  AbstractScrimmageState.iniciar() lanza excepcion por defecto.");
        }

        paso(4, "Postular " + otro.getUsername() + " (Soporte)  →  lobby completo → LobbyArmado");
        pausa(sc);
        controller.postularse(s.getId(), otro, soporteCS2);
        estadoScrimmage(s);

        paso(5, "INTENTAR INICIAR en estado 'Lobby armado' sin confirmaciones  →  debe fallar");
        pausa(sc);
        try {
            controller.iniciarScrimmage(s.getId());
        } catch (RuntimeException e) {
            System.out.println("  [ERROR ESPERADO] " + e.getMessage());
            System.out.println("  LobbyArmadoState no implementa iniciar() → hereda la excepcion.");
        }

        paso(6, "Validaciones del State Postulacion — tres rechazos distintos:");
        pausa(sc);

        System.out.println("  6a) Ghost (no verificado) intenta postularse → Pendiente → Rechazada");
        Usuario ghost = usuarios.get(14); // Ghost, no verificado
        try {
            controller.postularse(s.getId(), ghost, rifleCS2);
        } catch (RuntimeException e) {
            System.out.println("  [ERROR ESPERADO] " + e.getMessage());
        }

        System.out.println("\n  6b) ValoQueen (Valorant) intenta unirse a scrim CS2 → Pendiente → Rechazada");
        Usuario vq = usuarios.get(7); // ValoQueen, Valorant
        try {
            controller.postularse(s.getId(), vq, rifleCS2);
        } catch (RuntimeException e) {
            System.out.println("  [ERROR ESPERADO] " + e.getMessage());
        }

        System.out.println("\n  6c) ThunderX intenta inscribirse dos veces → Pendiente → Rechazada");
        try {
            controller.postularse(s.getId(), creador, rifleCS2);
        } catch (RuntimeException e) {
            System.out.println("  [ERROR ESPERADO] " + e.getMessage());
        }

        paso(7, "Cancelar el scrimmage  (solo el creador puede)  →  Cancelado");
        pausa(sc);
        controller.cancelarScrimmage(s.getId(), creador);
        estadoScrimmage(s);

        System.out.println("\n  ✓ DEMO 2 COMPLETA");
    }

    static void demo3Matchmaking(Scanner sc) {
        demoTitulo("DEMO 3 — Estrategias de Matchmaking",
                   "Strategy Pattern (intercambio de algoritmo en runtime)");

        Scrimmage s = scrimmages.get(0);
        System.out.println("\n  Scrimmage de referencia: #" + s.getId()
            + " | " + s.getJuego().getNombre()
            + " " + s.getFormato().getNombre()
            + " | Rango " + s.getRangoPermitido().getRangoMin().getNombre()
            + "-" + s.getRangoPermitido().getRangoMax().getNombre()
            + " | Lat. max " + s.getLatenciaMax() + " ms");
        System.out.println("  Candidatos totales: " + usuarios.size() + " usuarios del dataset");

        List<Usuario> candidatos = new ArrayList<Usuario>(usuarios);

        paso(1, "MatchmakingRangoStrategy: filtra por rango MMR del scrimmage\n"
            + "         Acepta: Plata-Platino  |  Excluye: Hierro, Diamante, Radiant\n"
            + "         Tambien excluye usuarios sin rango registrado para el juego");
        pausa(sc);
        matchmakingService.cambiarEstrategia(new MatchmakingRangoStrategy());
        List<Usuario> aptos1 = matchmakingService.emparejar(candidatos, s);
        imprimirResultadoMatchmaking(aptos1, candidatos, s);

        paso(2, "MatchmakingLatenciaStrategy: filtra por latencia <= " + s.getLatenciaMax() + " ms\n"
            + "         No considera rango — solo velocidad de conexion");
        pausa(sc);
        matchmakingService.cambiarEstrategia(new MatchmakingLatenciaStrategy());
        List<Usuario> aptos2 = matchmakingService.emparejar(candidatos, s);
        imprimirResultadoMatchmaking(aptos2, candidatos, s);

        paso(3, "MatchmakingHistorialStrategy: filtra por TrustFactor\n"
            + "         Excluye jugadores con TF BAJO (>= 4 strikes) aunque tengan buen rango");
        pausa(sc);
        matchmakingService.cambiarEstrategia(new MatchmakingHistorialStrategy());
        List<Usuario> aptos3 = matchmakingService.emparejar(candidatos, s);
        imprimirResultadoMatchmaking(aptos3, candidatos, s);

        matchmakingService.cambiarEstrategia(new MatchmakingRangoStrategy()); // restaurar default

        System.out.println("\n  ✓ DEMO 3 COMPLETA");
        System.out.println("  La estrategia fue cambiada 3 veces en runtime sin tocar el contexto.");
    }

    static void demo4Comando(Scanner sc) {
        demoTitulo("DEMO 4 — Swap de jugadores + Deshacer",
                   "Command Pattern (execute + undo)");
        System.out.println("  Usuarios: GodTier, TiltedPlayer (AZUL) | LaggingGuy, organizador (ROJO)");

        Usuario creador = usuarios.get(0);  // organizador
        Usuario jA1     = usuarios.get(10); // GodTier
        Usuario jA2     = usuarios.get(12); // TiltedPlayer
        Usuario jR1     = usuarios.get(11); // LaggingGuy
        Usuario jR2     = usuarios.get(0);  // organizador

        paso(1, "Crear scrimmage CS2 · 2v2 y postular los 4 jugadores");
        pausa(sc);
        Scrimmage s = controller.crearScrimmage(
            4, f2v2, sudamerica, 300,
            LocalDateTime.now().plusHours(1), 20,
            cs2, new RangoPermitido(hierro, radiant), creador
        );
        scrimmages.add(s);
        controller.postularse(s.getId(), jA1, rifleCS2);
        controller.postularse(s.getId(), jA2, soporteCS2);
        controller.postularse(s.getId(), jR1, rifleCS2);
        controller.postularse(s.getId(), jR2, soporteCS2);
        System.out.println("  Equipos iniciales:");
        mostrarEquipos(s);

        paso(2, "Ejecutar SwapJugadoresCommand: " + jA1.getUsername() + " (AZUL) ↔ " + jR1.getUsername() + " (ROJO)\n"
            + "         GestorDeAcciones.ejecutar() llama command.execute() y guarda en historial");
        pausa(sc);
        Equipo eAzul = s.getEquipos().get(0);
        Equipo eRojo = s.getEquipos().get(1);
        SwapJugadoresCommand swap = new SwapJugadoresCommand(jA1, jR1, eAzul, eRojo);
        controller.ejecutarAccion(swap, s);
        System.out.println("  Equipos DESPUES del swap:");
        mostrarEquipos(s);

        paso(3, "Deshacer el swap  →  GestorDeAcciones.deshacer() llama command.undo()\n"
            + "         Los equipos vuelven exactamente al estado anterior");
        pausa(sc);
        controller.deshacerAccion(s);
        System.out.println("  Equipos DESPUES del undo:");
        mostrarEquipos(s);

        System.out.println("\n  ✓ DEMO 4 COMPLETA");
        System.out.println("  El historial de comandos permite revertir cualquier accion.");
    }

    static void demo5AlertasReportes(Scanner sc) {
        demoTitulo("DEMO 5 — Alertas de Scrimmage + Reportes de Conducta",
                   "Observer Pattern (AlertaScrimmageObserver) + ReporteConducta domain");
        System.out.println("  Muestra como un jugador se suscribe a alertas y como se procesan reportes.");
        System.out.println("  Usuarios: AlphaWolf (suscriptor/reportante), ThunderX (reportado)");

        Usuario alpha   = usuarios.get(1); // AlphaWolf
        Usuario thunder = usuarios.get(5); // ThunderX

        paso(1, "Registrar una AlertaScrimmage para " + alpha.getUsername() + "\n"
            + "         Criterios: CS2 | Sudamerica | rango minimo Oro\n"
            + "         [Observer] alertaObserver.registrarAlerta() almacena el criterio");
        pausa(sc);
        BusquedaScrimmage busqueda = new BusquedaScrimmage(
            100L, alpha, cs2, f1v1, sudamerica, oro, platino, 100
        );
        AlertaScrimmage alerta = new AlertaScrimmage(alpha, busqueda);
        alertaObserver.registrarAlerta(alerta);
        System.out.println("  → Alertas activas: " + alertaObserver.getAlertas().size());

        paso(2, "Crear scrimmage CS2 · 1v1 · Sudamerica\n"
            + "         [Service] crearScrimmage() publica NuevoScrimmageEvent en el DomainEventBus\n"
            + "         [Observer] AlertaScrimmageObserver.actualizar() itera alertas y evalua coincidencia\n"
            + "                    BusquedaScrimmage.coincideCon() → juego=CS2 ✓ region=SA ✓ rango=Oro ✓\n"
            + "                    → dispara notificacion a " + alpha.getUsername());
        pausa(sc);
        Scrimmage s = controller.crearScrimmage(
            2, f1v1, sudamerica, 150,
            LocalDateTime.now().plusHours(1), 20,
            cs2, new RangoPermitido(oro, diamante), alpha
        );
        scrimmages.add(s);
        estadoScrimmage(s);

        paso(3, "Completar el 1v1 hasta Finalizado (necesario para poder reportar)\n"
            + "         Postular ambos jugadores → confirmar → iniciar → finalizar");
        pausa(sc);
        controller.postularse(s.getId(), alpha,   rifleCS2);
        controller.postularse(s.getId(), thunder, soporteCS2);
        System.out.println("  → Lobby completo:");
        mostrarEquipos(s);
        estadoScrimmage(s);
        for (Usuario jug : s.obtenerTodosLosJugadores()) {
            controller.confirmarParticipacion(s.getId(), jug);
        }
        controller.iniciarScrimmage(s.getId());
        controller.finalizarScrimmage(s.getId());
        generarEstadisticas(s);
        estadoScrimmage(s);

        paso(4, alpha.getUsername() + " reporta a " + thunder.getUsername() + " por comportamiento toxico\n"
            + "         [Service] reportar() valida que ambos jugaron → crea ReporteConducta\n"
            + "         Estado inicial del reporte: PENDIENTE");
        pausa(sc);
        ReporteConducta reporte = new ReporteConducta(s, alpha, thunder);
        reportes.add(reporte);
        System.out.println("[REPORTE] #" + reporte.getId() + " | "
            + alpha.getUsername() + " reportó a " + thunder.getUsername()
            + " (scrimmage #" + s.getId() + ") | Estado: " + reporte.getEstado());
        System.out.println("  → Reporte #" + reporte.getId()
            + " | Estado: " + reporte.getEstado());

        paso(5, "El administrador aprueba el reporte y aplica una sancion\n"
            + "         reporte.aprobar() → EstadoReporte.APROBADO\n"
            + "         reporte.aplicarSancion() → registrarStrike() en la reputacion del reportado");
        pausa(sc);
        System.out.println("  → TrustFactor de " + thunder.getUsername()
            + " ANTES: " + thunder.getReputacion().getTrustFactor()
            + "  strikes=" + thunder.getReputacion().getStrikes());
        reporte.aprobar();
        System.out.println("  → Reporte estado: " + reporte.getEstado());
        reporte.aplicarSancion("Mute 7 dias por comportamiento toxico");
        System.out.println("  → TrustFactor de " + thunder.getUsername()
            + " DESPUES: " + thunder.getReputacion().getTrustFactor()
            + "  strikes=" + thunder.getReputacion().getStrikes()
            + "  (se penaliza al llegar a 3 strikes)");

        System.out.println("\n  ✓ DEMO 5 COMPLETA");
        System.out.println("  AlertaScrimmageObserver actua como Suscriptor en el patron Observer:");
        System.out.println("  cada nuevo scrimmage notifica automaticamente a todos los jugadores con alertas activas.");
    }

    // ── Generación de estadísticas (capa de presentación) ────────────────────

    static void generarEstadisticas(Scrimmage scrimmage) {
        List<Usuario> jugadores = scrimmage.obtenerTodosLosJugadores();
        if (jugadores.isEmpty()) return;
        System.out.println("[ESTADISTICA] Generando estadísticas del scrimmage #"
            + scrimmage.getId());
        Random rng = new Random(scrimmage.getId());
        boolean mvpAsignado = false;
        List<Estadistica> lista = new ArrayList<Estadistica>();
        for (Usuario jug : jugadores) {
            Estadistica stat = new Estadistica(scrimmage, jug);
            stat.setKills(rng.nextInt(20));
            stat.setAssists(rng.nextInt(10));
            stat.setDeaths(rng.nextInt(14) + 1);
            if (!mvpAsignado) {
                stat.marcarComoMVP();
                mvpAsignado = true;
            }
            lista.add(stat);
            System.out.printf("[ESTADISTICA]   %-15s K=%-3d A=%-3d D=%-3d KDA=%.2f%s%n",
                jug.getUsername(), stat.getKills(), stat.getAssists(),
                stat.getDeaths(), stat.calcularKDA(), stat.isMvp() ? " ★MVP" : "");
        }
        estadisticasPorScrimmage.put(scrimmage.getId(), lista);
    }

    // ── Helpers de demos ──────────────────────────────────────────────────────

    static void demoTitulo(String titulo, String patron) {
        System.out.println("\n" + "=".repeat(60));
        System.out.println("  " + titulo);
        System.out.println("  Patron(es): " + patron);
        System.out.println("=".repeat(60));
    }

    static void paso(int n, String descripcion) {
        System.out.println("\n  ── PASO " + n + " ──────────────────────────────────────");
        System.out.println("  " + descripcion);
    }

    static void pausa(Scanner sc) {
        System.out.print("\n  [ Presionar ENTER para continuar... ]  ");
        sc.nextLine();
    }

    static void estadoScrimmage(Scrimmage s) {
        System.out.println("  → Estado: " + s.obtenerEstado().obtenerNombre()
            + "  |  Jugadores: " + s.obtenerCantidadJugadores() + "/" + s.getCupos());
    }

    static void mostrarEquipos(Scrimmage s) {
        for (Equipo e : s.getEquipos()) {
            List<Usuario> jugs = e.obtenerJugadores();
            System.out.print("    " + e.getNombre() + " (" + jugs.size()
                + "/" + e.getCapacidadMaxima() + "): ");
            if (jugs.isEmpty()) {
                System.out.println("(vacio)");
            } else {
                for (int i = 0; i < jugs.size(); i++) {
                    System.out.print(jugs.get(i).getUsername());
                    if (i < jugs.size() - 1) System.out.print(", ");
                }
                System.out.println();
            }
        }
    }

    static void imprimirResultadoMatchmaking(List<Usuario> aptos, List<Usuario> todos, Scrimmage s) {
        List<Usuario> excluidos = new ArrayList<Usuario>(todos);
        excluidos.removeAll(aptos);
        System.out.println("  APTOS (" + aptos.size() + "):");
        for (Usuario u : aptos) {
            Rango r = u.getPerfil().obtenerRango(s.getJuego());
            System.out.println("    + " + u.getUsername()
                + "  rango=" + (r != null ? r.getNombre() : "-")
                + "  lat=" + u.getPerfil().getLatenciaPromedio() + "ms"
                + "  TF=" + u.getReputacion().getTrustFactor()
                + "  verif=" + u.estaVerificado());
        }
        System.out.println("  EXCLUIDOS (" + excluidos.size() + "):");
        for (Usuario u : excluidos) {
            Rango r = u.getPerfil().obtenerRango(s.getJuego());
            System.out.println("    - " + u.getUsername()
                + "  rango=" + (r != null ? r.getNombre() : "-")
                + "  lat=" + u.getPerfil().getLatenciaPromedio() + "ms"
                + "  TF=" + u.getReputacion().getTrustFactor()
                + "  verif=" + u.estaVerificado());
        }
    }
}
