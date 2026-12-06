package pricing;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PricingTest {

    private static final double BASE = 100_000.0;
    private static final double DELTA = 0.001;

    @Test
    void standardPricing_returnsBaseAmountUnchanged() {
        assertEquals(BASE, new StandardPricing().calculatePrice(BASE), DELTA);
    }

    @Test
    void studentPricing_applies15PercentDiscount() {
        assertEquals(85_000.0, new StudentPricing().calculatePrice(BASE), DELTA);
    }

    @Test
    void vipPricing_appliesTwentyPercentSurcharge() {
        assertEquals(120_000.0, new VipPricing().calculatePrice(BASE), DELTA);
    }

    @Test
    void weekendPricing_appliesTenPercentSurcharge() {
        assertEquals(110_000.0, new WeekendPricing().calculatePrice(BASE), DELTA);
    }

    @Test
    void everyStrategy_acceptsZeroAmount() {
        assertEquals(0.0, new StandardPricing().calculatePrice(0.0), DELTA);
        assertEquals(0.0, new StudentPricing().calculatePrice(0.0), DELTA);
        assertEquals(0.0, new VipPricing().calculatePrice(0.0), DELTA);
        assertEquals(0.0, new WeekendPricing().calculatePrice(0.0), DELTA);
    }

    @Test
    void everyStrategy_rejectsNegativeAmount() {
        TicketPricing[] strategies = {
                new StandardPricing(), new StudentPricing(), new VipPricing(), new WeekendPricing()
        };
        for (TicketPricing strategy : strategies) {
            assertThrows(IllegalArgumentException.class, () -> strategy.calculatePrice(-1.0),
                    strategy.getClass().getSimpleName() + " must reject negative amounts");
        }
    }
}
