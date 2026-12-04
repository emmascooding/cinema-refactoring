package cinema.pricing;

public class WeekendPricingStrategy implements PricingStrategy {
    private static final double SURCHARGE_RATE = 0.10; // 10% weekend adjustment

    @Override
    public double calculatePrice(double baseAmount) {
        if (baseAmount < 0) {
            throw new IllegalArgumentException("Base amount cannot be negative");
        }
        return baseAmount * (1.0 + SURCHARGE_RATE);
    }
}