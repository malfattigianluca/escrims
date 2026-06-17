package escrims.notification;

import escrims.domain.Notificacion;
import escrims.domain.Usuario;
import escrims.domain.event.DomainEvent;
import escrims.notification.factory.NotifierFactory;
import escrims.typeobject.CanalNotificacion;
import escrims.typeobject.TipoNotificacion;
import java.util.ArrayList;
import java.util.List;

// Servicio de notificaciones: coordina Factory y Adapters para enviar mensajes
public class NotificacionService implements INotificacionService {

    private List<Notifier>  notifiers;
    private NotifierFactory factory;

    public NotificacionService(NotifierFactory factory) {
        this.factory   = factory;
        this.notifiers = new ArrayList<Notifier>();
        notifiers.add(factory.crearEmail());
        notifiers.add(factory.crearPush());
        notifiers.add(factory.crearChat());
    }

    @Override
    public void notificar(DomainEvent event) {
        for (Usuario destinatario : event.obtenerDestinatarios()) {
            Notificacion notificacion = new Notificacion(
                destinatario,
                TipoNotificacion.CAMBIO_ESTADO,
                CanalNotificacion.EMAIL,
                event.construirMensaje()
            );
            notificarUsuario(destinatario, notificacion);
        }
    }

    @Override
    public void notificarUsuario(Usuario usuario, Notificacion notificacion) {
        enviarPorCanal(notificacion, CanalNotificacion.EMAIL);
    }

    @Override
    public void enviarPorCanal(Notificacion notificacion, CanalNotificacion canal) {
        for (Notifier notifier : notifiers) {
            if (notifier.soporta(canal)) {
                notifier.enviar(notificacion);
                return;
            }
        }
        System.out.println("[NOTIFICACION] No hay notifier para canal: "
                           + canal.obtenerNombre());
    }
}
