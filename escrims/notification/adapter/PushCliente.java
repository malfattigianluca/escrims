package escrims.notification.adapter;

// Cliente externo simulado: servicio de notificaciones push móviles
public class PushCliente {

    public void enviarPush(String destinatario, String titulo, String mensaje) {
        System.out.println("[ADAPTER-PUSH] Enviando Push a " + destinatario
                           + ": " + mensaje);
    }
}
