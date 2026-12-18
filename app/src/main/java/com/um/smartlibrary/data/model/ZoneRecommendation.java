package com.um.smartlibrary.data.model;

public class ZoneRecommendation {
    private final StudyZone zone;
    private final double score;
    private final String reason;

    public ZoneRecommendation(StudyZone zone, double score, String reason) {
        this.zone = zone;
        this.score = score;
        this.reason = reason;
    }

    public StudyZone getZone() { return zone; }
    public double getScore() { return score; }
    public String getReason() { return reason; }
}
