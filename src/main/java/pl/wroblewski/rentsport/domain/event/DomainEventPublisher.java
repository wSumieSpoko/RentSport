package pl.wroblewski.rentsport.domain.event;

import java.util.List;
import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Podmiot we wzorcu Obserwator - rozsyła zdarzenia do zarejestrowanych słuchaczy,
 * dzięki czemu serwisy nie znają odbiorców (dziennik, powiadomienia).
 */
public class DomainEventPublisher {

    private final List<DomainEventListener> listeners = new CopyOnWriteArrayList<>();

    public void subscribe(DomainEventListener listener) {
        listeners.add(Objects.requireNonNull(listener, "listener"));
    }

    public void unsubscribe(DomainEventListener listener) {
        listeners.remove(listener);
    }

    public void publish(DomainEvent event) {
        Objects.requireNonNull(event, "event");
        listeners.forEach(listener -> listener.on(event));
    }
}
