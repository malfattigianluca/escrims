package escrims.domain.state;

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

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ScrimmageStateTest {

    private Scrimmage scrimmage;
    private Juego     juego;
    private Rol       rol;

    @BeforeEach
    void setUp() {
        juego = new Juego(1L, "Valorant");
        rol   = new Rol(1L, "Duelist", juego);

        Region       region  = new Region(1L, "LAS", "SA", "sa.val.com");
        FormatoJuego formato = new FormatoJuego(1L, "1v1", 1, 2); // 2 cupos

        Rango min = new Rango(1L, "Hierro",  0,    999);
        Rango max = new Rango(5L, "Radiant", 5000, 9999);

        Usuario creador = new Usuario(99L, "host", "host@test.com");
        scrimmage = new Scrimmage(1L, 2, formato, region,
                                  200, LocalDateTime.now().plusHours(1), 30,
                                  juego, new RangoPermitido(min, max), creador);
    }

    // ── Estado inicial ─────────────────────────────────────────────────────────

    @Test
    @DisplayName("Estado inicial es Buscando jugadores")
    void estadoInicial_esBuscandoJugadores() {
        assertEquals("Buscando jugadores", scrimmage.obtenerEstado().obtenerNombre());
    }

    // ── Transiciones invalidas en BuscandoJugadores ───────────────────────────

    @Test
    @DisplayName("iniciar() lanza excepcion en estado Buscando jugadores")
    void buscando_iniciarLanzaExcepcion() {
        assertThrows(UnsupportedOperationException.class, () -> scrimmage.iniciar());
    }

    @Test
    @DisplayName("finalizar() lanza excepcion en estado Buscando jugadores")
    void buscando_finalizarLanzaExcepcion() {
        assertThrows(UnsupportedOperationException.class, () -> scrimmage.finalizar());
    }

    @Test
    @DisplayName("confirmar() lanza excepcion en estado Buscando jugadores")
    void buscando_confirmarLanzaExcepcion() {
        Usuario u = new Usuario(1L, "jugador1", "j1@test.com");
        assertThrows(UnsupportedOperationException.class, () -> scrimmage.confirmar(u));
    }

    // ── Transicion Buscando → LobbyArmado ────────────────────────────────────

    @Test
    @DisplayName("Al completar cupos el estado pasa a Lobby armado")
    void buscando_alLlenarCupos_transicionaALobbyArmado() {
        Usuario u1 = new Usuario(1L, "j1", "j1@test.com");
        Usuario u2 = new Usuario(2L, "j2", "j2@test.com");

        scrimmage.postular(u1, rol);
        assertEquals("Buscando jugadores", scrimmage.obtenerEstado().obtenerNombre());

        scrimmage.postular(u2, rol);
        assertEquals("Lobby armado", scrimmage.obtenerEstado().obtenerNombre());
    }

    // ── Transicion LobbyArmado → Confirmado ──────────────────────────────────

    @Test
    @DisplayName("Al confirmar todos los jugadores el estado pasa a Confirmado")
    void lobbyArmado_alConfirmarTodos_transicionaAConfirmado() {
        Usuario u1 = new Usuario(1L, "j1", "j1@test.com");
        Usuario u2 = new Usuario(2L, "j2", "j2@test.com");
        scrimmage.postular(u1, rol);
        scrimmage.postular(u2, rol);

        scrimmage.confirmar(u1);
        assertEquals("Lobby armado", scrimmage.obtenerEstado().obtenerNombre());

        scrimmage.confirmar(u2);
        assertEquals("Confirmado", scrimmage.obtenerEstado().obtenerNombre());
    }

    // ── Transicion Confirmado → En juego → Finalizado ────────────────────────

    @Test
    @DisplayName("Flujo completo Buscando → Lobby → Confirmado → En juego → Finalizado")
    void flujoCompleto_transitaHastaFinalizado() {
        Usuario u1 = new Usuario(1L, "j1", "j1@test.com");
        Usuario u2 = new Usuario(2L, "j2", "j2@test.com");

        scrimmage.postular(u1, rol);
        scrimmage.postular(u2, rol);
        scrimmage.confirmar(u1);
        scrimmage.confirmar(u2);

        assertEquals("Confirmado", scrimmage.obtenerEstado().obtenerNombre());

        scrimmage.iniciar();
        assertEquals("En juego", scrimmage.obtenerEstado().obtenerNombre());

        scrimmage.finalizar();
        assertEquals("Finalizado", scrimmage.obtenerEstado().obtenerNombre());
    }

    // ── Estado Finalizado no permite operaciones ──────────────────────────────

    @Test
    @DisplayName("postular() lanza excepcion en estado Finalizado")
    void finalizado_postularLanzaExcepcion() {
        Usuario u1 = new Usuario(1L, "j1", "j1@test.com");
        Usuario u2 = new Usuario(2L, "j2", "j2@test.com");
        scrimmage.postular(u1, rol);
        scrimmage.postular(u2, rol);
        scrimmage.confirmar(u1);
        scrimmage.confirmar(u2);
        scrimmage.iniciar();
        scrimmage.finalizar();

        Usuario u3 = new Usuario(3L, "j3", "j3@test.com");
        assertThrows(UnsupportedOperationException.class, () -> scrimmage.postular(u3, rol));
    }

    // ── Cancelacion ───────────────────────────────────────────────────────────

    @Test
    @DisplayName("cancelar() desde Buscando transiciona a Cancelado")
    void buscando_cancelar_transicionaACancelado() {
        scrimmage.cancelar();
        assertEquals("Cancelado", scrimmage.obtenerEstado().obtenerNombre());
    }

    @Test
    @DisplayName("postular() lanza excepcion en estado Cancelado")
    void cancelado_postularLanzaExcepcion() {
        scrimmage.cancelar();

        Usuario u = new Usuario(1L, "j1", "j1@test.com");
        assertThrows(UnsupportedOperationException.class, () -> scrimmage.postular(u, rol));
    }
}
