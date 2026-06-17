package escrims.notification;

import escrims.notification.factory.DevNotifierFactory;
import escrims.notification.factory.NotifierFactory;
import escrims.notification.factory.ProdNotifierFactory;
import escrims.typeobject.CanalNotificacion;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NotifierFactoryTest {

    // ── DevNotifierFactory ─────────────────────────────────────────────────────

    @Test
    @DisplayName("DevNotifierFactory crea EmailNotifier no nulo que soporta canal EMAIL")
    void dev_crearEmail_soportaCanalEmail() {
        NotifierFactory factory = new DevNotifierFactory();
        Notifier notifier = factory.crearEmail();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.EMAIL));
    }

    @Test
    @DisplayName("DevNotifierFactory crea PushNotifier no nulo que soporta canal PUSH")
    void dev_crearPush_soportaCanalPush() {
        NotifierFactory factory = new DevNotifierFactory();
        Notifier notifier = factory.crearPush();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.PUSH));
    }

    @Test
    @DisplayName("DevNotifierFactory crea DiscordNotifier no nulo que soporta canal DISCORD")
    void dev_crearChat_soportaCanalDiscord() {
        NotifierFactory factory = new DevNotifierFactory();
        Notifier notifier = factory.crearChat();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.DISCORD));
    }

    @Test
    @DisplayName("EmailNotifier no soporta canal PUSH")
    void dev_emailNotifier_noSoportaPush() {
        Notifier email = new DevNotifierFactory().crearEmail();

        assertFalse(email.soporta(CanalNotificacion.PUSH));
    }

    @Test
    @DisplayName("PushNotifier no soporta canal EMAIL")
    void dev_pushNotifier_noSoportaEmail() {
        Notifier push = new DevNotifierFactory().crearPush();

        assertFalse(push.soporta(CanalNotificacion.EMAIL));
    }

    // ── ProdNotifierFactory ────────────────────────────────────────────────────
    // ProdNotifierFactory lee notificaciones.properties; si no existe carga valores
    // vacios pero igual debe instanciar los adapters correctamente.

    @Test
    @DisplayName("ProdNotifierFactory crea EmailNotifier no nulo que soporta canal EMAIL")
    void prod_crearEmail_soportaCanalEmail() {
        NotifierFactory factory = new ProdNotifierFactory();
        Notifier notifier = factory.crearEmail();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.EMAIL));
    }

    @Test
    @DisplayName("ProdNotifierFactory crea PushNotifier no nulo que soporta canal PUSH")
    void prod_crearPush_soportaCanalPush() {
        NotifierFactory factory = new ProdNotifierFactory();
        Notifier notifier = factory.crearPush();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.PUSH));
    }

    @Test
    @DisplayName("ProdNotifierFactory crea DiscordNotifier no nulo que soporta canal DISCORD")
    void prod_crearChat_soportaCanalDiscord() {
        NotifierFactory factory = new ProdNotifierFactory();
        Notifier notifier = factory.crearChat();

        assertNotNull(notifier);
        assertTrue(notifier.soporta(CanalNotificacion.DISCORD));
    }
}
