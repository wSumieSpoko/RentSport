package pl.wroblewski.rentsport.domain.common;

/**
 * Próba wykonania operacji niedozwolonej w bieżącym stanie obiektu domeny.
 */
public class InvalidStateTransitionException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidStateTransitionException(String message) {
        super(message);
    }
}
