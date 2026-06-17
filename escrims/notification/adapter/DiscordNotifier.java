package escrims.notification.adapter;

import escrims.domain.Notificacion;
import escrims.notification.Notifier;
import escrims.typeobject.CanalNotificacion;

// Adapter concreto: adapta DiscordCliente a la interfaz Notifier
public class DiscordNotifier implements Notifier {

    private DiscordCliente discordCliente;

    public DiscordNotifier(DiscordCliente discordCliente) {
        this.discordCliente = discordCliente;
    }

    @Override
    public boolean soporta(CanalNotificacion canal) {
        return canal.equals(CanalNotificacion.DISCORD);
    }

    @Override
    public void enviar(Notificacion notificacion) {
        System.out.println("[ADAPTER] DiscordNotifier procesando...");
        discordCliente.enviarMensajeDiscord(
            notificacion.getDestinatario().getUsername(),
            notificacion.getMensaje()
        );
        notificacion.marcarComoEnviada();
    }
}
