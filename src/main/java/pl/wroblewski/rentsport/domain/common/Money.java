package pl.wroblewski.rentsport.domain.common;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Kwota pieniężna w złotych. Niemutowalny obiekt wartości - każda operacja zwraca nową kwotę.
 */
public record Money(BigDecimal amount) implements Comparable<Money> {

    public static final Money ZERO = new Money(BigDecimal.ZERO);
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    public Money {
        if (amount == null) {
            throw new InvalidValueException("Kwota nie może być pusta");
        }
        if (amount.signum() < 0) {
            throw new InvalidValueException("Kwota nie może być ujemna: " + amount);
        }
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }

    public static Money of(String value) {
        try {
            return new Money(new BigDecimal(value.trim().replace(',', '.')));
        } catch (NumberFormatException e) {
            throw new InvalidValueException("Niepoprawny format kwoty: " + value);
        }
    }

    public static Money of(long value) {
        return new Money(BigDecimal.valueOf(value));
    }

    public Money add(Money other) {
        return new Money(amount.add(other.amount));
    }

    public Money subtract(Money other) {
        return new Money(amount.subtract(other.amount));
    }

    public Money times(long factor) {
        return new Money(amount.multiply(BigDecimal.valueOf(factor)));
    }

    public Money percent(int percent) {
        return new Money(amount.multiply(BigDecimal.valueOf(percent)).divide(HUNDRED, 2, RoundingMode.HALF_UP));
    }

    public boolean isZero() {
        return amount.signum() == 0;
    }

    @Override
    public int compareTo(Money other) {
        return amount.compareTo(other.amount);
    }

    @Override
    public String toString() {
        return amount.toPlainString() + " zł";
    }
}
