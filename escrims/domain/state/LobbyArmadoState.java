package escrims.domain.state;

import escrims.domain.Confirmacion;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Estado concreto del patrón State: espera confirmaciones de todos los jugadores
public class LobbyArmadoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Lobby armado"; }

    @Override
    public void confirmar(Scrimmage scrimmage, Usuario usuario) {
        // Buscar confirmacion existente o crear una nueva
        boolean yaExiste = false;
        for (Confirmacion conf : scrimmage.getConfirmaciones()) {
            if (conf.getUsuario().getId().equals(usuario.getId())) {
                conf.confirmar();
                yaExiste = true;
                break;
            }
        }
        if (!yaExiste) {
            long idConf = scrimmage.getConfirmaciones().size() + 1;
            Confirmacion conf = new Confirmacion(Long.valueOf(idConf), usuario, scrimmage);
            conf.confirmar();
            scrimmage.agregarConfirmacion(conf);
        }

        System.out.println("[STATE] Usuario " + usuario.getUsername()
                           + " confirmó su participación en el scrimmage #" + scrimmage.getId());

        if (scrimmage.todosConfirmaron()) {
            scrimmage.cambiarEstado(new ConfirmadoState());
        }
    }

    @Override
    public void cancelar(Scrimmage scrimmage) {
        scrimmage.cambiarEstado(new CanceladoState());
    }
}
