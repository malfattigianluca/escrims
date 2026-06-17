package escrims.domain.strategy;

import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import java.util.List;

// Interfaz del patrón Strategy: algoritmo intercambiable de selección de jugadores
public interface MatchmakingStrategy {

    List<Usuario> seleccionar(List<Usuario> candidatos, Scrimmage scrimmage);
}
