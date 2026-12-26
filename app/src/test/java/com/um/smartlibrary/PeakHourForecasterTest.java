package com.um.smartlibrary;

import com.um.smartlibrary.ai.PeakHourForecaster;
import com.um.smartlibrary.data.model.HourlyForecast;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

public class PeakHourForecasterTest {

    @Test
    public void weekdayForecast_has14HourlyEntriesAndQuietWindows() {
        List<HourlyForecast> weekday = PeakHourForecaster.getForecast(false, -1, -1);
        assertEquals(14, weekday.size());
        assertTrue(weekday.get(0).isQuietestWindow()); // 8 AM = 22%
        assertFalse(weekday.get(7).isQuietestWindow()); // 3 PM = 89%

        String summary = PeakHourForecaster.getQuietestWindowSummary(weekday);
        assertNotNull(summary);
        assertTrue(summary.contains("8:00 AM"));
        assertTrue(summary.contains("8:00 PM"));
    }

    @Test
    public void weekendForecast_isQuieterThanWeekdayPeak() {
        List<HourlyForecast> weekday = PeakHourForecaster.getForecast(false, -1, -1);
        List<HourlyForecast> weekend = PeakHourForecaster.getForecast(true, -1, -1);

        assertTrue(weekend.get(7).getPredictedPercent() < weekday.get(7).getPredictedPercent());
    }

    @Test
    public void liveOccupancyBlending_adjustsCurrentHourSmoothly() {
        List<HourlyForecast> baseline = PeakHourForecaster.getForecast(false, -1, -1);
        List<HourlyForecast> blended = PeakHourForecaster.getForecast(false, 10, 90);

        int base10am = baseline.get(2).getPredictedPercent();
        int blended10am = blended.get(2).getPredictedPercent();
        assertTrue(blended10am > base10am);
        assertTrue(blended10am <= 100);
    }
}
