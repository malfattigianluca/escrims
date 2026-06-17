package escrims.typeobject;

// Type Object pattern
public class LadoEquipo {

    private final String nombre;

    public static final LadoEquipo AZUL = new LadoEquipo("AZUL");
    public static final LadoEquipo ROJO = new LadoEquipo("ROJO");

    private LadoEquipo(String nombre) {
        this.nombre = nombre;
    }

    public LadoEquipo opuesto() {
        if (this == AZUL) return ROJO;
        return AZUL;
    }

    public String obtenerNombre() { return nombre; }

    @Override
    public String toString() { return nombre; }
}
