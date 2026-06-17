package escrims.domain.command;

import escrims.domain.Scrimmage;

// Interfaz del patrón Command: operaciones reversibles sobre un scrimmage
public interface ScrimCommand {

    void execute(Scrimmage scrimmage);
    void undo(Scrimmage scrimmage);
}
