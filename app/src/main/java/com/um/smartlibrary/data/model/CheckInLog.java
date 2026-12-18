package com.um.smartlibrary.data.model;

/**
 * Firestore document model for {@code checkInLogs/{logId}}.
 */
public class CheckInLog {
    private String logId;
    private String userId;
    private String zoneId;
    private String zoneName;
    private String action; // "CHECK_IN" or "CHECK_OUT"
    private long timestamp;

    public CheckInLog() {
    }

    public CheckInLog(String logId, String userId, String zoneId, String zoneName,
                      String action, long timestamp) {
        this.logId = logId;
        this.userId = userId;
        this.zoneId = zoneId;
        this.zoneName = zoneName;
        this.action = action;
        this.timestamp = timestamp;
    }

    public String getLogId() { return logId; }
    public void setLogId(String logId) { this.logId = logId; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getZoneId() { return zoneId; }
    public void setZoneId(String zoneId) { this.zoneId = zoneId; }

    public String getZoneName() { return zoneName; }
    public void setZoneName(String zoneName) { this.zoneName = zoneName; }

    public String getAction() { return action; }
    public void setAction(String action) { this.action = action; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
