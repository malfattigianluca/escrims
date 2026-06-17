package escrims.facade;

import escrims.domain.Estadistica;
import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.ReporteConducta;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.command.GestorDeAcciones;
import escrims.domain.command.ScrimCommand;
import escrims.notification.INotificacionService;
import escrims.service.IMatchmakingService;
import escrims.service.IScrimmageSchedulerService;
import escrims.service.IScrimmageService;
import java.time.LocalDateTime;
import java.util.List;

// Fachada del patrón Facade: punto de entrada único para la capa de presentación
public class ScrimmageFacade {

    private IScrimmageService         scrimmageService;
    private IMatchmakingService       matchmakingService;
    private INotificacionService      notificacionService;
    private IScrimmageSchedulerService schedulerService;
    private GestorDeAcciones          gestorDeAcciones;

    public ScrimmageFacade(IScrimmageService scrimmageService,
                           IMatchmakingService matchmakingService,
                           INotificacionService notificacionService,
                           IScrimmageSchedulerService schedulerService,
                           GestorDeAcciones gestorDeAcciones) {
        this.scrimmageService   = scrimmageService;
        this.matchmakingService = matchmakingService;
        this.notificacionService = notificacionService;
        this.schedulerService   = schedulerService;
        this.gestorDeAcciones   = gestorDeAcciones;
    }

    public Scrimmage crearScrimmage(int cupos, FormatoJuego formato, Region region,
                                    int latenciaMax, LocalDateTime fechaHora,
                                    int duracionMinutos, Juego juego,
                                    RangoPermitido rangoPermitido, Usuario creador) {
        return scrimmageService.crearScrimmage(cupos, formato, region,
                latenciaMax, fechaHora, duracionMinutos, juego, rangoPermitido, creador);
    }

    public List<Scrimmage> buscarScrimmages(Juego juego, Region region) {
        return scrimmageService.buscarScrimmages(juego, region);
    }

    public void postularseAScrimmage(Long scrimmageId, Usuario usuario, Rol rol) {
        scrimmageService.postular(scrimmageId, usuario, rol);
    }

    public void confirmarParticipacion(Long scrimmageId, Usuario usuario) {
        scrimmageService.confirmar(scrimmageId, usuario);
    }

    public void cancelarScrimmage(Long scrimmageId, Usuario organizador) {
        scrimmageService.cancelar(scrimmageId, organizador);
    }

    public void iniciarScrimmage(Long scrimmageId) {
        scrimmageService.iniciar(scrimmageId);
    }

    public void finalizarScrimmage(Long scrimmageId) {
        scrimmageService.finalizar(scrimmageId);
    }

    public void ejecutarAccion(ScrimCommand command, Scrimmage scrimmage) {
        gestorDeAcciones.ejecutar(command, scrimmage);
    }

    public void deshacerAccion(Scrimmage scrimmage) {
        gestorDeAcciones.deshacer(scrimmage);
    }

    public void iniciarScrimmagesProgramados() {
        schedulerService.iniciarScrimmagesProgramados();
    }

    public ReporteConducta reportar(Long scrimmageId, Usuario reportante, Usuario reportado) {
        return scrimmageService.reportar(scrimmageId, reportante, reportado);
    }

    public List<ReporteConducta> obtenerReportes() {
        return scrimmageService.obtenerReportes();
    }

    public List<Estadistica> obtenerEstadisticas(Long scrimmageId) {
        return scrimmageService.obtenerEstadisticas(scrimmageId);
    }
}
