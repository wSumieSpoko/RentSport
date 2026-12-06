package pl.wroblewski.rentsport.domain.common;

/**
 * Bazowy wyjątek domenowy - sygnalizuje naruszenie reguł modelu.
 */
public abstract class DomainException extends RuntimeException {

    private static final long serialVersionUID = 1L;

    protected DomainException(String message) {
        super(message);
    }
}
