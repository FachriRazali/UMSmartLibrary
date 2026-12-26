package com.um.smartlibrary.ui.booking;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.DiscussionRoom;
import com.um.smartlibrary.data.model.Reservation;
import com.um.smartlibrary.data.repository.AuthRepository;
import com.um.smartlibrary.data.repository.BookingRepository;
import com.um.smartlibrary.data.repository.SeedDataHelper;
import com.um.smartlibrary.databinding.FragmentBookingBinding;
import com.um.smartlibrary.utils.BookingUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public class BookingFragment extends Fragment {

    private FragmentBookingBinding binding;
    private BookingRepository bookingRepository;
    private AuthRepository authRepository;
    private RoomAdapter roomAdapter;
    private ReservationAdapter reservationAdapter;
    private ListenerRegistration reservationsListener;
    private ListenerRegistration bookedRoomsListener;

    private final Calendar selectedCalendar = Calendar.getInstance();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
    private int selectedStartHour = 9;
    private boolean showingMyBookings = false;
    private List<Reservation> activeReservations = new ArrayList<>();
    private Set<String> bookedRoomIds = new HashSet<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentBookingBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        bookingRepository = new BookingRepository();
        authRepository = new AuthRepository();

        roomAdapter = new RoomAdapter(this::confirmBooking);
        reservationAdapter = new ReservationAdapter(this::cancelBooking);

        binding.rvBookingList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvBookingList.setAdapter(roomAdapter);

        updateDateLabel();
        binding.btnPickDate.setOnClickListener(v -> openDatePicker());

        binding.cgTimeSlots.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.slot_10) selectedStartHour = 10;
            else if (id == R.id.slot_11) selectedStartHour = 11;
            else if (id == R.id.slot_14) selectedStartHour = 14;
            else if (id == R.id.slot_15) selectedStartHour = 15;
            else if (id == R.id.slot_16) selectedStartHour = 16;
            else selectedStartHour = 9;
            subscribeToSlotAvailability();
        });

        binding.cgBookingTabs.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            showingMyBookings = checkedIds.get(0) == R.id.chip_tab_my_bookings;
            switchTab();
        });

        roomAdapter.submitList(SeedDataHelper.getDefaultRooms());
        bookingRepository.loadRooms(rooms -> {
            if (isAdded()) {
                roomAdapter.submitList(rooms);
            }
        });

        subscribeToSlotAvailability();

        FirebaseUser user = authRepository.getCurrentUser();
        if (user != null) {
            reservationsListener = bookingRepository.observeUserReservations(user.getUid(),
                    new BookingRepository.ReservationsListener() {
                        @Override
                        public void onReservationsUpdated(List<Reservation> reservations) {
                            if (!isAdded()) return;
                            activeReservations = reservations;
                            reservationAdapter.submitList(reservations);
                            if (showingMyBookings) {
                                binding.tvEmptyBookings.setVisibility(
                                        reservations.isEmpty() ? View.VISIBLE : View.GONE);
                            }
                        }

                        @Override
                        public void onError(String message) {
                            if (isAdded()) {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
        }
    }

    private void subscribeToSlotAvailability() {
        if (bookedRoomsListener != null) {
            bookedRoomsListener.remove();
            bookedRoomsListener = null;
        }
        String date = dateFormat.format(selectedCalendar.getTime());
        bookedRoomsListener = bookingRepository.observeBookedRoomIds(date, selectedStartHour,
                new BookingRepository.BookedRoomsListener() {
                    @Override
                    public void onBookedRoomsUpdated(Set<String> ids) {
                        if (!isAdded()) return;
                        bookedRoomIds = ids != null ? ids : new HashSet<>();
                        roomAdapter.setBookedRoomIds(bookedRoomIds);
                    }

                    @Override
                    public void onError(String message) {
                        // Fall back cleanly to transaction-time conflict validation
                    }
                });
    }

    private void switchTab() {
        if (showingMyBookings) {
            binding.llSlotControls.setVisibility(View.GONE);
            binding.rvBookingList.setAdapter(reservationAdapter);
            binding.tvEmptyBookings.setVisibility(activeReservations.isEmpty() ? View.VISIBLE : View.GONE);
        } else {
            binding.llSlotControls.setVisibility(View.VISIBLE);
            binding.rvBookingList.setAdapter(roomAdapter);
            binding.tvEmptyBookings.setVisibility(View.GONE);
        }
    }

    private void openDatePicker() {
        DatePickerDialog dialog = new DatePickerDialog(
                requireContext(),
                (view, year, month, dayOfMonth) -> {
                    selectedCalendar.set(year, month, dayOfMonth);
                    updateDateLabel();
                    subscribeToSlotAvailability();
                },
                selectedCalendar.get(Calendar.YEAR),
                selectedCalendar.get(Calendar.MONTH),
                selectedCalendar.get(Calendar.DAY_OF_MONTH)
        );
        dialog.getDatePicker().setMinDate(System.currentTimeMillis() - 1000);
        dialog.show();
    }

    private void updateDateLabel() {
        String formatted = dateFormat.format(selectedCalendar.getTime());
        binding.tvSelectedDate.setText(getString(R.string.label_selected_date, formatted));
    }

    private void confirmBooking(DiscussionRoom room) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) {
            Toast.makeText(requireContext(), "Please sign in first.", Toast.LENGTH_SHORT).show();
            return;
        }
        String date = dateFormat.format(selectedCalendar.getTime());
        int endHour = selectedStartHour + 1;
        String email = user.getEmail() != null ? user.getEmail() : "student@siswa.um.edu.my";

        if (bookedRoomIds.contains(room.getRoomId())
                || BookingUtils.hasReservationConflict(activeReservations, room.getRoomId(), date, selectedStartHour, endHour)) {
            Toast.makeText(requireContext(), R.string.booking_conflict, Toast.LENGTH_LONG).show();
            return;
        }

        bookingRepository.createReservation(room, user.getUid(), email, date, selectedStartHour, endHour,
                new BookingRepository.ActionCallback() {
                    @Override
                    public void onSuccess(String message) {
                        if (!isAdded()) return;
                        String range = BookingUtils.formatHourRange(selectedStartHour, endHour);
                        Toast.makeText(requireContext(),
                                getString(R.string.booking_confirmed, room.getName(), range),
                                Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(String message) {
                        if (isAdded()) {
                            Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                        }
                    }
                });
    }

    private void cancelBooking(Reservation reservation) {
        FirebaseUser user = authRepository.getCurrentUser();
        String uid = user != null ? user.getUid() : null;
        bookingRepository.cancelReservation(reservation, uid, new BookingRepository.ActionCallback() {
            @Override
            public void onSuccess(String message) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), R.string.booking_cancelled, Toast.LENGTH_SHORT).show();
                }
            }

            @Override
            public void onError(String message) {
                if (isAdded()) {
                    Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (reservationsListener != null) {
            reservationsListener.remove();
            reservationsListener = null;
        }
        if (bookedRoomsListener != null) {
            bookedRoomsListener.remove();
            bookedRoomsListener = null;
        }
        binding = null;
    }
}
