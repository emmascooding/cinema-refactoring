package pricing;

public interface TicketPricing {
    /**
     * Computes the final amount to charge from a non-negative base price.
     * Implementations must never return a negative price.
     */
    double calculatePrice(double baseAmount);
}
