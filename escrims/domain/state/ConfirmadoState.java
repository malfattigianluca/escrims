package escrims.domain.state;

import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;

// Estado concreto del patrón State: todos confirmaron, listo para iniciar
public class ConfirmadoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Confirmado"; }

    @Override
    public void iniciar(Scrimmage scrimmage) {
        scrimmage.cambiarEstado(new EnJuegoState());
    }

    @Override
    public void cancelar(Scrimmage scrimmage) {
        scrimmage.cambiarEstado(new CanceladoState());
    }
}
