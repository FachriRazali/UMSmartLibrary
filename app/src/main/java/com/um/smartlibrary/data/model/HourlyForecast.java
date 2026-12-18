package com.um.smartlibrary.data.model;

public class HourlyForecast {
    private final int hour;
    private final String label;
    private final int predictedPercent;
    private final boolean quietestWindow;

    public HourlyForecast(int hour, String label, int predictedPercent, boolean quietestWindow) {
        this.hour = hour;
        this.label = label;
        this.predictedPercent = predictedPercent;
        this.quietestWindow = quietestWindow;
    }

    public int getHour() { return hour; }
    public String getLabel() { return label; }
    public int getPredictedPercent() { return predictedPercent; }
    public boolean isQuietestWindow() { return quietestWindow; }
}
