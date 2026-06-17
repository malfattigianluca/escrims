package escrims.typeobject;

// Type Object pattern
public class EstadoConfirmacion {

    private final String nombre;

    public static final EstadoConfirmacion CONFIRMADO = new EstadoConfirmacion("CONFIRMADO");
    public static final EstadoConfirmacion PENDIENTE  = new EstadoConfirmacion("PENDIENTE");

    private EstadoConfirmacion(String nombre) {
        this.nombre = nombre;
    }

    public boolean esConfirmado() { return this == CONFIRMADO; }
    public boolean esPendiente()  { return this == PENDIENTE;  }

    @Override
    public String toString() { return nombre; }
}
