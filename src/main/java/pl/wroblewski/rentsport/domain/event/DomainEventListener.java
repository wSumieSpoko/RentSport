package pl.wroblewski.rentsport.domain.event;

/**
 * Obserwator zdarzeń domenowych.
 */
@FunctionalInterface
public interface DomainEventListener {

    void on(DomainEvent event);
}
