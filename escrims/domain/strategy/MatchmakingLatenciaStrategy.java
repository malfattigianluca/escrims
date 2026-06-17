package escrims.domain.strategy;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.util.ArrayList;
import java.util.List;

// Estrategia concreta del patrón Strategy: filtra por latencia de red del jugador
public class MatchmakingLatenciaStrategy implements MatchmakingStrategy {

    @Override
    public List<Usuario> seleccionar(List<Usuario> candidatos, Scrimmage scrimmage) {
        System.out.println("[STRATEGY] MatchmakingLatenciaStrategy: evaluando "
                           + candidatos.size() + " candidatos");

        List<Usuario> seleccionados = new ArrayList<Usuario>();
        for (Usuario candidato : candidatos) {
            if (candidato.getPerfil().getLatenciaPromedio() <= scrimmage.getLatenciaMax()) {
                seleccionados.add(candidato);
            }
        }
        System.out.println("[STRATEGY] MatchmakingLatenciaStrategy: "
                           + seleccionados.size() + " candidatos aptos por latencia");
        return seleccionados;
    }
}
