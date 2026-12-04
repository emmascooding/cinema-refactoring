package cinema.pricing;

public interface PricingStrategy {
    /**
     * Computes the final amount to charge from a non-negative base price.
     * Implementations must never return a negative price.
     */
    double calculatePrice(double baseAmount);
}
