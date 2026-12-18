package com.um.smartlibrary.data.model;

/**
 * Firestore document model for {@code reservations/{reservationId}}.
 */
public class Reservation {
    public static final String STATUS_CONFIRMED = "CONFIRMED";
    public static final String STATUS_CANCELLED = "CANCELLED";

    private String reservationId;
    private String roomId;
    private String roomName;
    private String userId;
    private String userEmail;
    private String date; // yyyy-MM-dd
    private int startHour; // 24h format, e.g., 10
    private int endHour;   // 24h format, e.g., 11
    private String status;
    private long createdAt;

    public Reservation() {
    }

    public Reservation(String reservationId, String roomId, String roomName, String userId,
                       String userEmail, String date, int startHour, int endHour,
                       String status, long createdAt) {
        this.reservationId = reservationId;
        this.roomId = roomId;
        this.roomName = roomName;
        this.userId = userId;
        this.userEmail = userEmail;
        this.date = date;
        this.startHour = startHour;
        this.endHour = endHour;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getReservationId() { return reservationId; }
    public void setReservationId(String reservationId) { this.reservationId = reservationId; }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getRoomName() { return roomName; }
    public void setRoomName(String roomName) { this.roomName = roomName; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getUserEmail() { return userEmail; }
    public void setUserEmail(String userEmail) { this.userEmail = userEmail; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public int getStartHour() { return startHour; }
    public void setStartHour(int startHour) { this.startHour = startHour; }

    public int getEndHour() { return endHour; }
    public void setEndHour(int endHour) { this.endHour = endHour; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
