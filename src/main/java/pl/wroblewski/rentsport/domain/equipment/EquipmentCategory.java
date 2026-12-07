package pl.wroblewski.rentsport.domain.equipment;

/**
 * Kategoria sprzętu sportowego.
 */
public enum EquipmentCategory {
    SKIS("NAR", "narty"),
    SNOWBOARD("SNB", "snowboard"),
    BIKE("ROW", "rower"),
    KAYAK("KAJ", "kajak");

    private final String code;
    private final String label;

    EquipmentCategory(String code, String label) {
        this.code = code;
        this.label = label;
    }

    public String code() {
        return code;
    }

    public String label() {
        return label;
    }
}
