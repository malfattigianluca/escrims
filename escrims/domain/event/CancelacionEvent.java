package escrims.domain.event;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;

// Evento de dominio: el scrimmage fue cancelado
public class CancelacionEvent implements DomainEvent {

    private Scrimmage     scrimmage;
    private LocalDateTime fechaEvento;
    private String        motivo;

    public CancelacionEvent(Scrimmage scrimmage, LocalDateTime fechaEvento, String motivo) {
        this.scrimmage   = scrimmage;
        this.fechaEvento = fechaEvento;
        this.motivo      = motivo;
    }

    @Override
    public String construirMensaje() {
        return "Scrimmage #" + scrimmage.getId() + " cancelado. Motivo: " + motivo;
    }

    @Override
    public List<Usuario> obtenerDestinatarios() {
        return scrimmage.obtenerTodosLosJugadores();
    }

    @Override public Scrimmage     obtenerScrimmage() { return scrimmage;   }
    @Override public LocalDateTime obtenerFecha()     { return fechaEvento; }
}
