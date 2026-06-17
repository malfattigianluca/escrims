package escrims.domain;

// Entidad de dominio: representa un rango competitivo con límites MMR
public class Rango {

    private Long   id;
    private String nombre;
    private int    valorMMRMin;
    private int    valorMMRMax;

    public Rango(Long id, String nombre, int valorMMRMin, int valorMMRMax) {
        this.id          = id;
        this.nombre      = nombre;
        this.valorMMRMin = valorMMRMin;
        this.valorMMRMax = valorMMRMax;
    }

    // Devuelve true si este rango está contenido dentro del intervalo [min, max]
    public boolean estaDentroDelRango(Rango min, Rango max) {
        return this.valorMMRMin >= min.valorMMRMin && this.valorMMRMax <= max.valorMMRMax;
    }

    public Long   getId()          { return id;          }
    public String getNombre()      { return nombre;      }
    public int    getValorMMRMin() { return valorMMRMin; }
    public int    getValorMMRMax() { return valorMMRMax; }

    @Override
    public String toString() { return nombre; }
}
