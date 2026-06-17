package escrims.notification.adapter;

import javax.net.ssl.SSLSocket;
import javax.net.ssl.SSLSocketFactory;
import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.net.Socket;
import java.util.Base64;

// Cliente REAL de email: SMTP con STARTTLS (puerto 587).
// Extiende EmailCliente para ser inyectable en EmailNotifier sin cambios.
public class EmailClienteReal extends EmailCliente {

    private final String smtpHost;
    private final int    smtpPort;
    private final String usuario;
    private final String password;
    private final String remitente;

    public EmailClienteReal(String smtpHost, int smtpPort,
                             String usuario, String password, String remitente) {
        this.smtpHost  = smtpHost;
        this.smtpPort  = smtpPort;
        this.usuario   = usuario;
        this.password  = password;
        this.remitente = remitente;
    }

    @Override
    public void enviarEmail(String destinatario, String asunto, String cuerpo) {
        try {
            // 1. Conexión TCP plaintext al puerto STARTTLS
            Socket socket = new Socket(smtpHost, smtpPort);
            BufferedReader in  = reader(socket);
            PrintWriter    out = writer(socket);

            leer(in);                              // 220 greeting
            dialogo(out, in, "EHLO escrims.local"); // 250 capabilities
            dialogo(out, in, "STARTTLS");           // 220 ready to upgrade

            // 2. Upgrade a TLS sobre el mismo socket TCP
            SSLSocketFactory sslFactory = (SSLSocketFactory) SSLSocketFactory.getDefault();
            SSLSocket ssl = (SSLSocket) sslFactory.createSocket(socket, smtpHost, smtpPort, true);
            ssl.startHandshake();
            BufferedReader sIn  = reader(ssl);
            PrintWriter    sOut = writer(ssl);

            // 3. EHLO de nuevo sobre TLS
            dialogo(sOut, sIn, "EHLO escrims.local");

            // 4. Autenticación LOGIN (usuario y password en Base64)
            dialogo(sOut, sIn, "AUTH LOGIN");
            dialogo(sOut, sIn, Base64.getEncoder().encodeToString(usuario.getBytes("UTF-8")));
            dialogo(sOut, sIn, Base64.getEncoder().encodeToString(password.getBytes("UTF-8")));

            // 5. Sobre de correo
            dialogo(sOut, sIn, "MAIL FROM:<" + remitente + ">");
            dialogo(sOut, sIn, "RCPT TO:<" + destinatario + ">");

            // 6. Cuerpo del mensaje
            dialogo(sOut, sIn, "DATA");            // 354 Start input
            sOut.print("From: <" + remitente + ">\r\n");
            sOut.print("To: <" + destinatario + ">\r\n");
            sOut.print("Subject: " + asunto + "\r\n");
            sOut.print("Content-Type: text/plain; charset=UTF-8\r\n");
            sOut.print("MIME-Version: 1.0\r\n");
            sOut.print("\r\n");
            sOut.print(cuerpo + "\r\n");
            sOut.print(".\r\n");
            sOut.flush();
            leer(sIn);                             // 250 OK queued

            dialogo(sOut, sIn, "QUIT");
            ssl.close();
            socket.close();

            System.out.println("[ADAPTER-EMAIL] Email real enviado a " + destinatario);

        } catch (Exception e) {
            System.out.println("[ADAPTER-EMAIL] Error SMTP: " + e.getMessage());
        }
    }

    // Envía comando y lee respuesta completa (incluyendo respuestas multi-línea "250-...")
    private void dialogo(PrintWriter out, BufferedReader in, String cmd) throws Exception {
        out.print(cmd + "\r\n");
        out.flush();
        leer(in);
    }

    private void leer(BufferedReader in) throws Exception {
        String linea;
        do {
            linea = in.readLine();
        } while (linea != null && linea.length() > 3 && linea.charAt(3) == '-');
    }

    private BufferedReader reader(Socket s) throws Exception {
        return new BufferedReader(new InputStreamReader(s.getInputStream(), "UTF-8"));
    }

    private PrintWriter writer(Socket s) throws Exception {
        return new PrintWriter(new OutputStreamWriter(s.getOutputStream(), "UTF-8"), false);
    }
}
