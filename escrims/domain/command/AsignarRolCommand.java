package escrims.domain.command;

import escrims.domain.Equipo;
import escrims.domain.ParticipacionEquipo;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Comando concreto del patrón Command: asigna un rol a un jugador dentro de un equipo
public class AsignarRolCommand implements ScrimCommand {

    private Usuario usuario;
    private Equipo  equipo;
    private Rol     rolNuevo;
    private Rol     rolAnterior;

    public AsignarRolCommand(Usuario usuario, Equipo equipo, Rol rolNuevo) {
        this.usuario   = usuario;
        this.equipo    = equipo;
        this.rolNuevo  = rolNuevo;
        this.rolAnterior = null;
    }

    @Override
    public void execute(Scrimmage scrimmage) {
        // Guardar rol anterior para poder deshacer
        for (ParticipacionEquipo p : equipo.getParticipaciones()) {
            if (p.getUsuario().getId().equals(usuario.getId())) {
                this.rolAnterior = p.getRolAsignado();
                break;
            }
        }
        equipo.asignarRol(usuario, rolNuevo);
        System.out.println("[COMMAND] AsignarRolCommand ejecutado: "
                           + usuario.getUsername() + " -> " + rolNuevo.getNombre());
    }

    @Override
    public void undo(Scrimmage scrimmage) {
        if (rolAnterior != null) {
            equipo.asignarRol(usuario, rolAnterior);
        }
        System.out.println("[COMMAND] AsignarRolCommand deshecho: "
                           + usuario.getUsername() + " -> "
                           + (rolAnterior != null ? rolAnterior.getNombre() : "sin rol"));
    }
}
