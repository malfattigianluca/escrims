package escrims.domain.state;

import escrims.domain.Scrimmage;

// Estado concreto del patrón State: scrimmage en curso
public class EnJuegoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "En juego"; }

    @Override
    public void finalizar(Scrimmage scrimmage) {
        scrimmage.cambiarEstado(new FinalizadoState());
    }
}
