package escrims.notification.adapter;

// Cliente externo simulado: servicio de email
public class EmailCliente {

    public void enviarEmail(String destinatario, String asunto, String cuerpo) {
        System.out.println("[ADAPTER-EMAIL] Enviando email a " + destinatario
                           + ": " + cuerpo);
    }
}
