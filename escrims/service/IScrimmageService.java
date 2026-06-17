package escrims.service;

import escrims.domain.Estadistica;
import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.ReporteConducta;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;

// Interfaz del servicio de scrimmages
public interface IScrimmageService {

    Scrimmage      crearScrimmage(int cupos, FormatoJuego formato, Region region,
                                  int latenciaMax, LocalDateTime fechaHora,
                                  int duracionMinutos, Juego juego,
                                  RangoPermitido rangoPermitido, Usuario creador);

    List<Scrimmage> buscarScrimmages(Juego juego, Region region);
    Scrimmage       obtenerPorId(Long id);
    List<Scrimmage> obtenerTodos();

    void postular(Long scrimmageId, Usuario usuario, Rol rol);
    void confirmar(Long scrimmageId, Usuario usuario);
    void cancelar(Long scrimmageId, Usuario organizador);
    void iniciar(Long scrimmageId);
    void finalizar(Long scrimmageId);

    ReporteConducta      reportar(Long scrimmageId, Usuario reportante, Usuario reportado);
    List<ReporteConducta> obtenerReportes();
    List<Estadistica>    obtenerEstadisticas(Long scrimmageId);
}
