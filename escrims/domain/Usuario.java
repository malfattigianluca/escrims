package escrims.domain;

import escrims.typeobject.MailState;

// Entidad de dominio: agregado raíz del jugador
public class Usuario {

    private Long              id;
    private String            username;
    private String            email;
    private String            passwordHash;
    private MailState         estadoVerificacionMail;
    private Region            region;
    private PerfilJugador     perfil;
    private ReputacionUsuario reputacion;

    public Usuario(Long id, String username, String email) {
        this.id                     = id;
        this.username               = username;
        this.email                  = email;
        this.estadoVerificacionMail = MailState.PENDIENTE;
        this.perfil                 = new PerfilJugador();
        this.reputacion             = new ReputacionUsuario();
    }

    public void verificarEmail() {
        this.estadoVerificacionMail = MailState.VERIFICADO;
    }

    public boolean estaVerificado() {
        return estadoVerificacionMail.estaVerificado();
    }

    public boolean puedePostularse() {
        return estaVerificado() && reputacion.puedePostularse();
    }

    public Long              getId()         { return id;         }
    public String            getUsername()   { return username;   }
    public String            getEmail()      { return email;      }
    public Region            getRegion()     { return region;     }
    public PerfilJugador     getPerfil()     { return perfil;     }
    public ReputacionUsuario getReputacion() { return reputacion; }

    public void setRegion(Region region) { this.region = region; }

    @Override
    public String toString() { return username; }
}
