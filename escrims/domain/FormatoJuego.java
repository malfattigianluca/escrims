package escrims.domain;

// Entidad de dominio: define estructura del scrimmage (ej. 3v3, 5v5)
public class FormatoJuego {

    private Long   id;
    private String nombre;
    private int    cantidadJugadoresPorEquipo;
    private int    cantidadEquipos;

    public FormatoJuego(Long id, String nombre,
                        int cantidadJugadoresPorEquipo, int cantidadEquipos) {
        this.id                          = id;
        this.nombre                      = nombre;
        this.cantidadJugadoresPorEquipo  = cantidadJugadoresPorEquipo;
        this.cantidadEquipos             = cantidadEquipos;
    }

    public int calcularCuposTotales() {
        return cantidadJugadoresPorEquipo * cantidadEquipos;
    }

    public boolean esValidoPara(Juego juego) {
        return true;
    }

    public Long   getId()                         { return id;                         }
    public String getNombre()                     { return nombre;                     }
    public int    getCantidadJugadoresPorEquipo() { return cantidadJugadoresPorEquipo; }
    public int    getCantidadEquipos()            { return cantidadEquipos;            }

    @Override
    public String toString() { return nombre; }
}
