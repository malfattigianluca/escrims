package escrims.domain.strategy;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.util.ArrayList;
import java.util.List;

// Estrategia concreta del patrón Strategy: filtra por historial/reputación del jugador
public class MatchmakingHistorialStrategy implements MatchmakingStrategy {

    @Override
    public List<Usuario> seleccionar(List<Usuario> candidatos, Scrimmage scrimmage) {
        System.out.println("[STRATEGY] MatchmakingHistorialStrategy: evaluando "
                           + candidatos.size() + " candidatos");

        List<Usuario> seleccionados = new ArrayList<Usuario>();
        for (Usuario candidato : candidatos) {
            if (candidato.getReputacion().getTrustFactor().permitePostular()) {
                seleccionados.add(candidato);
            }
        }
        System.out.println("[STRATEGY] MatchmakingHistorialStrategy: "
                           + seleccionados.size() + " candidatos aptos por historial");
        return seleccionados;
    }
}
