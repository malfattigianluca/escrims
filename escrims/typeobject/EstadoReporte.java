package escrims.typeobject;

// Type Object pattern
public class EstadoReporte {

    private final String nombre;

    public static final EstadoReporte PENDIENTE = new EstadoReporte("PENDIENTE");
    public static final EstadoReporte APROBADO  = new EstadoReporte("APROBADO");
    public static final EstadoReporte RECHAZADO = new EstadoReporte("RECHAZADO");

    private EstadoReporte(String nombre) {
        this.nombre = nombre;
    }

    public boolean esPendiente()   { return this == PENDIENTE; }
    // Solo un reporte APROBADO habilita la sanción
    public boolean permiteSancion() { return this == APROBADO; }

    @Override
    public String toString() { return nombre; }
}
