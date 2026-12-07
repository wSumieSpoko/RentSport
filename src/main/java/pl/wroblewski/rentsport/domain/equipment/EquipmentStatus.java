package pl.wroblewski.rentsport.domain.equipment;

/**
 * Stan egzemplarza sprzętu.
 */
public enum EquipmentStatus {
    AVAILABLE("dostępny"),
    RENTED("wypożyczony"),
    IN_SERVICE("w serwisie");

    private final String label;

    EquipmentStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
