package escrims.domain.state;

import escrims.domain.Estadistica;
import escrims.domain.Scrimmage;

// Estado concreto del patrón State: scrimmage terminado, ninguna operación es válida
public class FinalizadoState extends AbstractScrimmageState {

    @Override
    public String obtenerNombre() { return "Finalizado"; }

    public void cargarEstadistica(Scrimmage scrimmage, Estadistica estadistica) {
        System.out.println("[FINALIZADO] Estadística cargada → scrimmage #"
            + scrimmage.getId() + " | jugador: "
            + estadistica.getUsuario().getUsername()
            + " | K/D/A: " + estadistica.getKills()
            + "/" + estadistica.getDeaths()
            + "/" + estadistica.getAssists());
    }
}
