package escrims.domain;

// Entidad de dominio: criterios de búsqueda de un scrimmage para un usuario
public class BusquedaScrimmage {

    private Long         id;
    private Usuario      usuario;
    private Juego        juego;
    private FormatoJuego formatoJuego;
    private Region       region;
    private Rango        rangoMin;
    private Rango        rangoMax;
    private int          latenciaMax;

    public BusquedaScrimmage(Long id, Usuario usuario, Juego juego,
                              FormatoJuego formatoJuego, Region region,
                              Rango rangoMin, Rango rangoMax, int latenciaMax) {
        this.id           = id;
        this.usuario      = usuario;
        this.juego        = juego;
        this.formatoJuego = formatoJuego;
        this.region       = region;
        this.rangoMin     = rangoMin;
        this.rangoMax     = rangoMax;
        this.latenciaMax  = latenciaMax;
    }

    public boolean coincideCon(Scrimmage scrimmage) {
        boolean mismoJuego   = this.juego.getId().equals(scrimmage.getJuego().getId());
        boolean mismaRegion  = this.region.getId().equals(scrimmage.getRegion().getId());
        boolean rangoValido  = scrimmage.getRangoPermitido().contiene(rangoMin);
        return mismoJuego && mismaRegion && rangoValido;
    }

    public Long         getId()           { return id;           }
    public Usuario      getUsuario()      { return usuario;      }
    public Juego        getJuego()        { return juego;        }
    public FormatoJuego getFormatoJuego() { return formatoJuego; }
    public Region       getRegion()       { return region;       }
    public Rango        getRangoMin()     { return rangoMin;     }
    public Rango        getRangoMax()     { return rangoMax;     }
    public int          getLatenciaMax()  { return latenciaMax;  }
}
