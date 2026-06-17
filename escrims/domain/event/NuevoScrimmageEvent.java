package escrims.domain.event;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Evento publicado al crear un scrimmage; usado por AlertaScrimmageObserver
public class NuevoScrimmageEvent implements DomainEvent {

    private Scrimmage     scrimmage;
    private LocalDateTime fecha;

    public NuevoScrimmageEvent(Scrimmage scrimmage, LocalDateTime fecha) {
        this.scrimmage = scrimmage;
        this.fecha     = fecha;
    }

    @Override
    public Scrimmage obtenerScrimmage() { return scrimmage; }

    @Override
    public LocalDateTime obtenerFecha() { return fecha; }

    @Override
    public List<Usuario> obtenerDestinatarios() {
        return new ArrayList<Usuario>(); // las alertas deciden a quién notificar
    }

    @Override
    public String construirMensaje() {
        return "Nuevo scrimmage #" + scrimmage.getId()
            + " | " + scrimmage.getJuego().getNombre()
            + " " + scrimmage.getFormato().getNombre()
            + " | " + scrimmage.getRegion().getNombre()
            + " | Rango: " + scrimmage.getRangoPermitido().getRangoMin().getNombre()
            + "-" + scrimmage.getRangoPermitido().getRangoMax().getNombre()
            + " | Lat. max: " + scrimmage.getLatenciaMax() + " ms";
    }
}
