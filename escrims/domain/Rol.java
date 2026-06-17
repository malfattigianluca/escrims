package escrims.domain;

// Entidad de dominio
public class Rol {

    private Long   id;
    private String nombre;
    private Juego  juego;

    public Rol(Long id, String nombre, Juego juego) {
        this.id     = id;
        this.nombre = nombre;
        this.juego  = juego;
    }

    public boolean perteneceAJuego(Juego juego) {
        return this.juego.getId().equals(juego.getId());
    }

    public Long   getId()      { return id;     }
    public String getNombre()  { return nombre; }
    public Juego  getJuego()   { return juego;  }

    @Override
    public String toString() { return nombre; }
}
