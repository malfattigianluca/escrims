package escrims.notification.adapter;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

// Cliente REAL de Discord: POST al Webhook URL del canal.
// Extiende DiscordCliente para ser inyectable en DiscordNotifier sin cambios.
// Solo necesita una URL de Webhook — no requiere bot ni permisos especiales.
public class DiscordClienteReal extends DiscordCliente {

    private final String webhookUrl;
    // HttpClient es thread-safe y reusable (Java 11+, sin dependencias externas)
    private final HttpClient http;

    public DiscordClienteReal(String webhookUrl) {
        this.webhookUrl = webhookUrl;
        this.http       = HttpClient.newHttpClient();
    }

    @Override
    public void enviarMensajeDiscord(String usuario, String mensaje) {
        try {
            String contenido = escaparJson("**[eScrims]** " + usuario + " — " + mensaje);
            String json      = "{\"content\": \"" + contenido + "\"}";

            HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(webhookUrl))
                .header("Content-Type", "application/json; charset=UTF-8")
                .POST(HttpRequest.BodyPublishers.ofString(json))
                .build();

            HttpResponse<String> respuesta = http.send(request,
                                                       HttpResponse.BodyHandlers.ofString());

            // Discord devuelve 204 No Content cuando el mensaje se envió bien
            if (respuesta.statusCode() == 204 || respuesta.statusCode() == 200) {
                System.out.println("[ADAPTER-DISCORD] Mensaje enviado al canal de Discord");
            } else {
                System.out.println("[ADAPTER-DISCORD] Error HTTP " + respuesta.statusCode()
                                   + ": " + respuesta.body());
            }
        } catch (Exception e) {
            System.out.println("[ADAPTER-DISCORD] Error al enviar webhook: " + e.getMessage());
        }
    }

    private String escaparJson(String texto) {
        return texto.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r");
    }
}
