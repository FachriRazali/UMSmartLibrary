package com.um.smartlibrary.ui.ai;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.um.smartlibrary.data.model.ZoneRecommendation;
import com.um.smartlibrary.databinding.ItemRecommendationCardBinding;

import java.util.ArrayList;
import java.util.List;

public class RecommendationAdapter extends RecyclerView.Adapter<RecommendationAdapter.RecViewHolder> {

    private final List<ZoneRecommendation> items = new ArrayList<>();

    public void submitList(List<ZoneRecommendation> recommendations) {
        items.clear();
        if (recommendations != null) {
            items.addAll(recommendations);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public RecViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemRecommendationCardBinding binding = ItemRecommendationCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new RecViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull RecViewHolder holder, int position) {
        holder.bind(items.get(position), position + 1);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    static class RecViewHolder extends RecyclerView.ViewHolder {
        private final ItemRecommendationCardBinding binding;

        RecViewHolder(ItemRecommendationCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(ZoneRecommendation rec, int rank) {
            binding.tvRankBadge.setText(binding.getRoot().getContext()
                    .getString(com.um.smartlibrary.R.string.ai_rank_format, rank));
            binding.tvRecZoneName.setText(rec.getZone().getName() + " • " + rec.getZone().getFloorLabel());
            binding.tvRecSeats.setText(rec.getZone().getAvailableSeats() + " seats free");
            binding.tvRecReason.setText(rec.getReason());
        }
    }
}
