package escrims.domain;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

// Entidad de dominio: datos de juego de un usuario
public class PerfilJugador {

    private Juego              juegoPrincipal;
    // clave: nombre del juego
    private HashMap<String, Rango> rangoPorJuego;
    private List<Rol>          rolesPreferidos;
    private int                latenciaPromedio;

    public PerfilJugador() {
        this.rangoPorJuego   = new HashMap<String, Rango>();
        this.rolesPreferidos = new ArrayList<Rol>();
        this.latenciaPromedio = 0;
    }

    public void actualizarRango(Juego juego, Rango rango) {
        rangoPorJuego.put(juego.getNombre(), rango);
    }

    public Rango obtenerRango(Juego juego) {
        return rangoPorJuego.get(juego.getNombre());
    }

    public void actualizarLatenciaPromedio(int latencia) {
        this.latenciaPromedio = latencia;
    }

    public void setJuegoPrincipal(Juego juego) {
        this.juegoPrincipal = juego;
    }

    public Juego          getJuegoPrincipal()  { return juegoPrincipal;  }
    public int            getLatenciaPromedio() { return latenciaPromedio; }
    public List<Rol>      getRolesPreferidos()  { return rolesPreferidos;  }
}
