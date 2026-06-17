package escrims.notification.factory;

import escrims.notification.Notifier;
import escrims.notification.adapter.DiscordCliente;
import escrims.notification.adapter.DiscordNotifier;
import escrims.notification.adapter.EmailCliente;
import escrims.notification.adapter.EmailNotifier;
import escrims.notification.adapter.PushCliente;
import escrims.notification.adapter.PushNotifier;

// Factory concreta del patrón Abstract Factory: crea notifiers en modo desarrollo
public class DevNotifierFactory implements NotifierFactory {

    @Override
    public Notifier crearEmail() {
        System.out.println("[FACTORY] DevNotifierFactory creando EmailNotifier (modo dev)");
        return new EmailNotifier(new EmailCliente());
    }

    @Override
    public Notifier crearPush() {
        System.out.println("[FACTORY] DevNotifierFactory creando PushNotifier (modo dev)");
        return new PushNotifier(new PushCliente());
    }

    @Override
    public Notifier crearChat() {
        System.out.println("[FACTORY] DevNotifierFactory creando DiscordNotifier (modo dev)");
        return new DiscordNotifier(new DiscordCliente());
    }
}
