package com.um.smartlibrary.ai;

import com.um.smartlibrary.data.model.StudyPreferences;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.model.ZoneRecommendation;
import com.um.smartlibrary.utils.OccupancyUtils;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

/**
 * Deterministic, offline-ready heuristic recommender that scores library zones
 * against student preferences and live seat availability.
 */
public class LocalHeuristicRecommender implements StudySpaceRecommender {

    @Override
    public void recommend(List<StudyZone> zones, StudyPreferences preferences, Callback callback) {
        List<ZoneRecommendation> scored = scoreZones(zones, preferences);
        if (callback != null) {
            callback.onResult(scored, false);
        }
    }

    public List<ZoneRecommendation> scoreZones(List<StudyZone> zones, StudyPreferences prefs) {
        if (zones == null || zones.isEmpty()) {
            return Collections.emptyList();
        }
        List<ZoneRecommendation> results = new ArrayList<>();
        for (StudyZone zone : zones) {
            double score = 0.0;
            List<String> reasons = new ArrayList<>();

            int pct = OccupancyUtils.calculatePercentage(zone.getOccupiedSeats(), zone.getTotalSeats());
            int available = zone.getAvailableSeats();

            // 1. Availability score (0 - 35 pts)
            if (available == 0) {
                score -= 50.0;
                reasons.add("Currently full");
            } else {
                score += (100 - pct) * 0.35;
                if (pct < 50) {
                    reasons.add(available + " seats open");
                }
            }

            // 2. Noise level match (0 - 30 pts)
            if (prefs.getNoiseLevel() != null && prefs.getNoiseLevel().equalsIgnoreCase(zone.getNoiseLevel())) {
                score += 30.0;
                reasons.add("matches " + zone.getNoiseLevel().toLowerCase() + " vibe");
            } else if ("Moderate".equalsIgnoreCase(zone.getNoiseLevel())) {
                score += 10.0;
            }

            // 3. Power outlet requirement (0 - 15 pts)
            if (prefs.isNeedsPowerOutlet()) {
                if (zone.isHasPowerOutlets()) {
                    score += 15.0;
                    reasons.add("power outlets at desks");
                } else {
                    score -= 15.0;
                }
            }

            // 4. Group size suitability (0 - 10 pts)
            if (prefs.getGroupSize() >= 2 && "Group".equalsIgnoreCase(zone.getNoiseLevel())) {
                score += 10.0;
                reasons.add("group-friendly tables");
            } else if (prefs.getGroupSize() == 1 && "Quiet".equalsIgnoreCase(zone.getNoiseLevel())) {
                score += 10.0;
                reasons.add("ideal for solo focus");
            }

            // 5. Preferred floor match (0 - 10 pts)
            if (prefs.getPreferredFloor() > 0 && zone.getFloorLevel() == prefs.getPreferredFloor()) {
                score += 10.0;
                reasons.add("on Level " + prefs.getPreferredFloor());
            }

            String summaryReason = reasons.isEmpty()
                    ? zone.getAvailableSeats() + " seats available on " + zone.getFloorLabel()
                    : capitalizeFirst(String.join(" • ", reasons));

            results.add(new ZoneRecommendation(zone, score, summaryReason));
        }

        Collections.sort(results, new Comparator<ZoneRecommendation>() {
            @Override
            public int compare(ZoneRecommendation a, ZoneRecommendation b) {
                return Double.compare(b.getScore(), a.getScore());
            }
        });

        return results.size() > 3 ? new ArrayList<>(results.subList(0, 3)) : results;
    }

    private String capitalizeFirst(String input) {
        if (input == null || input.isEmpty()) {
            return "";
        }
        return Character.toUpperCase(input.charAt(0)) + input.substring(1);
    }
}
