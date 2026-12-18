package com.um.smartlibrary;

import com.um.smartlibrary.utils.OccupancyUtils;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class OccupancyUtilsTest {

    @Test
    public void calculatePercentage_handlesNormalAndEdgeCases() {
        assertEquals(45, OccupancyUtils.calculatePercentage(18, 40));
        assertEquals(0, OccupancyUtils.calculatePercentage(0, 40));
        assertEquals(100, OccupancyUtils.calculatePercentage(50, 40)); // clamped
        assertEquals(0, OccupancyUtils.calculatePercentage(10, 0));   // zero capacity
    }

    @Test
    public void getStatus_mapsLowModerateHighThresholds() {
        assertEquals(OccupancyUtils.Status.LOW, OccupancyUtils.getStatus(0));
        assertEquals(OccupancyUtils.Status.LOW, OccupancyUtils.getStatus(49));
        assertEquals(OccupancyUtils.Status.MODERATE, OccupancyUtils.getStatus(50));
        assertEquals(OccupancyUtils.Status.MODERATE, OccupancyUtils.getStatus(80));
        assertEquals(OccupancyUtils.Status.HIGH, OccupancyUtils.getStatus(81));
        assertEquals(OccupancyUtils.Status.HIGH, OccupancyUtils.getStatus(100));
    }
}
