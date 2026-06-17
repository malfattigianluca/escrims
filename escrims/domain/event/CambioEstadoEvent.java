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
        if (estadoAnterior.isEmpty()) {
            return "Nuevo scrimmage #" + scrimmage.getId()
                   + " | " + scrimmage.getJuego().getNombre()
                   + " " + scrimmage.getFormato().getNombre()
                   + " | " + scrimmage.getRegion().getNombre()
                   + " | Rango: " + scrimmage.getRangoPermitido().getRangoMin().getNombre()
                   + "-" + scrimmage.getRangoPermitido().getRangoMax().getNombre()
                   + " | Lat. max: " + scrimmage.getLatenciaMax() + " ms";
        }
        return "Scrimmage #" + scrimmage.getId()
               + " cambió de '" + estadoAnterior + "' a '" + estadoNuevo + "'";
    }

    @Override
    public List<Usuario> obtenerDestinatarios() {
        return scrimmage.obtenerTodosLosJugadores();
    }

    public String getEstadoAnterior() { return estadoAnterior; }
    public String getEstadoNuevo()    { return estadoNuevo;    }

    @Override public Scrimmage     obtenerScrimmage() { return scrimmage;   }
    @Override public LocalDateTime obtenerFecha()     { return fechaEvento; }
}
