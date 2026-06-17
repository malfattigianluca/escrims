package escrims.domain;

// Entidad de dominio
public class Juego {

    private Long    id;
    private String  nombre;
    private boolean activo;

    public Juego(Long id, String nombre) {
        this.id     = id;
        this.nombre = nombre;
        this.activo = true;
    }

    public void    activar()     { this.activo = true;  }
    public void    desactivar()  { this.activo = false; }
    public boolean estaActivo()  { return activo;       }

    public Long   getId()      { return id;     }
    public String getNombre()  { return nombre; }

    @Override
    public String toString() { return nombre; }
}
