package escrims.service;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import escrims.domain.strategy.MatchmakingStrategy;
import java.util.List;

// Interfaz del servicio de matchmaking: permite cambiar la estrategia en caliente
public interface IMatchmakingService {

    List<Usuario> emparejar(List<Usuario> candidatos, Scrimmage scrimmage);
    void          cambiarEstrategia(MatchmakingStrategy strategy);
}
