package com.um.smartlibrary.data.model;

/**
 * Firestore document model for {@code zones/{zoneId}}.
 */
public class StudyZone {
    private String zoneId;
    private String name;
    private int floorLevel;
    private String floorLabel;
    private String noiseLevel; // "Quiet", "Moderate", "Group"
    private boolean hasPowerOutlets;
    private int occupiedSeats;
    private int totalSeats;
    private String description;

    public StudyZone() {
    }

    public StudyZone(String zoneId, String name, int floorLevel, String floorLabel,
                     String noiseLevel, boolean hasPowerOutlets,
                     int occupiedSeats, int totalSeats, String description) {
        this.zoneId = zoneId;
        this.name = name;
        this.floorLevel = floorLevel;
        this.floorLabel = floorLabel;
        this.noiseLevel = noiseLevel;
        this.hasPowerOutlets = hasPowerOutlets;
        this.occupiedSeats = occupiedSeats;
        this.totalSeats = totalSeats;
        this.description = description;
    }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getFloorLevel() { return floorLevel; }
    public void setFloorLevel(int floorLevel) { this.floorLevel = floorLevel; }

    public String getFloorLabel() { return floorLabel; }
    public void setFloorLabel(String floorLabel) { this.floorLabel = floorLabel; }

    public String getNoiseLevel() { return noiseLevel; }
    public void setNoiseLevel(String noiseLevel) { this.noiseLevel = noiseLevel; }

    public boolean isHasPowerOutlets() { return hasPowerOutlets; }
    public void setHasPowerOutlets(boolean hasPowerOutlets) { this.hasPowerOutlets = hasPowerOutlets; }

    public int getOccupiedSeats() { return occupiedSeats; }
    public void setOccupiedSeats(int occupiedSeats) { this.occupiedSeats = occupiedSeats; }

    public int getTotalSeats() { return totalSeats; }
    public void setTotalSeats(int totalSeats) { this.totalSeats = totalSeats; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public int getAvailableSeats() {
        return Math.max(0, totalSeats - occupiedSeats);
    }
}
