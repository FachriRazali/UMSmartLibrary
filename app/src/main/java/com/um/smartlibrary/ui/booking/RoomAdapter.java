package com.um.smartlibrary.ui.booking;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.DiscussionRoom;
import com.um.smartlibrary.databinding.ItemRoomCardBinding;

import java.util.ArrayList;
import java.util.List;

public class RoomAdapter extends RecyclerView.Adapter<RoomAdapter.RoomViewHolder> {

    public interface OnReserveClickListener {
        void onReserve(DiscussionRoom room);
    }

    private final List<DiscussionRoom> rooms = new ArrayList<>();
    private final OnReserveClickListener listener;

    public RoomAdapter(OnReserveClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<DiscussionRoom> list) {
        rooms.clear();
        if (list != null) rooms.addAll(list);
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
        holder.bind(rooms.get(position), listener);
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

        void bind(DiscussionRoom room, OnReserveClickListener listener) {
            Context ctx = binding.getRoot().getContext();
            binding.tvRoomName.setText(room.getName());
            binding.tvRoomFloorTag.setText(ctx.getString(
                    R.string.room_capacity_format, room.getCapacity(), room.getFloorLabel()));
            binding.tvRoomAmenities.setText(room.getAmenities());
            binding.btnReserveRoom.setOnClickListener(v -> listener.onReserve(room));
        }
    }
}
