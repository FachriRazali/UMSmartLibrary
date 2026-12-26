package com.um.smartlibrary.ui.checkin;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.CheckInLog;
import com.um.smartlibrary.databinding.ItemCheckinLogBinding;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class CheckInLogAdapter extends RecyclerView.Adapter<CheckInLogAdapter.LogViewHolder> {

    private final List<CheckInLog> items = new ArrayList<>();
    private final SimpleDateFormat timeFormat = new SimpleDateFormat("dd MMM • hh:mm a", Locale.US);

    public void submitList(List<CheckInLog> logs) {
        items.clear();
        if (logs != null) {
            items.addAll(logs);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public LogViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCheckinLogBinding binding = ItemCheckinLogBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new LogViewHolder(binding, timeFormat);
    }

    @Override
    public void onBindViewHolder(@NonNull LogViewHolder holder, int position) {
        holder.bind(items.get(position));
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class LogViewHolder extends RecyclerView.ViewHolder {
        private final ItemCheckinLogBinding binding;
        private final SimpleDateFormat timeFormat;

        LogViewHolder(ItemCheckinLogBinding binding, SimpleDateFormat timeFormat) {
            super(binding.getRoot());
            this.binding = binding;
            this.timeFormat = timeFormat;
        }

        void bind(CheckInLog log) {
            Context ctx = binding.getRoot().getContext();
            String zone = log.getZoneName() != null && !log.getZoneName().isEmpty()
                    ? log.getZoneName()
                    : log.getZoneId();
            binding.tvLogZone.setText(zone);
            binding.tvLogTime.setText(timeFormat.format(new Date(log.getTimestamp())));

            boolean isCheckIn = "CHECK_IN".equals(log.getAction());
            binding.tvLogAction.setText(ctx.getString(
                    isCheckIn ? R.string.log_action_in : R.string.log_action_out));
            binding.tvLogAction.setTextColor(ContextCompat.getColor(
                    ctx, isCheckIn ? R.color.status_low_text : R.color.text_slate));
            binding.tvLogAction.getBackground().setTint(ContextCompat.getColor(
                    ctx, isCheckIn ? R.color.status_low_bg : R.color.divider_subtle));
        }
    }
}
