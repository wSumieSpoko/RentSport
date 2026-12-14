package pl.wroblewski.rentsport.infrastructure.event;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import pl.wroblewski.rentsport.domain.event.DomainEvent;
import pl.wroblewski.rentsport.domain.event.DomainEventListener;

/**
 * Dziennik operacji wypożyczalni - obserwator zapisujący ostatnie zdarzenia domenowe.
 * Kolejka dwukierunkowa ogranicza pamięć do {@code capacity} najnowszych wpisów.
 */
public class ActivityLog implements DomainEventListener {

    private final Deque<String> entries = new ArrayDeque<>();
    private final int capacity;

    public ActivityLog(int capacity) {
        if (capacity < 1) {
            throw new IllegalArgumentException("Pojemność dziennika musi być dodatnia");
        }
        this.capacity = capacity;
    }

    @Override
    public void on(DomainEvent event) {
        if (entries.size() == capacity) {
            entries.removeFirst();
        }
        entries.addLast("[" + event.occurredOn() + "] " + event.description());
    }

    public List<String> entries() {
        return List.copyOf(entries);
    }
}
