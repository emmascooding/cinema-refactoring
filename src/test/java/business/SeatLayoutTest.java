package business;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class SeatLayoutTest {

    @Test
    void seatsOutsideTheVipBlock_areStandard() {
        assertFalse(SeatLayout.isVip(1));
        assertFalse(SeatLayout.isVip(30));
        assertFalse(SeatLayout.isVip(61));
        assertFalse(SeatLayout.isVip(100));
    }

    @Test
    void seats31To60_areVip() {
        assertTrue(SeatLayout.isVip(31));
        assertTrue(SeatLayout.isVip(45));
        assertTrue(SeatLayout.isVip(60));
    }

    @Test
    void seatClassIds_matchTheSeatclassTable() {
        assertEquals(2, SeatLayout.seatClassIdFor(10));
        assertEquals(3, SeatLayout.seatClassIdFor(35));
    }
}
