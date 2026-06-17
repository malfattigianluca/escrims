package escrims.notification.adapter;

// Cliente externo simulado: servicio de mensajería Discord
public class DiscordCliente {

    public void enviarMensajeDiscord(String usuario, String mensaje) {
        System.out.println("[ADAPTER-DISCORD] Enviando Discord a " + usuario
                           + ": " + mensaje);
    }
}
