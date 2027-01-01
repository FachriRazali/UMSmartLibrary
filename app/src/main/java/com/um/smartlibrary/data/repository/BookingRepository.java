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
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * Manages discussion rooms, real-time slot availability via {@code roomLocks},
 * and atomic, double-booking-safe reservations in Firestore.
 */
public class BookingRepository {

    public static final int MAX_DAILY_BOOKINGS = 3;

    public interface RoomsCallback {
        void onRoomsLoaded(List<DiscussionRoom> rooms);
    }

    public interface ReservationsListener {
        void onReservationsUpdated(List<Reservation> reservations);
        void onError(String message);
    }

    public interface BookedRoomsListener {
        void onBookedRoomsUpdated(Set<String> bookedRoomIds);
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
        // Single-field filter (no composite index required); sort active-first, then newest-first on client.
        return db.collection("reservations")
                .whereEqualTo("userId", userId)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }
                    List<Reservation> list = new ArrayList<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            Reservation r = doc.toObject(Reservation.class);
                            if (r != null) {
                                if (r.getReservationId() == null) {
                                    r.setReservationId(doc.getId());
                                }
                                list.add(r);
                            }
                        }
                    }
                    Collections.sort(list, (a, b) -> {
                        boolean aConfirmed = Reservation.STATUS_CONFIRMED.equals(a.getStatus());
                        boolean bConfirmed = Reservation.STATUS_CONFIRMED.equals(b.getStatus());
                        if (aConfirmed != bConfirmed) {
                            return aConfirmed ? -1 : 1;
                        }
                        return Long.compare(b.getCreatedAt(), a.getCreatedAt());
                    });
                    listener.onReservationsUpdated(list);
                });
    }

    /**
     * Streams room IDs that are currently locked (booked by ANY student) for the given date and hour.
     */
    public ListenerRegistration observeBookedRoomIds(String date, int startHour, BookedRoomsListener listener) {
        return db.collection("roomLocks")
                .whereEqualTo("date", date)
                .whereEqualTo("startHour", startHour)
                .addSnapshotListener((snapshots, error) -> {
                    if (error != null) {
                        listener.onError(error.getMessage());
                        return;
                    }
                    Set<String> booked = new HashSet<>();
                    if (snapshots != null) {
                        for (DocumentSnapshot doc : snapshots.getDocuments()) {
                            if (Reservation.STATUS_CONFIRMED.equals(doc.getString("status"))) {
                                String roomId = doc.getString("roomId");
                                if (roomId != null && !roomId.isEmpty()) {
                                    booked.add(roomId);
                                }
                            }
                        }
                    }
                    listener.onBookedRoomsUpdated(booked);
                });
    }

    /**
     * Atomically reserves a room for [startHour, endHour) on {@code date}.
     * Enforces a maximum of {@link #MAX_DAILY_BOOKINGS} confirmed bookings per user per day,
     * and uses a deterministic lock document {@code roomLocks/{roomId}_{date}_{startHour}}
     * inside a Firestore transaction to prevent concurrent double-booking.
     */
    public void createReservation(DiscussionRoom room, String userId, String userEmail,
                                  String date, int startHour, int endHour, ActionCallback callback) {
        // Single-field filter (no composite index required); count confirmed bookings for this date.
        db.collection("reservations")
                .whereEqualTo("userId", userId)
                .get()
                .addOnSuccessListener(snapshots -> {
                    int dailyCount = 0;
                    for (DocumentSnapshot doc : snapshots.getDocuments()) {
                        if (date.equals(doc.getString("date"))
                                && Reservation.STATUS_CONFIRMED.equals(doc.getString("status"))) {
                            dailyCount++;
                        }
                    }
                    if (dailyCount >= MAX_DAILY_BOOKINGS) {
                        callback.onError("Daily limit reached: You can only have up to "
                                + MAX_DAILY_BOOKINGS + " bookings per day.");
                        return;
                    }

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
                                lockData.put("userId", userId);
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
                })
                .addOnFailureListener(e -> callback.onError(
                        e.getMessage() != null ? e.getMessage() : "Could not verify daily booking limit."
                ));
    }

    public void cancelReservation(Reservation reservation, String currentUserId, ActionCallback callback) {
        String lockId = buildSlotLockId(reservation.getRoomId(), reservation.getDate(), reservation.getStartHour());
        DocumentReference lockRef = db.collection("roomLocks").document(lockId);
        DocumentReference resRef = db.collection("reservations").document(reservation.getReservationId());

        db.runTransaction(transaction -> {
                    DocumentSnapshot resSnap = transaction.get(resRef);
                    if (!resSnap.exists()) {
                        throw new FirebaseFirestoreException("Reservation not found.", FirebaseFirestoreException.Code.NOT_FOUND);
                    }
                    String ownerId = resSnap.getString("userId");
                    if (currentUserId != null && ownerId != null && !currentUserId.equals(ownerId)) {
                        throw new FirebaseFirestoreException(
                                "You can only cancel your own reservations.",
                                FirebaseFirestoreException.Code.PERMISSION_DENIED
                        );
                    }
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