package escrims.domain.command;

import escrims.domain.Equipo;
import escrims.domain.ParticipacionEquipo;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Comando concreto del patrón Command: intercambia dos jugadores entre equipos
public class SwapJugadoresCommand implements ScrimCommand {

    private Usuario jugadorA;
    private Usuario jugadorB;
    private Equipo  equipoA;
    private Equipo  equipoB;
    // Roles guardados en execute() para restaurar en undo()
    private Rol     rolA;
    private Rol     rolB;

    public SwapJugadoresCommand(Usuario jugadorA, Usuario jugadorB,
                                 Equipo equipoA, Equipo equipoB) {
        this.jugadorA = jugadorA;
        this.jugadorB = jugadorB;
        this.equipoA  = equipoA;
        this.equipoB  = equipoB;
    }

    @Override
    public void execute(Scrimmage scrimmage) {
        rolA = obtenerRol(equipoA, jugadorA);
        rolB = obtenerRol(equipoB, jugadorB);

        equipoA.removerJugador(jugadorA);
        equipoB.removerJugador(jugadorB);
        equipoB.agregarJugador(jugadorA, rolA);
        equipoA.agregarJugador(jugadorB, rolB);

        System.out.println("[COMMAND] SwapJugadoresCommand: "
                           + jugadorA.getUsername() + " (" + equipoA.getNombre() + ")"
                           + " <-> "
                           + jugadorB.getUsername() + " (" + equipoB.getNombre() + ")");
    }

    @Override
    public void undo(Scrimmage scrimmage) {
        // Tras execute: jugadorA está en equipoB, jugadorB está en equipoA
        equipoB.removerJugador(jugadorA);
        equipoA.removerJugador(jugadorB);
        equipoA.agregarJugador(jugadorA, rolA);
        equipoB.agregarJugador(jugadorB, rolB);

        System.out.println("[COMMAND] SwapJugadoresCommand deshecho: "
                           + jugadorA.getUsername() + " vuelve a " + equipoA.getNombre()
                           + ", " + jugadorB.getUsername() + " vuelve a " + equipoB.getNombre());
    }

    private Rol obtenerRol(Equipo equipo, Usuario usuario) {
        for (ParticipacionEquipo p : equipo.getParticipaciones()) {
            if (p.getUsuario().getId().equals(usuario.getId())) {
                return p.getRolAsignado();
            }
        }
        return null;
    }
}
