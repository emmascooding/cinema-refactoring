package business;

/**
 * Single source of truth for the auditorium layout: seats 31-60 are VIP, the rest are standard.
 * The ids match the rows of the {@code seatclass} table in public.sql.
 */
public final class SeatLayout {

    public static final int STANDARD_CLASS_ID = 2;
    public static final int VIP_CLASS_ID = 3;

    private static final int FIRST_VIP_SEAT = 31;
    private static final int LAST_VIP_SEAT = 60;

    private SeatLayout() {
    }

    public static boolean isVip(int seatNumber) {
        return seatNumber >= FIRST_VIP_SEAT && seatNumber <= LAST_VIP_SEAT;
    }

    public static int seatClassIdFor(int seatNumber) {
        return isVip(seatNumber) ? VIP_CLASS_ID : STANDARD_CLASS_ID;
    }
}
