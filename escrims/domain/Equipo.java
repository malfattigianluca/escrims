package escrims.domain;

import escrims.typeobject.LadoEquipo;
import java.util.ArrayList;
import java.util.List;

// Entidad de dominio: un equipo dentro de un scrimmage
public class Equipo {

    private Long                     id;
    private String                   nombre;
    private LadoEquipo               lado;
    private int                      capacidadMaxima;
    private List<ParticipacionEquipo> participaciones;

    public Equipo(Long id, String nombre, LadoEquipo lado, int capacidadMaxima) {
        this.id              = id;
        this.nombre          = nombre;
        this.lado            = lado;
        this.capacidadMaxima = capacidadMaxima;
        this.participaciones = new ArrayList<ParticipacionEquipo>();
    }

    public void agregarJugador(Usuario usuario, Rol rol) {
        ParticipacionEquipo participacion = new ParticipacionEquipo(usuario, this, rol);
        participaciones.add(participacion);
    }

    public void asignarRol(Usuario usuario, Rol rol) {
        for (ParticipacionEquipo p : participaciones) {
            if (p.getUsuario().getId().equals(usuario.getId())) {
                p.setRolAsignado(rol);
                break;
            }
        }
    }

    // Usado por SwapJugadoresCommand para mover jugadores entre equipos
    public void removerJugador(Usuario usuario) {
        ParticipacionEquipo aRemover = null;
        for (ParticipacionEquipo p : participaciones) {
            if (p.getUsuario().getId().equals(usuario.getId())) {
                aRemover = p;
                break;
            }
        }
        if (aRemover != null) {
            participaciones.remove(aRemover);
        }
    }

    public boolean estaLleno() {
        return participaciones.size() >= capacidadMaxima;
    }

    public List<Usuario> obtenerJugadores() {
        List<Usuario> jugadores = new ArrayList<Usuario>();
        for (ParticipacionEquipo p : participaciones) {
            jugadores.add(p.getUsuario());
        }
        return jugadores;
    }

    public Long                      getId()              { return id;              }
    public String                    getNombre()          { return nombre;          }
    public LadoEquipo                getLado()            { return lado;            }
    public int                       getCapacidadMaxima() { return capacidadMaxima; }
    public List<ParticipacionEquipo> getParticipaciones() { return participaciones; }
}
