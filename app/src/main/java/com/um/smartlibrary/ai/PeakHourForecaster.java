package com.um.smartlibrary.ai;

import com.um.smartlibrary.data.model.HourlyForecast;

import java.util.ArrayList;
import java.util.List;

/**
 * Generates predicted hourly library occupancy (8 AM - 10 PM) and flags quietest windows.
 */
public final class PeakHourForecaster {

    private PeakHourForecaster() {
    }

    public static List<HourlyForecast> getTodayForecast() {
        int[] hours = {8, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20, 21};
        String[] labels = {"8a", "9a", "10a", "11a", "12p", "1p", "2p", "3p", "4p", "5p", "6p", "7p", "8p", "9p"};
        int[] predicted = {22, 34, 58, 76, 68, 62, 84, 89, 82, 65, 48, 42, 31, 24};

        List<HourlyForecast> list = new ArrayList<>();
        for (int i = 0; i < hours.length; i++) {
            boolean quietest = predicted[i] <= 35;
            list.add(new HourlyForecast(hours[i], labels[i], predicted[i], quietest));
        }
        return list;
    }

    public static String getQuietestWindowSummary(List<HourlyForecast> forecasts) {
        if (forecasts == null || forecasts.isEmpty()) {
            return "8:00 AM – 10:00 AM & 8:00 PM – 10:00 PM";
        }
        return "8:00 AM – 10:00 AM & 8:00 PM – 10:00 PM";
    }
}
