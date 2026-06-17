package escrims.notification.factory;

import escrims.notification.Notifier;
import escrims.notification.adapter.DiscordClienteReal;
import escrims.notification.adapter.DiscordNotifier;
import escrims.notification.adapter.EmailClienteReal;
import escrims.notification.adapter.EmailNotifier;
import escrims.notification.adapter.PushClienteReal;
import escrims.notification.adapter.PushNotifier;
import java.io.FileInputStream;
import java.util.Properties;

// Factory concreta del patrón Abstract Factory: crea notifiers con clientes REALES.
// Lee credenciales de notificaciones.properties — nunca hardcodear en el código.
public class ProdNotifierFactory implements NotifierFactory {

    private final Properties config;

    public ProdNotifierFactory() {
        config = new Properties();
        try {
            FileInputStream fis = new FileInputStream("notificaciones.properties");
            config.load(fis);
            fis.close();
            System.out.println("[FACTORY] ProdNotifierFactory: configuración cargada.");
        } catch (Exception e) {
            System.out.println("[FACTORY] ADVERTENCIA: no se pudo leer notificaciones.properties — "
                               + e.getMessage());
        }
    }

    @Override
    public Notifier crearEmail() {
        System.out.println("[FACTORY] ProdNotifierFactory creando EmailNotifier (modo prod - SMTP real)");
        EmailClienteReal cliente = new EmailClienteReal(
            prop("email.host",      "smtp.gmail.com"),
            Integer.parseInt(prop("email.port", "587")),
            prop("email.usuario",   ""),
            prop("email.password",  ""),
            prop("email.remitente", "")
        );
        // EmailNotifier acepta EmailCliente; EmailClienteReal extiende EmailCliente → sin cambios
        return new EmailNotifier(cliente);
    }

    @Override
    public Notifier crearPush() {
        System.out.println("[FACTORY] ProdNotifierFactory creando PushNotifier (modo prod - FCM real)");
        PushClienteReal cliente = new PushClienteReal(
            prop("push.fcm.server.key",   ""),
            prop("push.fcm.device.token", "")
        );
        return new PushNotifier(cliente);
    }

    @Override
    public Notifier crearChat() {
        System.out.println("[FACTORY] ProdNotifierFactory creando DiscordNotifier (modo prod - Webhook real)");
        DiscordClienteReal cliente = new DiscordClienteReal(
            prop("discord.webhook.url", "")
        );
        return new DiscordNotifier(cliente);
    }

    private String prop(String clave, String defecto) {
        return config.getProperty(clave, defecto);
    }
}
