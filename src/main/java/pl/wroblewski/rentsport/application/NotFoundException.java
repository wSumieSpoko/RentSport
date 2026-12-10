package pl.wroblewski.rentsport.application;

import pl.wroblewski.rentsport.domain.common.DomainException;

/**
 * Nie znaleziono obiektu o podanym identyfikatorze.
 */
public class NotFoundException extends DomainException {

    private static final long serialVersionUID = 1L;

    public NotFoundException(String what, Object id) {
        super("Nie znaleziono: " + what + " " + id);
    }
}
