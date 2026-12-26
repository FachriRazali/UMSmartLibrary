package com.um.smartlibrary.ai;

import com.um.smartlibrary.data.model.HourlyForecast;
import com.um.smartlibrary.utils.BookingUtils;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

/**
 * Generates predicted hourly library occupancy (8 AM – 10 PM) with separate Weekday and Weekend
 * curves, optional live occupancy adjustment, and dynamic quietest-window computation.
 */
public final class PeakHourForecaster {

    private static final int[] HOURS = {8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21};
    private static final String[] LABELS = {"8a", "9a", "10a", "11a", "12p", "1p", "2p", "3p", "4p", "5p", "6p", "7p", "8p", "9p"};
    private static final int[] WEEKDAY_BASELINE = {22, 34, 58, 76, 68, 62, 84, 89, 82, 65, 48, 42, 31, 24};
    private static final int[] WEEKEND_BASELINE = {14, 24, 38, 52, 56, 49, 60, 64, 58, 45, 34, 28, 22, 18};

    private PeakHourForecaster() {
    }

    public static boolean isTodayWeekend() {
        int day = Calendar.getInstance().get(Calendar.DAY_OF_WEEK);
        return day == Calendar.SATURDAY || day == Calendar.SUNDAY;
    }

    public static List<HourlyForecast> getTodayForecast() {
        return getForecast(isTodayWeekend(), -1, -1);
    }

    /**
     * Builds an hourly forecast using either Weekday or Weekend baselines.
     * When {@code liveOccupancyPercent} is between 0 and 100 and {@code currentHour24} is within
     * library opening hours, blends the live signal into the current and next hour.
     */
    public static List<HourlyForecast> getForecast(boolean isWeekend, int currentHour24, int liveOccupancyPercent) {
        int[] base = isWeekend ? WEEKEND_BASELINE : WEEKDAY_BASELINE;
        int[] adjusted = base.clone();

        if (liveOccupancyPercent >= 0 && liveOccupancyPercent <= 100 && currentHour24 >= 8 && currentHour24 <= 21) {
            int idx = currentHour24 - 8;
            int delta = liveOccupancyPercent - base[idx];
            adjusted[idx] = clampPercent(base[idx] + Math.round(delta * 0.75f));
            if (idx + 1 < adjusted.length) {
                adjusted[idx + 1] = clampPercent(base[idx + 1] + Math.round(delta * 0.35f));
            }
        }

        List<HourlyForecast> list = new ArrayList<>();
        for (int i = 0; i < HOURS.length; i++) {
            boolean quietest = adjusted[i] <= 35;
            list.add(new HourlyForecast(HOURS[i], LABELS[i], adjusted[i], quietest));
        }
        return list;
    }

    /**
     * Dynamically summarizes contiguous quiet windows (predicted <= 35%).
     */
    public static String getQuietestWindowSummary(List<HourlyForecast> forecasts) {
        if (forecasts == null || forecasts.isEmpty()) {
            return "No forecast available";
        }
        List<String> ranges = new ArrayList<>();
        int start = -1;
        int prev = -1;
        for (HourlyForecast f : forecasts) {
            if (f.isQuietestWindow()) {
                if (start == -1) {
                    start = f.getHour();
                }
                prev = f.getHour();
            } else if (start != -1) {
                ranges.add(BookingUtils.formatHourRange(start, prev + 1));
                start = -1;
                prev = -1;
            }
        }
        if (start != -1) {
            ranges.add(BookingUtils.formatHourRange(start, prev + 1));
        }
        if (!ranges.isEmpty()) {
            return String.join(" & ", ranges);
        }
        // Fallback: single quietest hour
        HourlyForecast min = forecasts.get(0);
        for (HourlyForecast f : forecasts) {
            if (f.getPredictedPercent() < min.getPredictedPercent()) {
                min = f;
            }
        }
        return BookingUtils.formatHourRange(min.getHour(), min.getHour() + 1);
    }

    private static int clampPercent(int value) {
        return Math.max(0, Math.min(100, value));
    }
}
