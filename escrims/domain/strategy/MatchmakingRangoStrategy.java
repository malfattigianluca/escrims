package escrims.domain.strategy;

import escrims.domain.Rango;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.util.ArrayList;
import java.util.List;

// Estrategia concreta del patrón Strategy: filtra por rango MMR del jugador
public class MatchmakingRangoStrategy implements MatchmakingStrategy {

    @Override
    public List<Usuario> seleccionar(List<Usuario> candidatos, Scrimmage scrimmage) {
        System.out.println("[STRATEGY] MatchmakingRangoStrategy: evaluando "
                           + candidatos.size() + " candidatos");

        List<Usuario> seleccionados = new ArrayList<Usuario>();
        for (Usuario candidato : candidatos) {
            Rango rango = candidato.getPerfil().obtenerRango(scrimmage.getJuego());
            if (rango == null) {
                continue; // sin rango registrado para el juego → se excluye
            }
            if (scrimmage.getRangoPermitido().contiene(rango)) {
                seleccionados.add(candidato);
            }
        }
        System.out.println("[STRATEGY] MatchmakingRangoStrategy: "
                           + seleccionados.size() + " candidatos aptos por rango");
        return seleccionados;
    }
}
