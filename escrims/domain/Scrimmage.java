package escrims.domain;

import escrims.domain.event.CambioEstadoEvent;
import escrims.domain.event.DomainEvent;
import escrims.domain.event.IEventPublisher;
import escrims.domain.state.BuscandoJugadoresState;
import escrims.domain.state.ScrimmageState;
import escrims.typeobject.LadoEquipo;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// Contexto del patrón State: delega todas las operaciones en el estado actual
public class Scrimmage {

    private Long             id;
    private ScrimmageState   estado;
    private int              cupos;
    private FormatoJuego     formato;
    private Region           region;
    private int              latenciaMax;
    private LocalDateTime    fechaHora;
    private int              duracionMinutos;
    private List<Equipo>     equipos;
    private Juego            juego;
    private RangoPermitido   rangoPermitido;
    private List<Postulacion>  postulaciones;
    private List<Confirmacion> confirmaciones;
    private Usuario          creador;
    private IEventPublisher  eventPublisher;

    public Scrimmage(Long id, int cupos, FormatoJuego formato, Region region,
                     int latenciaMax, LocalDateTime fechaHora, int duracionMinutos,
                     Juego juego, RangoPermitido rangoPermitido, Usuario creador) {
        this.id              = id;
        this.cupos           = cupos;
        this.formato         = formato;
        this.region          = region;
        this.latenciaMax     = latenciaMax;
        this.fechaHora       = fechaHora;
        this.duracionMinutos = duracionMinutos;
        this.juego           = juego;
        this.rangoPermitido  = rangoPermitido;
        this.creador         = creador;
        this.estado          = new BuscandoJugadoresState();
        this.equipos         = new ArrayList<Equipo>();
        this.postulaciones   = new ArrayList<Postulacion>();
        this.confirmaciones  = new ArrayList<Confirmacion>();

        inicializarEquipos();
    }

    // Crea los equipos según el formato (AZUL y ROJO)
    private void inicializarEquipos() {
        int numEquipos          = formato.getCantidadEquipos();
        int jugadoresPorEquipo  = formato.getCantidadJugadoresPorEquipo();
        LadoEquipo[] lados      = { LadoEquipo.AZUL, LadoEquipo.ROJO };
        for (int i = 0; i < numEquipos; i++) {
            LadoEquipo lado = (i < lados.length) ? lados[i] : LadoEquipo.AZUL;
            equipos.add(new Equipo(Long.valueOf(i + 1),
                                   "Equipo " + lado.obtenerNombre(),
                                   lado,
                                   jugadoresPorEquipo));
        }
    }

    // ── State machine ──────────────────────────────────────────────────────────

    public void cambiarEstado(ScrimmageState nuevoEstado) {
        String anterior = this.estado.obtenerNombre();
        String nuevo    = nuevoEstado.obtenerNombre();
        System.out.println("[STATE] Scrimmage #" + id
                           + " cambió de '" + anterior + "' a '" + nuevo + "'");
        this.estado = nuevoEstado;
        publicarEvento(new CambioEstadoEvent(this, LocalDateTime.now(), anterior, nuevo));
    }

    public void postular(Usuario usuario, Rol rol) {
        estado.postular(this, usuario, rol);
    }

    public void confirmar(Usuario usuario) {
        estado.confirmar(this, usuario);
    }

    public void iniciar() {
        estado.iniciar(this);
    }

    public void finalizar() {
        estado.finalizar(this);
    }

    public void cancelar() {
        estado.cancelar(this);
    }

    // ── Consultas ──────────────────────────────────────────────────────────────

    public boolean estaCompleto() {
        return obtenerCantidadJugadores() >= cupos;
    }

    public int obtenerCantidadJugadores() {
        int total = 0;
        for (Equipo e : equipos) {
            total += e.getParticipaciones().size();
        }
        return total;
    }

    public boolean hayCupoDisponible() {
        return obtenerCantidadJugadores() < cupos;
    }

    public boolean esCreador(Usuario usuario) {
        return this.creador.getId().equals(usuario.getId());
    }

    public boolean todosConfirmaron() {
        List<Usuario> jugadores = obtenerTodosLosJugadores();
        if (jugadores.isEmpty()) return false;
        for (Usuario jugador : jugadores) {
            boolean confirmado = false;
            for (Confirmacion conf : confirmaciones) {
                if (conf.getUsuario().getId().equals(jugador.getId())
                        && conf.estaConfirmado()) {
                    confirmado = true;
                    break;
                }
            }
            if (!confirmado) return false;
        }
        return true;
    }

    public List<Usuario> obtenerTodosLosJugadores() {
        List<Usuario> todos = new ArrayList<Usuario>();
        for (Equipo e : equipos) {
            for (ParticipacionEquipo p : e.getParticipaciones()) {
                todos.add(p.getUsuario());
            }
        }
        return todos;
    }

    public boolean estaInscrito(Usuario usuario) {
        for (Usuario j : obtenerTodosLosJugadores()) {
            if (j.getId().equals(usuario.getId())) return true;
        }
        return false;
    }

    // ── Mutaciones de listas ───────────────────────────────────────────────────

    public void agregarPostulacion(Postulacion postulacion) {
        postulaciones.add(postulacion);
    }

    public void agregarConfirmacion(Confirmacion confirmacion) {
        confirmaciones.add(confirmacion);
    }

    // ── Event publishing ───────────────────────────────────────────────────────

    public void setEventPublisher(IEventPublisher publisher) {
        this.eventPublisher = publisher;
    }

    public void publicarEvento(DomainEvent event) {
        if (eventPublisher != null) {
            eventPublisher.publicar(event);
        }
    }

    // ── Getters ────────────────────────────────────────────────────────────────

    public Long              getId()             { return id;             }
    public ScrimmageState    obtenerEstado()     { return estado;         }
    public int               getCupos()          { return cupos;          }
    public FormatoJuego      getFormato()        { return formato;        }
    public Region            getRegion()         { return region;         }
    public int               getLatenciaMax()    { return latenciaMax;    }
    public LocalDateTime     getFechaHora()      { return fechaHora;      }
    public int               getDuracionMinutos(){ return duracionMinutos;}
    public Juego             getJuego()          { return juego;          }
    public RangoPermitido    getRangoPermitido() { return rangoPermitido; }
    public Usuario           getCreador()        { return creador;        }
    public List<Equipo>      getEquipos()        { return equipos;        }
    public List<Postulacion> getPostulaciones()  { return postulaciones;  }
    public List<Confirmacion>getConfirmaciones() { return confirmaciones; }
}
