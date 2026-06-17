package escrims.domain.state;

import escrims.domain.Confirmacion;
import escrims.domain.Equipo;
import escrims.domain.Postulacion;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.event.LobbyCompletoEvent;
import java.time.LocalDateTime;

// Estado concreto del patrón State: acepta postulaciones y arma el lobby
public class BuscandoJugadoresState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Buscando jugadores"; }

    @Override
    public void postular(Scrimmage scrimmage, Usuario usuario, Rol rol) {
        if (scrimmage.estaInscrito(usuario)) {
            throw new RuntimeException("El usuario " + usuario.getUsername()
                + " ya está inscrito en el scrimmage #" + scrimmage.getId());
        }

        // Crear postulacion (Pendiente) y aceptarla — loguea la transición de Estado
        long idPost = scrimmage.getPostulaciones().size() + 1;
        Postulacion postulacion = new Postulacion(Long.valueOf(idPost), usuario, scrimmage, rol);
        postulacion.aceptar();
        System.out.println("[POSTULACION] " + usuario.getUsername()
            + ": Pendiente → Aceptada");
        scrimmage.agregarPostulacion(postulacion);

        // Distribuir al primer equipo con cupo
        for (Equipo equipo : scrimmage.getEquipos()) {
            if (!equipo.estaLleno()) {
                equipo.agregarJugador(usuario, rol);
                break;
            }
        }

        System.out.println("[STATE] Usuario " + usuario.getUsername()
                           + " se postuló al scrimmage #" + scrimmage.getId());

        if (scrimmage.estaCompleto()) {
            scrimmage.cambiarEstado(new LobbyArmadoState());
            scrimmage.publicarEvento(new LobbyCompletoEvent(scrimmage, LocalDateTime.now()));
        }
    }

    @Override
    public void cancelar(Scrimmage scrimmage) {
        scrimmage.cambiarEstado(new CanceladoState());
    }
}
