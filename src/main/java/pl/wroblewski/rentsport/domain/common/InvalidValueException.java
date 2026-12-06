package pl.wroblewski.rentsport.domain.common;

/**
 * Niepoprawna wartość przekazana do obiektu domeny (np. ujemna kwota, pusta nazwa).
 */
public class InvalidValueException extends DomainException {

    private static final long serialVersionUID = 1L;

    public InvalidValueException(String message) {
        super(message);
    }
}
