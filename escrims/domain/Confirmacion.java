package escrims.domain;

import escrims.typeobject.EstadoConfirmacion;

// Entidad de dominio: registra la confirmacion de participacion de un jugador
public class Confirmacion {

    private Long               id;
    private Usuario            usuario;
    private Scrimmage          scrimmage;
    private EstadoConfirmacion estado;

    public Confirmacion(Long id, Usuario usuario, Scrimmage scrimmage) {
        this.id        = id;
        this.usuario   = usuario;
        this.scrimmage = scrimmage;
        this.estado    = EstadoConfirmacion.PENDIENTE;
    }

    public void confirmar() {
        this.estado = EstadoConfirmacion.CONFIRMADO;
    }

    public boolean estaConfirmado() {
        return estado.esConfirmado();
    }

    public Long    getId()      { return id;      }
    public Usuario getUsuario() { return usuario; }
}
