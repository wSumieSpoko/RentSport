package pl.wroblewski.rentsport.domain.rental;

/**
 * Stan wypożyczenia.
 */
public enum RentalStatus {
    ACTIVE("aktywne"),
    RETURNED("zwrócone");

    private final String label;

    RentalStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
