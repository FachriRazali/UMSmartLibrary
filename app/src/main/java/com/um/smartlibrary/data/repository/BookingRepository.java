package com.um.smartlibrary.data.repository;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.FirebaseFirestoreException;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.um.smartlibrary.data.model.DiscussionRoom;
import com.um.smartlibrary.data.model.Reservation;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Manages discussion rooms and atomic, double-booking-safe reservations in Firestore.
 */
public class BookingRepository {

    public interface RoomsCallback {
        void onRoomsLoaded(List<DiscussionRoom> rooms);
    }

    public interface ReservationsListener {
        void onReservationsUpdated(List<Reservation> reservations);
        void onError(String message);
    }

    public interface ActionCallback {
        void onSuccess(String message);
        void onError(String message);
    }

    private final FirebaseFirestore db;

    public BookingRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    public void loadRooms(RoomsCallback callback) {
        db.collection("rooms").get()
                .addOnSuccessListener(snapshots -> {
                    List<DiscussionRoom> rooms = new ArrayList<>();
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        DiscussionRoom room = doc.toObject(DiscussionRoom.class);
                        if (room != null) {
                            if (room.getRoomId() == null) room.setRoomId(doc.getId());
                            rooms.add(room);
                        }
                    }
                    callback.onRoomsLoaded(rooms.isEmpty() ? SeedDataHelper.getDefaultRooms() : rooms);
                })
                .addOnFailureListener(e -> callback.onRoomsLoaded(SeedDataHelper.getDefaultRooms()));
    }

    public ListenerRegistration observeUserReservations(String userId, ReservationsListener listener) {
        return db.collection("reservations")
                .whereEqualTo("userId", userId)
                .orderBy("createdAt", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }
                    List<Reservation> list = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Reservation r = doc.toObject(Reservation.class);
                            if (r != null && Reservation.STATUS_CONFIRMED.equals(r.getStatus())) {
                                list.add(r);
                            }
                        }
                    }
                    listener.onReservationsUpdated(list);
                });
    }

    /**
     * Atomically reserves a room for [startHour, endHour) on {@code date}.
     * Uses a deterministic lock document {@code roomLocks/{roomId}_{date}_{startHour}}
     * inside a Firestore transaction to prevent concurrent double-booking.
     */
    public void createReservation(DiscussionRoom room, String userId, String userEmail,
                                  String date, int startHour, int endHour, ActionCallback callback) {
        String lockId = buildSlotLockId(room.getRoomId(), date, startHour);
        DocumentReference lockRef = db.collection("roomLocks").document(lockId);
        String reservationId = UUID.randomUUID().toString();
        DocumentReference resRef = db.collection("reservations").document(reservationId);

        db.runTransaction(transaction -> {
            DocumentSnapshot lockSnap = transaction.get(lockRef);
            if (lockSnap.exists() && Reservation.STATUS_CONFIRMED.equals(lockSnap.getString("status"))) {
                throw new FirebaseFirestoreException(
                        "This room is already booked for the selected date and time slot.",
                        FirebaseFirestoreException.Code.ABORTED
                );
            }

            Map<String, Object> lockData = new HashMap<>();
            lockData.put("roomId", room.getRoomId());
            lockData.put("date", date);
            lockData.put("startHour", startHour);
            lockData.put("endHour", endHour);
            lockData.put("reservationId", reservationId);
            lockData.put("status", Reservation.STATUS_CONFIRMED);
            transaction.set(lockRef, lockData);

            Reservation reservation = new Reservation(
                    reservationId,
                    room.getRoomId(),
                    room.getName(),
                    userId,
                    userEmail,
                    date,
                    startHour,
                    endHour,
                    Reservation.STATUS_CONFIRMED,
                    System.currentTimeMillis()
            );
            transaction.set(resRef, reservation);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess("Reservation confirmed"))
          .addOnFailureListener(e -> callback.onError(
                  e.getMessage() != null ? e.getMessage() : "Could not complete reservation."
          ));
    }

    public void cancelReservation(Reservation reservation, ActionCallback callback) {
        String lockId = buildSlotLockId(reservation.getRoomId(), reservation.getDate(), reservation.getStartHour());
        DocumentReference lockRef = db.collection("roomLocks").document(lockId);
        DocumentReference resRef = db.collection("reservations").document(reservation.getReservationId());

        db.runTransaction(transaction -> {
            transaction.update(resRef, "status", Reservation.STATUS_CANCELLED);
            transaction.delete(lockRef);
            return null;
        }).addOnSuccessListener(unused -> callback.onSuccess("Reservation cancelled"))
          .addOnFailureListener(e -> callback.onError(e.getMessage()));
    }

    public static String buildSlotLockId(String roomId, String date, int startHour) {
        return roomId + "_" + date + "_" + startHour;
    }
}
