package escrims.controller;

import escrims.domain.Estadistica;
import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.ReporteConducta;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.command.ScrimCommand;
import escrims.facade.ScrimmageFacade;
import java.time.LocalDateTime;
import java.util.List;

// Controller: recibe peticiones de la UI/consola y las delega en la Facade
public class ScrimmageController {

    private ScrimmageFacade scrimmageFacade;

    public ScrimmageController(ScrimmageFacade scrimmageFacade) {
        this.scrimmageFacade = scrimmageFacade;
    }

    public Scrimmage crearScrimmage(int cupos, FormatoJuego formato, Region region,
                                    int latenciaMax, LocalDateTime fechaHora,
                                    int duracionMinutos, Juego juego,
                                    RangoPermitido rangoPermitido, Usuario creador) {
        return scrimmageFacade.crearScrimmage(cupos, formato, region,
                latenciaMax, fechaHora, duracionMinutos, juego, rangoPermitido, creador);
    }

    public List<Scrimmage> buscarScrimmages(Juego juego, Region region) {
        return scrimmageFacade.buscarScrimmages(juego, region);
    }

    public void postularse(Long scrimmageId, Usuario usuario, Rol rol) {
        scrimmageFacade.postularseAScrimmage(scrimmageId, usuario, rol);
    }

    public void confirmarParticipacion(Long scrimmageId, Usuario usuario) {
        scrimmageFacade.confirmarParticipacion(scrimmageId, usuario);
    }

    public void cancelarScrimmage(Long scrimmageId, Usuario organizador) {
        scrimmageFacade.cancelarScrimmage(scrimmageId, organizador);
    }

    public void iniciarScrimmage(Long scrimmageId) {
        scrimmageFacade.iniciarScrimmage(scrimmageId);
    }

    public void finalizarScrimmage(Long scrimmageId) {
        scrimmageFacade.finalizarScrimmage(scrimmageId);
    }

    public void ejecutarAccion(ScrimCommand command, Scrimmage scrimmage) {
        scrimmageFacade.ejecutarAccion(command, scrimmage);
    }

    public void deshacerAccion(Scrimmage scrimmage) {
        scrimmageFacade.deshacerAccion(scrimmage);
    }

    public void iniciarScrimmagesProgramados() {
        scrimmageFacade.iniciarScrimmagesProgramados();
    }

    public ReporteConducta reportar(Long scrimmageId, Usuario reportante, Usuario reportado) {
        return scrimmageFacade.reportar(scrimmageId, reportante, reportado);
    }

    public List<ReporteConducta> obtenerReportes() {
        return scrimmageFacade.obtenerReportes();
    }

    public List<Estadistica> obtenerEstadisticas(Long scrimmageId) {
        return scrimmageFacade.obtenerEstadisticas(scrimmageId);
    }
}
