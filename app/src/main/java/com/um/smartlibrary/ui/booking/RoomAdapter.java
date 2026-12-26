package com.um.smartlibrary.ui.booking;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.DiscussionRoom;
import com.um.smartlibrary.databinding.ItemRoomCardBinding;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnReserveClickListener {
        void onReserve(DiscussionRoom room);
    }

    private final List<DiscussionRoom> rooms = new ArrayList<>();
    private final Set<String> bookedRoomIds = new HashSet<>();
    private final OnReserveClickListener listener;

    public RoomAdapter(OnReserveClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<DiscussionRoom> list) {
        rooms.clear();
        if (list != null) rooms.addAll(list);
        notifyDataSetChanged();
    }

    public void setBookedRoomIds(Set<String> booked) {
        bookedRoomIds.clear();
        if (booked != null) bookedRoomIds.addAll(booked);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RoomViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRoomCardBinding binding = ItemRoomCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RoomViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RoomViewHolder holder, int position) {
        DiscussionRoom room = rooms.get(position);
        boolean isBooked = bookedRoomIds.contains(room.getRoomId());
        holder.bind(room, isBooked, listener);
    }

    @Override
    public int getItemCount() {
        return rooms.size();
    }

    static class RoomViewHolder extends RecyclerView.ViewHolder {
        private final ItemRoomCardBinding binding;

        RoomViewHolder(ItemRoomCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(DiscussionRoom room, boolean isBooked, OnReserveClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvRoomName.setText(room.getName());
            binding.tvRoomAmenities.setText(room.getAmenities());

            if (isBooked) {
                binding.tvRoomFloorTag.setText(ctx.getString(R.string.room_status_booked));
                binding.tvRoomFloorTag.setTextColor(ContextCompat.getColor(ctx, R.color.status_moderate_text));
                binding.tvRoomFloorTag.getBackground().setTint(ContextCompat.getColor(ctx, R.color.status_moderate_bg));

                binding.btnReserveRoom.setEnabled(false);
                binding.btnReserveRoom.setText(ctx.getString(R.string.btn_room_booked));
                binding.btnReserveRoom.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.status_moderate_bg)));
                binding.btnReserveRoom.setTextColor(ContextCompat.getColor(ctx, R.color.status_moderate_text));
                binding.btnReserveRoom.setOnClickListener(null);
            } else {
                binding.tvRoomFloorTag.setText(ctx.getString(
                        R.string.room_capacity_format, room.getCapacity(), room.getFloorLabel()));
                binding.tvRoomFloorTag.setTextColor(ContextCompat.getColor(ctx, R.color.status_low_text));
                binding.tvRoomFloorTag.getBackground().setTint(ContextCompat.getColor(ctx, R.color.status_low_bg));

                binding.btnReserveRoom.setEnabled(true);
                binding.btnReserveRoom.setText(ctx.getString(R.string.btn_confirm_booking));
                binding.btnReserveRoom.setBackgroundTintList(
                        ColorStateList.valueOf(ContextCompat.getColor(ctx, R.color.primary_forest)));
                binding.btnReserveRoom.setTextColor(ContextCompat.getColor(ctx, R.color.white));
                binding.btnReserveRoom.setOnClickListener(v -> listener.onReserve(room));
            }
        }
    }
}
