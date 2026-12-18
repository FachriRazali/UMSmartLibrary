package com.um.smartlibrary.data.model;

/**
 * Firestore document model for {@code rooms/{roomId}}.
 */
public class DiscussionRoom {
    private String roomId;
    private String name;
    private String floorLabel;
    private int capacity;
    private String amenities;

    public DiscussionRoom() {
    }

    public DiscussionRoom(String roomId, String name, String floorLabel, int capacity, String amenities) {
        this.roomId = roomId;
        this.name = name;
        this.floorLabel = floorLabel;
        this.capacity = capacity;
        this.amenities = amenities;
    }

    public String getRoomId() { return roomId; }
    public void setRoomId(String roomId) { this.roomId = roomId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getFloorLabel() { return floorLabel; }
    public void setFloorLabel(String floorLabel) { this.floorLabel = floorLabel; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getAmenities() { return amenities; }
    public void setAmenities(String amenities) { this.amenities = amenities; }
}
