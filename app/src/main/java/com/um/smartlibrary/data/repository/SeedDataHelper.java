package com.um.smartlibrary.data.repository;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.WriteBatch;
import com.um.smartlibrary.data.model.DiscussionRoom;
import com.um.smartlibrary.data.model.StudyZone;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides realistic Universiti Malaya Perpustakaan Utama default data for
 * immediate first-run rendering and one-tap Firestore seeding.
 */
public final class SeedDataHelper {

    public interface SeedCallback {
        void onComplete(boolean success, String message);
    }

    private SeedDataHelper() {
    }

    public static List<StudyZone> getDefaultZones() {
        List<StudyZone> zones = new ArrayList<>();
        zones.add(new StudyZone(
                "level1_quiet", "Quiet Zone", 1, "Level 1",
                "Quiet", true, 18, 45,
                "Silent individual reading desks near the east windows."
        ));
        zones.add(new StudyZone(
                "level1_reading", "Reading Hall", 1, "Level 1",
                "Moderate", true, 54, 80,
                "Main open-plan hall with long wooden study tables."
        ));
        zones.add(new StudyZone(
                "level2_computer", "Computer Lab", 2, "Level 2",
                "Moderate", true, 28, 32,
                "Desktop workstations with dual monitors and printing access."
        ));
        zones.add(new StudyZone(
                "level2_carrels", "Individual Carrels", 2, "Level 2",
                "Quiet", true, 12, 30,
                "Partitioned deep-focus booths with dedicated power sockets."
        ));
        zones.add(new StudyZone(
                "level3_discussion", "Discussion Area", 3, "Level 3",
                "Group", true, 36, 50,
                "Open group tables for project meetings and peer tutoring."
        ));
        zones.add(new StudyZone(
                "level3_lounge", "Collaborative Lounge", 3, "Level 3",
                "Group", false, 14, 35,
                "Casual beanbags and whiteboard corners for brainstorming."
        ));
        return zones;
    }

    public static List<DiscussionRoom> getDefaultRooms() {
        List<DiscussionRoom> rooms = new ArrayList<>();
        rooms.add(new DiscussionRoom(
                "room_a", "Discussion Room A (Perdana)", "Level 3", 6,
                "Whiteboard • HDMI Display • Power"
        ));
        rooms.add(new DiscussionRoom(
                "room_b", "Discussion Room B (Za'ba)", "Level 3", 8,
                "Smart TV • Whiteboard • Glass Wall"
        ));
        rooms.add(new DiscussionRoom(
                "room_c", "Focus Pod C", "Level 2", 4,
                "Acoustic Glass • Power • Quiet"
        ));
        rooms.add(new DiscussionRoom(
                "room_d", "Seminar Room D", "Level 3", 12,
                "Projector • Conference Mic • Whiteboard"
        ));
        return rooms;
    }

    public static void seedFirestore(FirebaseFirestore db, SeedCallback callback) {
        WriteBatch batch = db.batch();
        for (StudyZone zone : getDefaultZones()) {
            batch.set(db.collection("zones").document(zone.getZoneId()), zone);
        }
        for (DiscussionRoom room : getDefaultRooms()) {
            batch.set(db.collection("rooms").document(room.getRoomId()), room);
        }
        batch.commit()
                .addOnSuccessListener(unused -> {
                    if (callback != null) callback.onComplete(true, "Seeded successfully");
                })
                .addOnFailureListener(e -> {
                    if (callback != null) callback.onComplete(false, e.getMessage());
                });
    }
}
