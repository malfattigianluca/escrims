package escrims.domain.event;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.time.LocalDateTime;
import java.util.List;

// Interfaz del patrón Observer: contrato común para todos los eventos de dominio
public interface DomainEvent {

    Scrimmage       obtenerScrimmage();
    LocalDateTime   obtenerFecha();
    List<Usuario>   obtenerDestinatarios();
    String          construirMensaje();
}
