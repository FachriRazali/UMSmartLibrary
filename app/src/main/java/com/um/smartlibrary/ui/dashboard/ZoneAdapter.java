package com.um.smartlibrary.ui.dashboard;

import android.content.Context;
import android.content.res.ColorStateList;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.databinding.ItemZoneCardBinding;
import com.um.smartlibrary.utils.OccupancyUtils;

import java.util.ArrayList;
import java.util.List;

public class ZoneAdapter extends RecyclerView.Adapter<ZoneAdapter.ZoneViewHolder> {

    private final List<StudyZone> items = new ArrayList<>();

    public void submitList(List<StudyZone> zones) {
        items.clear();
        if (zones != null) {
            items.addAll(zones);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ZoneViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemZoneCardBinding binding = ItemZoneCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new ZoneViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ZoneViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class ZoneViewHolder extends RecyclerView.ViewHolder {
        private final ItemZoneCardBinding binding;

        ZoneViewHolder(ItemZoneCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(StudyZone zone) {
            Context ctx = binding.getRoot().getContext();
            int pct = OccupancyUtils.calculatePercentage(zone.getOccupiedSeats(), zone.getTotalSeats());
            OccupancyUtils.Status status = OccupancyUtils.getStatus(pct);

            binding.tvZoneName.setText(zone.getName());
            binding.tvZoneMeta.setText(zone.getFloorLabel() + " • " + zone.getNoiseLevel());
            binding.tvSeatCount.setText(ctx.getString(R.string.seats_format,
                    zone.getOccupiedSeats(), zone.getTotalSeats()));
            binding.tvZonePower.setText(zone.isHasPowerOutlets() ? "Power outlets" : "No outlets");

            binding.pbZoneOccupancy.setProgress(pct);
            int textColor = ContextCompat.getColor(ctx, OccupancyUtils.getStatusTextColorRes(status));
            int bgColor = ContextCompat.getColor(ctx, OccupancyUtils.getStatusBgColorRes(status));

            binding.pbZoneOccupancy.setProgressTintList(ColorStateList.valueOf(textColor));
            binding.tvStatusPill.setTextColor(textColor);
            binding.tvStatusPill.getBackground().setTint(bgColor);

            switch (status) {
                case LOW:
                    binding.tvStatusPill.setText(ctx.getString(R.string.status_low, pct));
                    break;
                case MODERATE:
                    binding.tvStatusPill.setText(ctx.getString(R.string.status_moderate, pct));
                    break;
                case HIGH:
                    binding.tvStatusPill.setText(ctx.getString(R.string.status_high, pct));
                    break;
            }
        }
    }
}
