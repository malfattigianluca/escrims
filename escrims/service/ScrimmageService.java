package escrims.service;

import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.event.IEventPublisher;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Servicio de scrimmages: orquesta la creación y ciclo de vida de cada scrimmage
public class ScrimmageService implements IScrimmageService {

    private List<Scrimmage>  scrimmages;
    private IEventPublisher  eventPublisher;
    private long             contadorId;

    public ScrimmageService(IEventPublisher eventPublisher) {
        this.scrimmages     = new ArrayList<Scrimmage>();
        this.eventPublisher = eventPublisher;
        this.contadorId     = 0L;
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
        obtenerPorId(scrimmageId).postular(usuario, rol);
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
        obtenerPorId(scrimmageId).finalizar();
    }
}
