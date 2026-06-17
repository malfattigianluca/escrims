package escrims.typeobject;

// Type Object pattern: instancias controladas como constantes estáticas finales
public class CanalNotificacion {

    private final String nombre;

    public static final CanalNotificacion EMAIL   = new CanalNotificacion("EMAIL");
    public static final CanalNotificacion PUSH    = new CanalNotificacion("PUSH");
    public static final CanalNotificacion DISCORD = new CanalNotificacion("DISCORD");

    private CanalNotificacion(String nombre) {
        this.nombre = nombre;
    }

    public String obtenerNombre() {
        return nombre;
    }

    public boolean equals(CanalNotificacion otro) {
        if (otro == null) return false;
        return this.nombre.equals(otro.nombre);
    }

    @Override
    public String toString() {
        return nombre;
    }
}
