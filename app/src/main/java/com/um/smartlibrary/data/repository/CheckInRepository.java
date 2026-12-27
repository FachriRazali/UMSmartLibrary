package com.um.smartlibrary.data.repository;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.SetOptions;
import com.um.smartlibrary.data.model.CheckInLog;
import com.um.smartlibrary.data.model.StudyZone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Performs atomic QR Check-in / Check-out using Firestore Transactions
 * and streams recent check-in history from {@code checkInLogs}.
 */
public class CheckInRepository {

    public interface CheckInCallback {
        void onResult(boolean checkedIn, String zoneName);
        void onError(String message);
    }

    public interface LogsListener {
        void onLogsUpdated(List<CheckInLog> logs);
        void onError(String message);
    }

    private final FirebaseFirestore db;

    public CheckInRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public void toggleZoneCheckIn(String uid, String userId, String targetZoneId, CheckInCallback callback) {
        if (uid == null || targetZoneId == null || targetZoneId.trim().isEmpty()) {
            callback.onError("Invalid student session or QR zone code.");
            return;
        }

        final DocumentReference userRef = db.collection("users").document(uid);
        final DocumentReference targetZoneRef = db.collection("zones").document(targetZoneId);

        db.runTransaction(transaction -> {
            DocumentSnapshot userSnap = transaction.get(userRef);
            DocumentSnapshot targetZoneSnap = transaction.get(targetZoneRef);

            if (!targetZoneSnap.exists()) {
                throw new FirebaseFirestoreException(
                        "Zone '" + targetZoneId + "' not found. Seed demo data in Profile first.",
                        FirebaseFirestoreException.Code.NOT_FOUND
                );
            }

            StudyZone targetZone = targetZoneSnap.toObject(StudyZone.class);
            if (targetZone == null) {
                throw new FirebaseFirestoreException("Invalid zone data.", FirebaseFirestoreException.Code.ABORTED);
            }

            String currentZoneId = userSnap.exists() ? userSnap.getString("currentCheckInZone") : null;
            boolean isCheckingOutSameZone = targetZoneId.equals(currentZoneId);

            if (isCheckingOutSameZone) {
                int newOccupied = Math.max(0, targetZone.getOccupiedSeats() - 1);
                transaction.update(targetZoneRef, "occupiedSeats", newOccupied);

                Map<String, Object> userUpdate = new HashMap<>();
                userUpdate.put("currentCheckInZone", null);
                userUpdate.put("currentCheckInZoneName", null);
                transaction.set(userRef, userUpdate, SetOptions.merge());

                writeLog(transaction, userId, targetZoneId, targetZone.getName(), "CHECK_OUT");
                return new Object[]{false, targetZone.getName()};
            } else {
                // Reject check-in when the target zone is already at full capacity.
                if (targetZone.getTotalSeats() > 0 && targetZone.getOccupiedSeats() >= targetZone.getTotalSeats()) {
                    throw new FirebaseFirestoreException(
                            targetZone.getName() + " is currently full ("
                                    + targetZone.getOccupiedSeats() + " / " + targetZone.getTotalSeats()
                                    + " seats). Please choose another zone.",
                            FirebaseFirestoreException.Code.RESOURCE_EXHAUSTED
                    );
                }

                // Read previous zone BEFORE issuing any writes (Firestore transaction rule).
                DocumentReference prevZoneRef = null;
                DocumentSnapshot prevSnap = null;
                if (currentZoneId != null && !currentZoneId.isEmpty()) {
                    prevZoneRef = db.collection("zones").document(currentZoneId);
                    prevSnap = transaction.get(prevZoneRef);
                }

                if (prevZoneRef != null && prevSnap != null && prevSnap.exists()) {
                    Long prevOccupied = prevSnap.getLong("occupiedSeats");
                    int decremented = prevOccupied != null ? Math.max(0, prevOccupied.intValue() - 1) : 0;
                    transaction.update(prevZoneRef, "occupiedSeats", decremented);
                }

                int newOccupied = targetZone.getOccupiedSeats() + 1;
                transaction.update(targetZoneRef, "occupiedSeats", newOccupied);

                Map<String, Object> userUpdate = new HashMap<>();
                userUpdate.put("currentCheckInZone", targetZoneId);
                userUpdate.put("currentCheckInZoneName", targetZone.getName());
                if (!userSnap.exists() && userId != null) {
                    userUpdate.put("uid", uid);
                    userUpdate.put("userId", userId);
                }
                transaction.set(userRef, userUpdate, SetOptions.merge());

                writeLog(transaction, userId, targetZoneId, targetZone.getName(), "CHECK_IN");
                return new Object[]{true, targetZone.getName()};
            }
        }).addOnSuccessListener(result -> {
            boolean checkedIn = (Boolean) result[0];
            String zoneName = (String) result[1];
            callback.onResult(checkedIn, zoneName);
        }).addOnFailureListener(e -> callback.onError(
                e.getMessage() != null ? e.getMessage() : "Check-in transaction failed."
        ));
    }

    public ListenerRegistration observeUserCheckInLogs(String userId, LogsListener listener) {
        if (userId == null || userId.trim().isEmpty()) {
            listener.onLogsUpdated(new ArrayList<>());
            return null;
        }
        // Single-field filter (no composite index required); sort newest-first on client.
        return db.collection("checkInLogs")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }
                    List<CheckInLog> logs = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            CheckInLog log = doc.toObject(CheckInLog.class);
                            if (log != null) {
                                logs.add(log);
                            }
                        }
                    }
                    Collections.sort(logs, (a, b) -> Long.compare(b.getTimestamp(), a.getTimestamp()));
                    if (logs.size() > 15) {
                        logs = new ArrayList<>(logs.subList(0, 15));
                    }
                    listener.onLogsUpdated(logs);
                });
    }

    private void writeLog(com.google.firebase.firestore.Transaction transaction,
                          String userId, String zoneId, String zoneName, String action) {
        String logId = UUID.randomUUID().toString();
        CheckInLog log = new CheckInLog(
                logId,
                userId != null ? userId : "UNKNOWN",
                zoneId,
                zoneName,
                action,
                System.currentTimeMillis()
        );
        transaction.set(db.collection("checkInLogs").document(logId), log);
    }
}
