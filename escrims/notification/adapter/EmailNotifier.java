package escrims.notification.adapter;

import escrims.domain.Notificacion;
import escrims.notification.Notifier;
import escrims.typeobject.CanalNotificacion;

// Adapter concreto: adapta EmailCliente a la interfaz Notifier
public class EmailNotifier implements Notifier {

    private EmailCliente emailCliente;

    public EmailNotifier(EmailCliente emailCliente) {
        this.emailCliente = emailCliente;
    }

    @Override
    public boolean soporta(CanalNotificacion canal) {
        return canal.equals(CanalNotificacion.EMAIL);
    }

    @Override
    public void enviar(Notificacion notificacion) {
        System.out.println("[ADAPTER] EmailNotifier procesando...");
        emailCliente.enviarEmail(
            notificacion.getDestinatario().getUsername(),
            "eScrims - Notificación",
            notificacion.getMensaje()
        );
        notificacion.marcarComoEnviada();
    }
}
