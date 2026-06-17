package escrims.domain;

// Entidad de dominio: métricas de un jugador en un scrimmage específico
public class Estadistica {

    private static long contadorId = 1;

    private Long      id;
    private Scrimmage scrimmage;
    private Usuario   usuario;
    private int       kills;
    private int       assists;
    private int       deaths;
    private boolean   mvp;

    public Estadistica(Scrimmage scrimmage, Usuario usuario) {
        this.id        = contadorId++;
        this.scrimmage = scrimmage;
        this.usuario   = usuario;
        this.kills     = 0;
        this.assists   = 0;
        this.deaths    = 0;
        this.mvp       = false;
    }

    public double calcularKDA() {
        int denominador = Math.max(1, deaths);
        return (double)(kills + assists) / denominador;
    }

    public void marcarComoMVP() { this.mvp = true; }

    public void setKills(int kills)     { this.kills   = kills;   }
    public void setAssists(int assists) { this.assists  = assists; }
    public void setDeaths(int deaths)   { this.deaths   = deaths;  }

    public Long    getId()       { return id;       }
    public Usuario getUsuario()  { return usuario;  }
    public int     getKills()    { return kills;    }
    public int     getAssists()  { return assists;  }
    public int     getDeaths()   { return deaths;   }
    public boolean isMvp()       { return mvp;      }
}
