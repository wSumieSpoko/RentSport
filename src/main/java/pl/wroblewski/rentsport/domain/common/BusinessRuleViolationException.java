package pl.wroblewski.rentsport.domain.common;

/**
 * Operacja zablokowana przez regułę biznesową (np. przekroczony limit).
 */
public class BusinessRuleViolationException extends DomainException {

    private static final long serialVersionUID = 1L;

    public BusinessRuleViolationException(String message) {
        super(message);
    }
}
