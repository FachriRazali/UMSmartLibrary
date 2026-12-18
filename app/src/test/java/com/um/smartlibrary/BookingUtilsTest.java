package com.um.smartlibrary;

import com.um.smartlibrary.data.model.Reservation;
import com.um.smartlibrary.utils.BookingUtils;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class BookingUtilsTest {

    @Test
    public void timeOverlap_detectsOverlappingAndAdjacentSlots() {
        assertTrue(BookingUtils.hasTimeOverlap(10, 12, 11, 13));
        assertTrue(BookingUtils.hasTimeOverlap(10, 11, 10, 11));
        assertFalse(BookingUtils.hasTimeOverlap(10, 11, 11, 12)); // back-to-back is valid
        assertFalse(BookingUtils.hasTimeOverlap(9, 10, 14, 15));
    }

    @Test
    public void reservationConflict_detectsSameRoomDateAndSlot() {
        Reservation active = new Reservation(
                "res_1", "room_a", "Room A", "u1", "a@siswa.um.edu.my",
                "2026-12-20", 10, 11, Reservation.STATUS_CONFIRMED, 1000L
        );
        Reservation cancelled = new Reservation(
                "res_2", "room_b", "Room B", "u1", "a@siswa.um.edu.my",
                "2026-12-20", 10, 11, Reservation.STATUS_CANCELLED, 1000L
        );

        List<Reservation> list = Arrays.asList(active, cancelled);

        assertTrue(BookingUtils.hasReservationConflict(list, "room_a", "2026-12-20", 10, 11));
        assertFalse(BookingUtils.hasReservationConflict(list, "room_a", "2026-12-20", 11, 12));
        assertFalse(BookingUtils.hasReservationConflict(list, "room_a", "2026-12-21", 10, 11));
        assertFalse(BookingUtils.hasReservationConflict(list, "room_b", "2026-12-20", 10, 11));
        assertFalse(BookingUtils.hasReservationConflict(Collections.emptyList(), "room_a", "2026-12-20", 10, 11));
    }
}
