package escrims.domain.strategy;

import escrims.domain.FormatoJuego;
import escrims.domain.Juego;
import escrims.domain.Rango;
import escrims.domain.RangoPermitido;
import escrims.domain.Region;
import escrims.domain.Rol;
import escrims.domain.Scrimmage;
import escrims.domain.Usuario;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MatchmakingStrategyTest {

    private Juego          juego;
    private Scrimmage      scrimmage;

    @BeforeEach
    void setUp() {
        juego = new Juego(1L, "Valorant");

        Region        region  = new Region(1L, "LAS", "SA", "sa.val.com");
        FormatoJuego  formato = new FormatoJuego(1L, "1v1", 1, 2);

        // Rango permitido: Plata (500-999) hasta Platino (1500-2999)
        Rango         min     = new Rango(2L, "Plata",   500,  999);
        Rango         max     = new Rango(4L, "Platino", 1500, 2999);
        RangoPermitido rp     = new RangoPermitido(min, max);

        Usuario creador = new Usuario(99L, "host", "host@test.com");
        scrimmage = new Scrimmage(1L, 2, formato, region,
                                  100, LocalDateTime.now().plusHours(1), 30,
                                  juego, rp, creador);
    }

    // ── MatchmakingRangoStrategy ───────────────────────────────────────────────

    @Test
    @DisplayName("RangoStrategy incluye usuario con rango dentro del permitido")
    void rangoStrategy_incluyeRangoDentroDelPermitido() {
        Usuario u = new Usuario(1L, "jugador_oro", "oro@test.com");
        u.getPerfil().actualizarRango(juego, new Rango(3L, "Oro", 1000, 1499));

        List<Usuario> resultado = new MatchmakingRangoStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("RangoStrategy excluye usuario con rango superior al maximo permitido")
    void rangoStrategy_excluyeRangoSuperiorAlPermitido() {
        Usuario u = new Usuario(2L, "jugador_diamante", "dia@test.com");
        u.getPerfil().actualizarRango(juego, new Rango(5L, "Diamante", 3000, 3999));

        List<Usuario> resultado = new MatchmakingRangoStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("RangoStrategy excluye usuario sin rango registrado para el juego")
    void rangoStrategy_excluyeUsuarioSinRango() {
        Usuario u = new Usuario(3L, "sin_rango", "nr@test.com");

        List<Usuario> resultado = new MatchmakingRangoStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertTrue(resultado.isEmpty());
    }

    @Test
    @DisplayName("RangoStrategy con lista mixta filtra correctamente")
    void rangoStrategy_listaMixta() {
        Usuario apto = new Usuario(4L, "apto",   "a@test.com");
        apto.getPerfil().actualizarRango(juego, new Rango(3L, "Oro", 1000, 1499));

        Usuario noApto = new Usuario(5L, "no_apto", "b@test.com");
        noApto.getPerfil().actualizarRango(juego, new Rango(6L, "Hierro", 0, 499));

        List<Usuario> resultado = new MatchmakingRangoStrategy()
                .seleccionar(Arrays.asList(apto, noApto), scrimmage);

        assertEquals(1, resultado.size());
        assertEquals("apto", resultado.get(0).getUsername());
    }

    // ── MatchmakingLatenciaStrategy ────────────────────────────────────────────

    @Test
    @DisplayName("LatenciaStrategy incluye usuario con latencia dentro del limite")
    void latenciaStrategy_incluyeBajaLatencia() {
        Usuario u = new Usuario(6L, "baja_lat", "bl@test.com");
        u.getPerfil().actualizarLatenciaPromedio(60); // 60 <= 100

        List<Usuario> resultado = new MatchmakingLatenciaStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("LatenciaStrategy incluye usuario exactamente en el limite")
    void latenciaStrategy_incluyeLatenciaExacta() {
        Usuario u = new Usuario(7L, "limite", "lim@test.com");
        u.getPerfil().actualizarLatenciaPromedio(100); // 100 <= 100

        List<Usuario> resultado = new MatchmakingLatenciaStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("LatenciaStrategy excluye usuario con latencia superior al limite")
    void latenciaStrategy_excluyeAltaLatencia() {
        Usuario u = new Usuario(8L, "alta_lat", "al@test.com");
        u.getPerfil().actualizarLatenciaPromedio(200); // 200 > 100

        List<Usuario> resultado = new MatchmakingLatenciaStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertTrue(resultado.isEmpty());
    }

    // ── MatchmakingHistorialStrategy ───────────────────────────────────────────

    @Test
    @DisplayName("HistorialStrategy incluye usuario con TrustFactor ALTO (nuevo)")
    void historialStrategy_incluyeTrustFactorAlto() {
        Usuario u = new Usuario(9L, "bueno", "bueno@test.com");
        // TrustFactor inicial es ALTO → permitePostular() = true

        List<Usuario> resultado = new MatchmakingHistorialStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertEquals(1, resultado.size());
    }

    @Test
    @DisplayName("HistorialStrategy excluye usuario con TrustFactor BAJO (4 strikes)")
    void historialStrategy_excluyeTrustFactorBajo() {
        Usuario u = new Usuario(10L, "malo", "malo@test.com");
        // 3 strikes: ALTO → MEDIO; 4to strike: MEDIO → BAJO (permitePostular = false)
        u.getReputacion().registrarStrike();
        u.getReputacion().registrarStrike();
        u.getReputacion().registrarStrike();
        u.getReputacion().registrarStrike();

        List<Usuario> resultado = new MatchmakingHistorialStrategy()
                .seleccionar(Arrays.asList(u), scrimmage);

        assertTrue(resultado.isEmpty());
    }
}
