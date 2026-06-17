package escrims.notification;

import escrims.domain.Notificacion;
import escrims.typeobject.CanalNotificacion;

// Interfaz del patrón Adapter: abstrae el canal de envío concreto
public interface Notifier {

    void    enviar(Notificacion notificacion);
    boolean soporta(CanalNotificacion canal);
}
