package escrims.domain.event;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;

// Evento de dominio: notifica un cambio de estado del scrimmage
public class CambioEstadoEvent implements DomainEvent {

    private Scrimmage     scrimmage;
    private LocalDateTime fechaEvento;
    private String        estadoAnterior;
    private String        estadoNuevo;

    public CambioEstadoEvent(Scrimmage scrimmage, LocalDateTime fechaEvento,
                              String estadoAnterior, String estadoNuevo) {
        this.scrimmage      = scrimmage;
        this.fechaEvento    = fechaEvento;
        this.estadoAnterior = estadoAnterior;
        this.estadoNuevo    = estadoNuevo;
    }

    @Override
    public String construirMensaje() {
        return "Scrimmage #" + scrimmage.getId()
               + " cambió de '" + estadoAnterior + "' a '" + estadoNuevo + "'";
    }

    @Override
    public List<Usuario> obtenerDestinatarios() {
        return scrimmage.obtenerTodosLosJugadores();
    }

    @Override public Scrimmage     obtenerScrimmage() { return scrimmage;   }
    @Override public LocalDateTime obtenerFecha()     { return fechaEvento; }
}
