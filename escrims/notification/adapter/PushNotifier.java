package escrims.notification.adapter;

import escrims.domain.Notificacion;
import escrims.notification.Notifier;
import escrims.typeobject.CanalNotificacion;

// Adapter concreto: adapta PushCliente a la interfaz Notifier
public class PushNotifier implements Notifier {

    private PushCliente pushCliente;

    public PushNotifier(PushCliente pushCliente) {
        this.pushCliente = pushCliente;
    }

    @Override
    public boolean soporta(CanalNotificacion canal) {
        return canal.equals(CanalNotificacion.PUSH);
    }

    @Override
    public void enviar(Notificacion notificacion) {
        System.out.println("[ADAPTER] PushNotifier procesando...");
        pushCliente.enviarPush(
            notificacion.getDestinatario().getUsername(),
            "eScrims",
            notificacion.getMensaje()
        );
        notificacion.marcarComoEnviada();
    }
}
