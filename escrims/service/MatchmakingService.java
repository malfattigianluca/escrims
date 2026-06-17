package escrims.service;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.strategy.MatchmakingStrategy;
import java.util.List;

// Contexto del patrón Strategy: delega en la estrategia activa de matchmaking
public class MatchmakingService implements IMatchmakingService {

    private MatchmakingStrategy strategy;

    public MatchmakingService(MatchmakingStrategy estrategiaInicial) {
        this.strategy = estrategiaInicial;
    }

    @Override
    public List<Usuario> emparejar(List<Usuario> candidatos, Scrimmage scrimmage) {
        System.out.println("[STRATEGY] Aplicando estrategia: "
                           + strategy.getClass().getSimpleName());
        return strategy.seleccionar(candidatos, scrimmage);
    }

    @Override
    public void cambiarEstrategia(MatchmakingStrategy strategy) {
        System.out.println("[STRATEGY] Cambiando estrategia a: "
                           + strategy.getClass().getSimpleName());
        this.strategy = strategy;
    }
}
