package escrims.notification;

import escrims.domain.Notificacion;
import escrims.domain.Usuario;
import escrims.domain.event.DomainEvent;
import escrims.typeobject.CanalNotificacion;

// Interfaz del servicio de notificaciones
public interface INotificacionService {

    void notificar(DomainEvent event);
    void notificarUsuario(Usuario usuario, Notificacion notificacion);
    void enviarPorCanal(Notificacion notificacion, CanalNotificacion canal);
}
