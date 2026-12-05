package pricing;

/** VIP seats cost 20% more - matches seatclass.factor = 1.2 in public.sql and data-factor in seat.jsp. */
public class VipPricing implements TicketPricing {
    private static final double SURCHARGE_RATE = 0.20;

    @Override
    public double calculatePrice(double baseAmount) {
        if (baseAmount < 0) {
            throw new IllegalArgumentException("Base amount cannot be negative");
        }
        return baseAmount * (1.0 + SURCHARGE_RATE);
    }
}
