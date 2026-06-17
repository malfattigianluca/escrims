package escrims.domain.command;

import escrims.domain.Equipo;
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

import static org.junit.jupiter.api.Assertions.*;

class CommandTest {

    private Scrimmage scrimmage;
    private Equipo    eAzul;
    private Equipo    eRojo;
    private Usuario   jugadorA;
    private Usuario   jugadorB;
    private Rol       rol;

    @BeforeEach
    void setUp() {
        Juego        juego   = new Juego(1L, "CS2");
        rol                  = new Rol(1L, "Rifle", juego);
        Region       region  = new Region(1L, "SA", "SA", "sa.test.com");
        FormatoJuego formato = new FormatoJuego(1L, "2v2", 2, 2);
        Rango        min     = new Rango(1L, "Hierro",  0,    999);
        Rango        max     = new Rango(6L, "Radiant", 4000, 9999);
        Usuario      creador = new Usuario(99L, "host", "host@test.com");

        scrimmage = new Scrimmage(1L, 4, formato, region,
                                  200, LocalDateTime.now().plusHours(1), 30,
                                  juego, new RangoPermitido(min, max), creador);

        eAzul    = scrimmage.getEquipos().get(0);
        eRojo    = scrimmage.getEquipos().get(1);
        jugadorA = new Usuario(1L, "JugadorA", "a@test.com");
        jugadorB = new Usuario(2L, "JugadorB", "b@test.com");

        eAzul.agregarJugador(jugadorA, rol);
        eRojo.agregarJugador(jugadorB, rol);
    }

    // ── SwapJugadoresCommand ───────────────────────────────────────────────────

    @Test
    @DisplayName("execute(): jugadorA pasa a ROJO y jugadorB a AZUL")
    void swap_execute_intercambiaJugadores() {
        new SwapJugadoresCommand(jugadorA, jugadorB, eAzul, eRojo).execute(scrimmage);

        assertTrue(eRojo.obtenerJugadores().contains(jugadorA));
        assertTrue(eAzul.obtenerJugadores().contains(jugadorB));
        assertFalse(eAzul.obtenerJugadores().contains(jugadorA));
        assertFalse(eRojo.obtenerJugadores().contains(jugadorB));
    }

    @Test
    @DisplayName("undo(): los jugadores vuelven a sus equipos originales")
    void swap_undo_restauraEquiposOriginales() {
        SwapJugadoresCommand swap = new SwapJugadoresCommand(jugadorA, jugadorB, eAzul, eRojo);
        swap.execute(scrimmage);
        swap.undo(scrimmage);

        assertTrue(eAzul.obtenerJugadores().contains(jugadorA));
        assertTrue(eRojo.obtenerJugadores().contains(jugadorB));
        assertFalse(eRojo.obtenerJugadores().contains(jugadorA));
        assertFalse(eAzul.obtenerJugadores().contains(jugadorB));
    }

    // ── GestorDeAcciones ──────────────────────────────────────────────────────

    @Test
    @DisplayName("puedeDeshacer() es false cuando no hay acciones en el historial")
    void gestor_sinAcciones_noPuedeDeshacer() {
        assertFalse(new GestorDeAcciones().puedeDeshacer());
    }

    @Test
    @DisplayName("puedeDeshacer() es true después de ejecutar un comando")
    void gestor_trasDejecutar_puedeDeshacer() {
        GestorDeAcciones gestor = new GestorDeAcciones();
        gestor.ejecutar(new SwapJugadoresCommand(jugadorA, jugadorB, eAzul, eRojo), scrimmage);
        assertTrue(gestor.puedeDeshacer());
    }

    @Test
    @DisplayName("ejecutar() + deshacer() vacía el historial")
    void gestor_ejecutarYDeshacer_historialQuedaVacio() {
        GestorDeAcciones gestor = new GestorDeAcciones();
        SwapJugadoresCommand swap = new SwapJugadoresCommand(jugadorA, jugadorB, eAzul, eRojo);
        gestor.ejecutar(swap, scrimmage);
        gestor.deshacer(scrimmage);
        assertFalse(gestor.puedeDeshacer());
    }

    @Test
    @DisplayName("ejecutar() aplica swap; deshacer() restaura estado original")
    void gestor_ejecutarDeshacer_estadoFinalEsOriginal() {
        GestorDeAcciones gestor = new GestorDeAcciones();
        gestor.ejecutar(new SwapJugadoresCommand(jugadorA, jugadorB, eAzul, eRojo), scrimmage);
        assertTrue(eRojo.obtenerJugadores().contains(jugadorA));

        gestor.deshacer(scrimmage);
        assertTrue(eAzul.obtenerJugadores().contains(jugadorA));
        assertTrue(eRojo.obtenerJugadores().contains(jugadorB));
    }

    // ── AsignarRolCommand ─────────────────────────────────────────────────────

    @Test
    @DisplayName("execute() cambia el rol; undo() lo restaura al original")
    void asignarRol_executeUndo_rolRestaurado() {
        Rol rolNuevo = new Rol(2L, "Sniper", new Juego(1L, "CS2"));
        AsignarRolCommand cmd = new AsignarRolCommand(jugadorA, eAzul, rolNuevo);

        cmd.execute(scrimmage);
        assertEquals(rolNuevo.getId(),
            eAzul.getParticipaciones().get(0).getRolAsignado().getId());

        cmd.undo(scrimmage);
        assertEquals(rol.getId(),
            eAzul.getParticipaciones().get(0).getRolAsignado().getId());
    }
}
