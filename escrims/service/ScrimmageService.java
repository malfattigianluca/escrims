package escrims.service;

import escrims.domain.Estadistica;
import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.Postulacion;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.ReporteConducta;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.event.IEventPublisher;
import escrims.domain.event.NuevoScrimmageEvent;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;

// Servicio de scrimmages: orquesta la creación y ciclo de vida de cada scrimmage
public class ScrimmageService implements IScrimmageService {

    private List<Scrimmage>       scrimmages;
    private IEventPublisher       eventPublisher;
    private long                  contadorId;
    private Map<Long, List<Estadistica>> estadisticasPorScrimmage;
    private List<ReporteConducta> reportes;

    public ScrimmageService(IEventPublisher eventPublisher) {
        this.scrimmages     = new ArrayList<Scrimmage>();
        this.eventPublisher = eventPublisher;
        this.contadorId     = 0L;
        this.estadisticasPorScrimmage = new HashMap<Long, List<Estadistica>>();
        this.reportes       = new ArrayList<ReporteConducta>();
    }

    @Override
    public Scrimmage crearScrimmage(int cupos, FormatoJuego formato, Region region,
                                    int latenciaMax, LocalDateTime fechaHora,
                                    int duracionMinutos, Juego juego,
                                    RangoPermitido rangoPermitido, Usuario creador) {
        Scrimmage scrimmage = new Scrimmage(
            ++contadorId, cupos, formato, region,
            latenciaMax, fechaHora, duracionMinutos,
            juego, rangoPermitido, creador
        );
        scrimmage.setEventPublisher(eventPublisher);
        scrimmages.add(scrimmage);
        System.out.println("[SERVICE] Scrimmage #" + scrimmage.getId()
                           + " creado por " + creador.getUsername());
        eventPublisher.publicar(new NuevoScrimmageEvent(scrimmage, LocalDateTime.now()));
        return scrimmage;
    }

    @Override
    public Scrimmage obtenerPorId(Long id) {
        for (Scrimmage s : scrimmages) {
            if (s.getId().equals(id)) {
                return s;
            }
        }
        throw new RuntimeException("Scrimmage no encontrado: id=" + id);
    }

    @Override
    public List<Scrimmage> obtenerTodos() {
        return new ArrayList<Scrimmage>(scrimmages);
    }

    @Override
    public List<Scrimmage> buscarScrimmages(Juego juego, Region region) {
        List<Scrimmage> resultado = new ArrayList<Scrimmage>();
        for (Scrimmage s : scrimmages) {
            boolean mismoJuego  = s.getJuego().getId().equals(juego.getId());
            boolean mismaRegion = s.getRegion().getId().equals(region.getId());
            if (mismoJuego && mismaRegion) {
                resultado.add(s);
            }
        }
        return resultado;
    }

    @Override
    public void postular(Long scrimmageId, Usuario usuario, Rol rol) {
        Scrimmage scrimmage = obtenerPorId(scrimmageId);
        long idPost = scrimmage.getPostulaciones().size() + 1;

        if (!usuario.estaVerificado()) {
            Postulacion rechazada = new Postulacion(Long.valueOf(idPost), usuario, scrimmage, rol);
            rechazada.rechazar("Usuario no verificado");
            scrimmage.agregarPostulacion(rechazada);
            System.out.println("[POSTULACION] " + usuario.getUsername()
                + ": Pendiente → Rechazada (usuario no verificado)");
            throw new RuntimeException("Usuario " + usuario.getUsername()
                + " no está verificado.");
        }

        Juego juegoPerfil = usuario.getPerfil().getJuegoPrincipal();
        if (juegoPerfil == null || !juegoPerfil.getId().equals(scrimmage.getJuego().getId())) {
            Postulacion rechazada = new Postulacion(Long.valueOf(idPost), usuario, scrimmage, rol);
            rechazada.rechazar("Juego incompatible");
            scrimmage.agregarPostulacion(rechazada);
            System.out.println("[POSTULACION] " + usuario.getUsername()
                + ": Pendiente → Rechazada (juego incompatible: "
                + (juegoPerfil != null ? juegoPerfil.getNombre() : "sin juego")
                + " ≠ " + scrimmage.getJuego().getNombre() + ")");
            throw new RuntimeException("Juego incompatible: el usuario juega "
                + (juegoPerfil != null ? juegoPerfil.getNombre() : "ninguno")
                + " pero el scrimmage es de " + scrimmage.getJuego().getNombre() + ".");
        }

        scrimmage.postular(usuario, rol);
    }

    @Override
    public void confirmar(Long scrimmageId, Usuario usuario) {
        obtenerPorId(scrimmageId).confirmar(usuario);
    }

    @Override
    public void cancelar(Long scrimmageId, Usuario organizador) {
        Scrimmage scrimmage = obtenerPorId(scrimmageId);
        if (!scrimmage.esCreador(organizador)) {
            throw new RuntimeException("Solo el creador puede cancelar el scrimmage.");
        }
        scrimmage.cancelar();
    }

    @Override
    public void iniciar(Long scrimmageId) {
        obtenerPorId(scrimmageId).iniciar();
    }

    @Override
    public void finalizar(Long scrimmageId) {
        Scrimmage scrimmage = obtenerPorId(scrimmageId);
        scrimmage.finalizar();
        generarEstadisticas(scrimmage);
    }

    private void generarEstadisticas(Scrimmage scrimmage) {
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

    @Override
    public ReporteConducta reportar(Long scrimmageId, Usuario reportante, Usuario reportado) {
        Scrimmage scrimmage = obtenerPorId(scrimmageId);
        List<Usuario> jugadores = scrimmage.obtenerTodosLosJugadores();
        boolean reportanteJugo = false;
        boolean reportadoJugo  = false;
        for (Usuario j : jugadores) {
            if (j.getId().equals(reportante.getId())) reportanteJugo = true;
            if (j.getId().equals(reportado.getId()))  reportadoJugo  = true;
        }
        if (!reportanteJugo || !reportadoJugo) {
            throw new RuntimeException(
                "Ambos usuarios deben haber participado en el scrimmage #" + scrimmageId + ".");
        }
        ReporteConducta reporte = new ReporteConducta(scrimmage, reportante, reportado);
        reportes.add(reporte);
        System.out.println("[REPORTE] #" + reporte.getId() + " | "
            + reportante.getUsername() + " reportó a " + reportado.getUsername()
            + " (scrimmage #" + scrimmageId + ") | Estado: " + reporte.getEstado());
        return reporte;
    }

    @Override
    public List<ReporteConducta> obtenerReportes() {
        return new ArrayList<ReporteConducta>(reportes);
    }

    @Override
    public List<Estadistica> obtenerEstadisticas(Long scrimmageId) {
        List<Estadistica> lista = estadisticasPorScrimmage.get(scrimmageId);
        return lista != null ? new ArrayList<Estadistica>(lista) : new ArrayList<Estadistica>();
    }
}
