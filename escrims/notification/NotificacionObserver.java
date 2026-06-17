package escrims.notification;

import escrims.domain.Notificacion;
import escrims.domain.Usuario;
import escrims.domain.event.DomainEvent;
import escrims.domain.event.ScrimmageObserver;
import escrims.typeobject.CanalNotificacion;
import escrims.typeobject.TipoNotificacion;

// Observer concreto del patrón Observer: convierte eventos de dominio en notificaciones
public class NotificacionObserver implements ScrimmageObserver {

    private INotificacionService notificacionService;

    public NotificacionObserver(INotificacionService notificacionService) {
        this.notificacionService = notificacionService;
    }

    @Override
    public void actualizar(DomainEvent event) {
        System.out.println("[OBSERVER] NotificacionObserver recibió evento: "
                           + event.construirMensaje());
        for (Usuario destinatario : event.obtenerDestinatarios()) {
            Notificacion notificacion = new Notificacion(
                destinatario,
                TipoNotificacion.CAMBIO_ESTADO,
                CanalNotificacion.EMAIL,
                event.construirMensaje()
            );
            notificacionService.notificarUsuario(destinatario, notificacion);
        }
    }
}
