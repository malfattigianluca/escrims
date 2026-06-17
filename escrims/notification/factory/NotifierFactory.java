package escrims.notification.factory;

import escrims.notification.Notifier;

// Interfaz del patrón Abstract Factory: define la creación de notifiers por canal
public interface NotifierFactory {

    Notifier crearEmail();
    Notifier crearPush();
    Notifier crearChat();
}
