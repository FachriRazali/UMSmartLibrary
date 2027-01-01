package com.um.smartlibrary.utils;

import com.um.smartlibrary.data.model.Reservation;

import java.util.List;
import java.util.Locale;

/**
 * Time-slot overlap and double-booking validation helpers.
 */
public final class BookingUtils {

    public static final int MAX_DAILY_BOOKINGS = 3;

    public static boolean hasReachedDailyLimit(int currentBookingCount) {
        return currentBookingCount >= MAX_DAILY_BOOKINGS;
    }
    private BookingUtils() {
    }

    /**
     * Checks whether two half-open intervals [start1, end1) and [start2, end2) overlap.
     */
    public static boolean hasTimeOverlap(int start1, int end1, int start2, int end2) {
        if (start1 >= end1 || start2 >= end2) {
            return false;
        }
        return start1 < end2 && start2 < end1;
    }

    /**
     * Checks whether any active (CONFIRMED) reservation conflicts with the requested room, date, and slot.
     */
    public static boolean hasReservationConflict(List<Reservation> existingReservations,
                                                 String roomId,
                                                 String date,
                                                 int startHour,
                                                 int endHour) {
        if (existingReservations == null || roomId == null || date == null) {
            return false;
        }
        for (Reservation r : existingReservations) {
            if (!Reservation.STATUS_CONFIRMED.equals(r.getStatus())) {
                continue;
            }
            if (roomId.equals(r.getRoomId())
                    && date.equals(r.getDate())
                    && hasTimeOverlap(startHour, endHour, r.getStartHour(), r.getEndHour())) {
                return true;
            }
        }
        return false;
    }

    public static String formatHourRange(int startHour, int endHour) {
        return String.format(Locale.US, "%s – %s", formatHour(startHour), formatHour(endHour));
    }

    public static String formatHour(int hour24) {
        if (hour24 == 0 || hour24 == 24) {
            return "12:00 AM";
        } else if (hour24 == 12) {
            return "12:00 PM";
        } else if (hour24 < 12) {
            return hour24 + ":00 AM";
        } else {
            return (hour24 - 12) + ":00 PM";
        }
    }
}
