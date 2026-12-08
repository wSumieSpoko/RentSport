package pl.wroblewski.rentsport.domain.rental;

import java.util.Objects;
import pl.wroblewski.rentsport.domain.common.InvalidValueException;
import pl.wroblewski.rentsport.domain.common.Money;

/**
 * Rozliczenie wypożyczenia: opłata podstawowa, rabat i kara za zwłokę.
 */
public record RentalCharge(Money baseFee, Money discount, Money lateFee) {

    public RentalCharge {
        Objects.requireNonNull(baseFee, "baseFee");
        Objects.requireNonNull(discount, "discount");
        Objects.requireNonNull(lateFee, "lateFee");
        if (discount.compareTo(baseFee) > 0) {
            throw new InvalidValueException("Rabat nie może przekraczać opłaty podstawowej");
        }
    }

    public Money total() {
        return baseFee.subtract(discount).add(lateFee);
    }
}
