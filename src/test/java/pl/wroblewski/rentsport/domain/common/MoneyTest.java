package pl.wroblewski.rentsport.domain.common;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class MoneyTest {

    @Test
    void shouldAddAndMultiplyAmounts() {
        Money result = Money.of("12.50").times(3).add(Money.of(5));

        assertEquals(Money.of("42.50"), result);
    }

    @Test
    void shouldCalculatePercentWithRoundingToGrosze() {
        assertEquals(Money.of("3.33"), Money.of("33.30").percent(10));
        assertEquals(Money.of("45.00"), Money.of(30).percent(150));
    }

    @Test
    void shouldTreatAmountsWithDifferentScaleAsEqual() {
        assertEquals(Money.of("10"), Money.of("10.00"));
    }

    @Test
    void shouldRejectNegativeAmount() {
        assertThrows(InvalidValueException.class, () -> Money.of("-1"));
    }

    @Test
    void shouldRejectSubtractionBelowZero() {
        assertThrows(InvalidValueException.class, () -> Money.of(5).subtract(Money.of(6)));
    }

    @Test
    void shouldRejectMalformedText() {
        InvalidValueException ex = assertThrows(InvalidValueException.class, () -> Money.of("abc"));

        assertTrue(ex.getMessage().contains("abc"));
    }
}
