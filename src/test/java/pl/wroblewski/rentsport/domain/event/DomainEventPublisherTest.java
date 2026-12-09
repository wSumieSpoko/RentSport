package pl.wroblewski.rentsport.domain.event;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import pl.wroblewski.rentsport.domain.rental.RentalId;

class DomainEventPublisherTest {

    private final DomainEventPublisher publisher = new DomainEventPublisher();
    private final DomainEvent event = new RentalExtended(new RentalId("W-1"), LocalDate.of(2026, 11, 9), LocalDate.of(2026, 11, 3));

    @Test
    void publishedEventReachesEverySubscriber() {
        List<DomainEvent> first = new ArrayList<>();
        List<DomainEvent> second = new ArrayList<>();
        publisher.subscribe(first::add);
        publisher.subscribe(second::add);

        publisher.publish(event);

        assertEquals(List.of(event), first);
        assertEquals(List.of(event), second);
    }

    @Test
    void unsubscribedListenerNoLongerReceivesEvents() {
        List<DomainEvent> received = new ArrayList<>();
        DomainEventListener listener = received::add;
        publisher.subscribe(listener);
        publisher.unsubscribe(listener);

        publisher.publish(event);

        assertTrue(received.isEmpty());
    }

    @Test
    void eventDescribesWhatHappened() {
        assertEquals("Przedłużono W-1 do 2026-11-09", event.description());
    }
}
