package com.um.smartlibrary;

import com.um.smartlibrary.ai.LocalHeuristicRecommender;
import com.um.smartlibrary.data.model.StudyPreferences;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.model.ZoneRecommendation;
import com.um.smartlibrary.data.repository.SeedDataHelper;

import org.junit.Test;

import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class LocalHeuristicRecommenderTest {

    @Test
    public void quietSoloWithPower_ranksQuietZoneWithSeatsHighest() {
        LocalHeuristicRecommender recommender = new LocalHeuristicRecommender();
        List<StudyZone> zones = SeedDataHelper.getDefaultZones();
        StudyPreferences prefs = new StudyPreferences("Quiet", true, 1, 1);

        List<ZoneRecommendation> ranked = recommender.scoreZones(zones, prefs);

        assertFalse(ranked.isEmpty());
        assertEquals("Quiet Zone", ranked.get(0).getZone().getName());
        assertTrue(ranked.get(0).getScore() > ranked.get(1).getScore());
    }

    @Test
    public void groupStudy_ranksDiscussionAreaHigherThanQuietZone() {
        LocalHeuristicRecommender recommender = new LocalHeuristicRecommender();
        List<StudyZone> zones = SeedDataHelper.getDefaultZones();
        StudyPreferences prefs = new StudyPreferences("Group", true, 5, 3);

        List<ZoneRecommendation> ranked = recommender.scoreZones(zones, prefs);

        assertFalse(ranked.isEmpty());
        assertEquals("Discussion Area", ranked.get(0).getZone().getName());
    }
}
