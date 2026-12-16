package pl.wroblewski.rentsport.domain.rental;

import java.time.LocalDate;
import java.util.List;
import pl.wroblewski.rentsport.domain.common.Money;
import pl.wroblewski.rentsport.domain.customer.Customer;
import pl.wroblewski.rentsport.domain.rental.pricing.DiscountPolicy;
import pl.wroblewski.rentsport.domain.rental.pricing.LongRentalDiscount;
import pl.wroblewski.rentsport.domain.rental.pricing.LoyalCustomerDiscount;

/**
 * Oblicza należność za wypożyczenie przy zwrocie sprzętu. Rabaty nie sumują się -
 * stosowany jest najwyższy rabat spośród przekazanych strategii.
 */
public class PriceCalculator {

    static final int LATE_FEE_PERCENT = 150;

    private final List<DiscountPolicy> discountPolicies;

    public PriceCalculator() {
        this(List.of(new LoyalCustomerDiscount(), new LongRentalDiscount()));
    }

    public PriceCalculator(List<DiscountPolicy> discountPolicies) {
        this.discountPolicies = List.copyOf(discountPolicies);
    }

    public RentalCharge calculate(Rental rental, Customer customer, LocalDate returnDate) {
        Money baseFee = rental.dailyTotal().times(rental.period().days());
        Money discount = baseFee.percent(bestDiscountPercent(rental, customer));
        Money lateFee = lateFee(rental, returnDate);
        return new RentalCharge(baseFee, discount, lateFee);
    }

    private int bestDiscountPercent(Rental rental, Customer customer) {
        return discountPolicies.stream()
                .mapToInt(policy -> policy.discountPercent(rental, customer))
                .max()
                .orElse(0);
    }

    private Money lateFee(Rental rental, LocalDate returnDate) {
        long overdueDays = rental.period().overdueDays(returnDate);
        return rental.dailyTotal().times(overdueDays).percent(LATE_FEE_PERCENT);
    }
}
