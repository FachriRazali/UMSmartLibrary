package com.um.smartlibrary.data.model;

public class StudyPreferences {
    private final String noiseLevel; // "Quiet", "Moderate", "Group"
    private final boolean needsPowerOutlet;
    private final int groupSize; // 1 = Solo, 2-4 = Small, 5+ = Large
    private final int preferredFloor; // 0 = Any, 1, 2, 3

    public StudyPreferences(String noiseLevel, boolean needsPowerOutlet, int groupSize, int preferredFloor) {
        this.noiseLevel = noiseLevel;
        this.needsPowerOutlet = needsPowerOutlet;
        this.groupSize = groupSize;
        this.preferredFloor = preferredFloor;
    }

    public String getNoiseLevel() { return noiseLevel; }
    public boolean isNeedsPowerOutlet() { return needsPowerOutlet; }
    public int getGroupSize() { return groupSize; }
    public int getPreferredFloor() { return preferredFloor; }
}
