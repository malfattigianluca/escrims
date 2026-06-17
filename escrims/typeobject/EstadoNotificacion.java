package escrims.typeobject;

// Type Object pattern
public class EstadoNotificacion {

    private final String nombre;

    public static final EstadoNotificacion ENVIADA  = new EstadoNotificacion("ENVIADA");
    public static final EstadoNotificacion FALLIDA  = new EstadoNotificacion("FALLIDA");
    public static final EstadoNotificacion PENDIENTE = new EstadoNotificacion("PENDIENTE");

    private EstadoNotificacion(String nombre) {
        this.nombre = nombre;
    }

    public boolean esEnviada()   { return this == ENVIADA;  }
    public boolean esFallida()   { return this == FALLIDA;  }
    public boolean esPendiente() { return this == PENDIENTE; }

    @Override
    public String toString() { return nombre; }
}
