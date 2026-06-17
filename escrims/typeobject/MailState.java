package escrims.typeobject;

// Type Object pattern
public class MailState {

    private final String nombre;

    public static final MailState VERIFICADO = new MailState("VERIFICADO");
    public static final MailState PENDIENTE  = new MailState("PENDIENTE");

    private MailState(String nombre) {
        this.nombre = nombre;
    }

    public boolean estaVerificado() { return this == VERIFICADO; }

    @Override
    public String toString() { return nombre; }
}
