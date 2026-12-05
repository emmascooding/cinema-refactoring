package pricing;

public class StandardPricing implements TicketPricing {
    @Override
    public double calculatePrice(double baseAmount) {
        validateAmount(baseAmount);
        return baseAmount;
    }

    private void validateAmount(double baseAmount) {
        if (baseAmount < 0) {
            throw new IllegalArgumentException("Base amount cannot be negative");
        }
    }
}