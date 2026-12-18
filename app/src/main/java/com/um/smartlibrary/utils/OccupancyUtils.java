package com.um.smartlibrary.utils;

import com.um.smartlibrary.R;

/**
 * Pure occupancy percentage and capacity status calculations.
 */
public final class OccupancyUtils {

    public enum Status {
        LOW,
        MODERATE,
        HIGH
    }

    private OccupancyUtils() {
    }

    public static int calculatePercentage(int occupied, int total) {
        if (total <= 0) {
            return 0;
        }
        int clampedOccupied = Math.max(0, Math.min(occupied, total));
        return Math.round((clampedOccupied * 100f) / total);
    }

    public static Status getStatus(int percentage) {
        if (percentage < 50) {
            return Status.LOW;
        } else if (percentage <= 80) {
            return Status.MODERATE;
        } else {
            return Status.HIGH;
        }
    }

    public static int getStatusTextColorRes(Status status) {
        switch (status) {
            case LOW:
                return R.color.status_low_text;
            case MODERATE:
                return R.color.status_moderate_text;
            case HIGH:
            default:
                return R.color.status_high_text;
        }
    }

    public static int getStatusBgColorRes(Status status) {
        switch (status) {
            case LOW:
                return R.color.status_low_bg;
            case MODERATE:
                return R.color.status_moderate_bg;
            case HIGH:
            default:
                return R.color.status_high_bg;
        }
    }
}
