package escrims.notification.adapter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Cliente REAL de Push: Firebase Cloud Messaging (FCM) legacy HTTP API.
// Extiende PushCliente para ser inyectable en PushNotifier sin cambios.
// Requiere Server Key del proyecto Firebase y el device token del dispositivo.
public class PushClienteReal extends PushCliente {

    private final String fcmServerKey;
    private final String deviceToken;
    private final HttpClient http;

    private static final String FCM_URL = "https://fcm.googleapis.com/fcm/send";

    public PushClienteReal(String fcmServerKey, String deviceToken) {
        this.fcmServerKey = fcmServerKey;
        this.deviceToken  = deviceToken;
        this.http         = HttpClient.newHttpClient();
    }

    @Override
    public void enviarPush(String destinatario, String titulo, String mensaje) {
        try {
            String json = "{"
                + "\"to\": \""          + escaparJson(deviceToken) + "\","
                + "\"notification\": {"
                + "  \"title\": \""     + escaparJson(titulo)   + "\","
                + "  \"body\": \""      + escaparJson(mensaje)  + "\""
                + "},"
                + "\"data\": {"
                + "  \"usuario\": \""   + escaparJson(destinatario) + "\""
                + "}"
                + "}";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(FCM_URL))
                .header("Content-Type",  "application/json; charset=UTF-8")
                .header("Authorization", "key=" + fcmServerKey)
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> respuesta = http.send(request,
                                                       HttpResponse.BodyHandlers.ofString());

            if (respuesta.statusCode() == 200) {
                System.out.println("[ADAPTER-PUSH] Push FCM enviado a " + destinatario);
            } else {
                System.out.println("[ADAPTER-PUSH] Error FCM HTTP "
                                   + respuesta.statusCode() + ": " + respuesta.body());
            }
        } catch (Exception e) {
            System.out.println("[ADAPTER-PUSH] Error al enviar push: " + e.getMessage());
        }
    }

    private String escaparJson(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n");
    }
}
