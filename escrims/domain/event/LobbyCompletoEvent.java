package escrims.domain.event;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;

// Evento de dominio: el lobby alcanzó el cupo máximo y espera confirmaciones
public class LobbyCompletoEvent implements DomainEvent {

    private Scrimmage     scrimmage;
    private LocalDateTime fechaEvento;

    public LobbyCompletoEvent(Scrimmage scrimmage, LocalDateTime fechaEvento) {
        this.scrimmage   = scrimmage;
        this.fechaEvento = fechaEvento;
    }

    @Override
    public String construirMensaje() {
        return "¡Lobby completo! Confirmá tu participación en el scrimmage #"
               + scrimmage.getId();
    }

    @Override
    public List<Usuario> obtenerDestinatarios() {
        return scrimmage.obtenerTodosLosJugadores();
    }

    @Override public Scrimmage     obtenerScrimmage() { return scrimmage;   }
    @Override public LocalDateTime obtenerFecha()     { return fechaEvento; }
}
