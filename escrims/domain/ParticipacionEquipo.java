package escrims.domain;

// Entidad de dominio: vincula un usuario a un equipo dentro de un scrimmage
public class ParticipacionEquipo {

    private static long contadorId = 1;

    private Long    id;
    private Usuario usuario;
    private Equipo  equipo;
    private Rol     rolAsignado;
    private boolean titular;

    public ParticipacionEquipo(Usuario usuario, Equipo equipo, Rol rolAsignado) {
        this.id          = contadorId++;
        this.usuario     = usuario;
        this.equipo      = equipo;
        this.rolAsignado = rolAsignado;
        this.titular     = false;
    }

    public void cambiarRol(Rol rol)       { this.rolAsignado = rol;   }
    public void marcarComoTitular()       { this.titular = true;      }
    public void setRolAsignado(Rol rol)   { this.rolAsignado = rol;   }

    public Long    getId()           { return id;          }
    public Usuario getUsuario()      { return usuario;     }
    public Equipo  getEquipo()       { return equipo;      }
    public Rol     getRolAsignado()  { return rolAsignado; }
    public boolean esTitular()       { return titular;     }

    public void setEquipo(Equipo equipo) { this.equipo = equipo; }
}
