package com.um.smartlibrary.data.repository;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.um.smartlibrary.data.model.CheckInLog;
import com.um.smartlibrary.data.model.StudyZone;

import java.util.UUID;

/**
 * Performs atomic QR Check-in / Check-out using Firestore Transactions.
 */
public class CheckInRepository {

    public interface CheckInCallback {
        void onResult(boolean checkedIn, String zoneName);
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
                transaction.update(userRef,
                        "currentCheckInZone", null,
                        "currentCheckInZoneName", null);

                writeLog(transaction, userId, targetZoneId, targetZone.getName(), "CHECK_OUT");
                return new Object[]{false, targetZone.getName()};
            } else {
                // If student was checked into another zone, decrement that zone first.
                if (currentZoneId != null && !currentZoneId.isEmpty()) {
                    DocumentReference prevZoneRef = db.collection("zones").document(currentZoneId);
                    DocumentSnapshot prevSnap = transaction.get(prevZoneRef);
                    if (prevSnap.exists()) {
                        Long prevOccupied = prevSnap.getLong("occupiedSeats");
                        int decremented = prevOccupied != null ? Math.max(0, prevOccupied.intValue() - 1) : 0;
                        transaction.update(prevZoneRef, "occupiedSeats", decremented);
                    }
                }

                int newOccupied = Math.min(targetZone.getTotalSeats(), targetZone.getOccupiedSeats() + 1);
                transaction.update(targetZoneRef, "occupiedSeats", newOccupied);
                transaction.update(userRef,
                        "currentCheckInZone", targetZoneId,
                        "currentCheckInZoneName", targetZone.getName());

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
