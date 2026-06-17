package escrims.typeobject;

// Type Object pattern
public class TipoNotificacion {

    private final String nombre;

    public static final TipoNotificacion LOBBY_COMPLETO = new TipoNotificacion("LOBBY_COMPLETO");
    public static final TipoNotificacion CAMBIO_ESTADO  = new TipoNotificacion("CAMBIO_ESTADO");
    public static final TipoNotificacion CANCELACION    = new TipoNotificacion("CANCELACION");

    private TipoNotificacion(String nombre) {
        this.nombre = nombre;
    }

    // Solo LOBBY_COMPLETO requiere confirmacion del jugador
    public boolean requiereConfirmacion() {
        return this == LOBBY_COMPLETO;
    }

    @Override
    public String toString() { return nombre; }
}
