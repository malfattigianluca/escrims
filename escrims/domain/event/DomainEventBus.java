package escrims.domain.event;

import java.util.ArrayList;
import java.util.List;

// Implementación del patrón Observer: notifica a todos los suscriptores registrados
public class DomainEventBus implements IEventPublisher {

    private List<ScrimmageObserver> observers;

    public DomainEventBus() {
        this.observers = new ArrayList<ScrimmageObserver>();
    }

    public void agregarObserver(ScrimmageObserver observer) {
        observers.add(observer);
    }

    public void removerObserver(ScrimmageObserver observer) {
        observers.remove(observer);
    }

    public void notificar(DomainEvent event) {
        System.out.println("[OBSERVER] Publicando evento: " + event.construirMensaje());
        for (ScrimmageObserver observer : observers) {
            observer.actualizar(event);
        }
    }

    @Override
    public void publicar(DomainEvent event) {
        notificar(event);
    }
}
