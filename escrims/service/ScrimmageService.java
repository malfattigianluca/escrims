package escrims.service;

import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.Postulacion;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.event.CambioEstadoEvent;
import escrims.domain.event.IEventPublisher;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Servicio de scrimmages: orquesta la creación y ciclo de vida de cada scrimmage
public class ScrimmageService implements IScrimmageService {

    private List<Scrimmage> scrimmages;
    private IEventPublisher eventBus;
    private long            contadorId;

    public ScrimmageService(IEventPublisher eventBus) {
        this.scrimmages = new ArrayList<Scrimmage>();
        this.eventBus   = eventBus;
        this.contadorId = 0L;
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
        scrimmage.setEventPublisher(eventBus);
        scrimmages.add(scrimmage);
        System.out.println("[SERVICE] Scrimmage #" + scrimmage.getId()
                           + " creado por " + creador.getUsername());
        eventBus.publicar(new CambioEstadoEvent(scrimmage, LocalDateTime.now(), "", "Buscando jugadores"));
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
        obtenerPorId(scrimmageId).finalizar();
    }
}
