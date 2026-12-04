package cinema.pricing;

public class VipPricingStrategy implements PricingStrategy {
    private static final double DISCOUNT_RATE = 0.20; // 20% VIP discount

    @Override
    public double calculatePrice(double baseAmount) {
        if (baseAmount < 0) {
            throw new IllegalArgumentException("Base amount cannot be negative");
        }
        return baseAmount * (1.0 - DISCOUNT_RATE);
    }
}