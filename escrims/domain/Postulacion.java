package escrims.domain;

// Entidad de dominio: registra el intento de un usuario de unirse a un scrimmage
public class Postulacion {

    private Long              id;
    private Usuario           usuario;
    private Scrimmage         scrimmage;
    private Rol               rolDeseado;
    private EstadoPostulacion estado;

    public Postulacion(Long id, Usuario usuario, Scrimmage scrimmage, Rol rolDeseado) {
        this.id        = id;
        this.usuario   = usuario;
        this.scrimmage = scrimmage;
        this.rolDeseado = rolDeseado;
        this.estado    = new PostulacionPendiente();
    }

    public void aceptar() {
        estado.aceptar(this);
    }

    public void rechazar(String motivo) {
        estado.rechazar(this, motivo);
    }

    public boolean estaPendiente() {
        return estado.estaPendiente();
    }

    public void cambiarEstado(EstadoPostulacion nuevoEstado) {
        this.estado = nuevoEstado;
    }

    public Long    getId()          { return id;         }
    public Usuario getUsuario()     { return usuario;    }
    public Rol     getRolDeseado()  { return rolDeseado; }
}
