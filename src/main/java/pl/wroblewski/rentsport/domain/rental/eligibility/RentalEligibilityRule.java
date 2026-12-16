package pl.wroblewski.rentsport.domain.rental.eligibility;

/**
 * Ogniwo łańcucha zobowiązań. Każda reguła sprawdza jeden warunek i - jeśli jest spełniony -
 * przekazuje wniosek następnej. Naruszenie reguły przerywa łańcuch wyjątkiem domenowym.
 */
public abstract class RentalEligibilityRule {

    private RentalEligibilityRule next;

    public static RentalEligibilityRule chain(RentalEligibilityRule first, RentalEligibilityRule... rest) {
        RentalEligibilityRule current = first;
        for (RentalEligibilityRule rule : rest) {
            current.next = rule;
            current = rule;
        }
        return first;
    }

    public final void check(RentalRequest request) {
        verify(request);
        if (next != null) {
            next.check(request);
        }
    }

    protected abstract void verify(RentalRequest request);
}
