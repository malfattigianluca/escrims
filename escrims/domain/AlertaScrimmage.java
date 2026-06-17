package escrims.domain;

// Entidad de dominio: alerta configurable que notifica cuando aparece un scrimmage coincidente
public class AlertaScrimmage {

    private static long contadorId = 1;

    private Long             id;
    private Usuario          usuario;
    private BusquedaScrimmage busqueda;
    private boolean          activa;

    public AlertaScrimmage(Usuario usuario, BusquedaScrimmage busqueda) {
        this.id       = contadorId++;
        this.usuario  = usuario;
        this.busqueda = busqueda;
        this.activa   = true;
    }

    public void activar()    { this.activa = true;  }
    public void desactivar() { this.activa = false; }

    public boolean debeNotificar(Scrimmage scrimmage) {
        return activa && busqueda.coincideCon(scrimmage);
    }

    public Long             getId()      { return id;      }
    public Usuario          getUsuario() { return usuario; }
    public BusquedaScrimmage getBusqueda() { return busqueda; }
    public boolean          isActiva()   { return activa;   }
}
