package escrims.domain.event;

// Interfaz del patrón Observer: permite publicar eventos sin acoplarse al bus concreto
public interface IEventPublisher {

    void publicar(DomainEvent event);
}
