package escrims.domain.event;

// Interfaz del patrón Observer: los listeners implementan esta interfaz
public interface ScrimmageObserver {

    void actualizar(DomainEvent event);
}
