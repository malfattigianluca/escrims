package escrims.domain.command;

import escrims.domain.Scrimmage;
import java.util.ArrayDeque;
import java.util.Deque;

// Invoker del patrón Command: ejecuta comandos y mantiene el historial para deshacer
public class GestorDeAcciones {

    private Deque<ScrimCommand> historial;

    public GestorDeAcciones() {
        this.historial = new ArrayDeque<ScrimCommand>();
    }

    public void ejecutar(ScrimCommand command, Scrimmage scrimmage) {
        command.execute(scrimmage);
        historial.push(command);
    }

    public void deshacer(Scrimmage scrimmage) {
        if (puedeDeshacer()) {
            ScrimCommand command = historial.pop();
            command.undo(scrimmage);
        } else {
            System.out.println("[COMMAND] No hay acciones para deshacer.");
        }
    }

    public boolean puedeDeshacer() {
        return !historial.isEmpty();
    }
}
