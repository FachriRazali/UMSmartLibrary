package com.um.smartlibrary.ui.booking;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.data.model.Reservation;
import com.um.smartlibrary.databinding.ItemReservationCardBinding;
import com.um.smartlibrary.utils.BookingUtils;

import java.util.ArrayList;
import java.util.List;

public class ReservationAdapter extends RecyclerView.Adapter<ReservationAdapter.ResViewHolder> {

    public interface OnCancelClickListener {
        void onCancel(Reservation reservation);
    }

    private final List<Reservation> items = new ArrayList<>();
    private final OnCancelClickListener listener;

    public ReservationAdapter(OnCancelClickListener listener) {
        this.listener = listener;
    }

    public void submitList(List<Reservation> list) {
        items.clear();
        if (list != null) items.addAll(list);
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ResViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemReservationCardBinding binding = ItemReservationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ResViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ResViewHolder holder, int position) {
        holder.bind(items.get(position), listener);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ResViewHolder extends RecyclerView.ViewHolder {
        private final ItemReservationCardBinding binding;

        ResViewHolder(ItemReservationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Reservation res, OnCancelClickListener listener) {
            binding.tvResRoomName.setText(res.getRoomName());
            String range = BookingUtils.formatHourRange(res.getStartHour(), res.getEndHour());
            binding.tvResDatetime.setText(res.getDate() + " • " + range);
            binding.btnCancelRes.setOnClickListener(v -> listener.onCancel(res));
        }
    }
}
