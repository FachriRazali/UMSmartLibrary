package com.um.smartlibrary.data.repository;

import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.MetadataChanges;
import com.google.firebase.firestore.Query;
import com.um.smartlibrary.data.model.StudyZone;

import java.util.ArrayList;
import java.util.List;

/**
 * Streams real-time library zone occupancy from Firestore {@code zones},
 * with immediate local fallback so the dashboard never stalls on first run.
 */
public class ZoneRepository {

    public interface ZonesListener {
        void onZonesUpdated(List<StudyZone> zones, boolean isFromFallback);
        void onError(String message);
    }

    private final FirebaseFirestore db;

    public ZoneRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public ListenerRegistration observeZones(ZonesListener listener) {
        return db.collection("zones")
                .orderBy("floorLevel", Query.Direction.ASCENDING)
                .addSnapshotListener(MetadataChanges.INCLUDE, (snapshots, error) -> {
                    if (error != null) {
                        listener.onZonesUpdated(SeedDataHelper.getDefaultZones(), true);
                        listener.onError(error.getMessage());
                        return;
                    }
                    if (snapshots == null || snapshots.isEmpty()) {
                        listener.onZonesUpdated(SeedDataHelper.getDefaultZones(), true);
                        return;
                    }
                    List<StudyZone> zones = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        StudyZone zone = doc.toObject(StudyZone.class);
                        if (zone != null) {
                            if (zone.getZoneId() == null) {
                                zone.setZoneId(doc.getId());
                            }
                            zones.add(zone);
                        }
                    }
                    if (zones.isEmpty()) {
                        listener.onZonesUpdated(SeedDataHelper.getDefaultZones(), true);
                    } else {
                        boolean isFromCache = snapshots.getMetadata().isFromCache();
                        listener.onZonesUpdated(zones, isFromCache);
                    }
                });
    }
}
