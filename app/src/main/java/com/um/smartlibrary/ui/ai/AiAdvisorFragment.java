package com.um.smartlibrary.ui.ai;

import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.ai.GeminiAiRecommender;
import com.um.smartlibrary.ai.PeakHourForecaster;
import com.um.smartlibrary.ai.StudySpaceRecommender;
import com.um.smartlibrary.data.model.HourlyForecast;
import com.um.smartlibrary.data.model.StudyPreferences;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.repository.SeedDataHelper;
import com.um.smartlibrary.data.repository.ZoneRepository;
import com.um.smartlibrary.databinding.FragmentAiAdvisorBinding;
import com.um.smartlibrary.utils.OccupancyUtils;

import java.util.Calendar;
import java.util.List;

public class AiAdvisorFragment extends Fragment {

    private FragmentAiAdvisorBinding binding;
    private ZoneRepository zoneRepository;
    private ListenerRegistration zonesListener;
    private StudySpaceRecommender recommender;
    private RecommendationAdapter adapter;
    private List<StudyZone> latestZones = SeedDataHelper.getDefaultZones();
    private boolean showWeekendForecast = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAiAdvisorBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        zoneRepository = new ZoneRepository();
        recommender = new GeminiAiRecommender();
        adapter = new RecommendationAdapter();

        binding.rvRecommendations.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvRecommendations.setAdapter(adapter);

        binding.tvAiEngineBadge.setText(GeminiAiRecommender.isGeminiConfigured()
                ? getString(R.string.ai_mode_gemini)
                : getString(R.string.ai_mode_local));

        showWeekendForecast = PeakHourForecaster.isTodayWeekend();
        if (showWeekendForecast) {
            binding.chipWeekend.setChecked(true);
        } else {
            binding.chipWeekday.setChecked(true);
        }
        binding.cgForecastDay.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            showWeekendForecast = checkedIds.get(0) == R.id.chip_weekend;
            renderPeakHourForecast();
        });

        renderPeakHourForecast();

        zonesListener = zoneRepository.observeZones(new ZoneRepository.ZonesListener() {
            @Override
            public void onZonesUpdated(List<StudyZone> zones, boolean isFromFallback) {
                if (!isAdded()) return;
                latestZones = zones;
                renderPeakHourForecast();
            }

            @Override
            public void onError(String message) {
                // Keep default fallback zones
            }
        });

        binding.btnRecommend.setOnClickListener(v -> runRecommendation());
        runRecommendation();
    }

    private int computeCurrentOccupancyPercent() {
        int occ = 0;
        int total = 0;
        for (StudyZone z : latestZones) {
            occ += z.getOccupiedSeats();
            total += z.getTotalSeats();
        }
        return total > 0 ? OccupancyUtils.calculatePercentage(occ, total) : -1;
    }

    private void renderPeakHourForecast() {
        int currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
        int livePct = showWeekendForecast == PeakHourForecaster.isTodayWeekend()
                ? computeCurrentOccupancyPercent()
                : -1;
        List<HourlyForecast> forecasts = PeakHourForecaster.getForecast(
                showWeekendForecast, currentHour, livePct);

        binding.tvQuietestWindow.setText(getString(
                R.string.ai_quietest_window,
                PeakHourForecaster.getQuietestWindowSummary(forecasts)
        ));

        binding.llForecastBars.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        int maxBarHeightPx = (int) (78 * density);
        int barWidthPx = (int) (18 * density);
        int marginPx = (int) (6 * density);

        for (HourlyForecast f : forecasts) {
            LinearLayout col = new LinearLayout(requireContext());
            col.setOrientation(LinearLayout.VERTICAL);
            col.setGravity(Gravity.CENTER_HORIZONTAL | Gravity.BOTTOM);
            LinearLayout.LayoutParams colParams = new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.MATCH_PARENT);
            colParams.setMargins(marginPx, 0, marginPx, 0);
            col.setLayoutParams(colParams);

            View bar = new View(requireContext());
            int barHeight = Math.max((int) (8 * density), (int) (maxBarHeightPx * (f.getPredictedPercent() / 100f)));
            LinearLayout.LayoutParams barParams = new LinearLayout.LayoutParams(barWidthPx, barHeight);
            bar.setLayoutParams(barParams);
            bar.setContentDescription(f.getLabel() + ": " + f.getPredictedPercent() + "%");

            GradientDrawable bg = new GradientDrawable();
            bg.setCornerRadius(6 * density);
            int colorRes = f.isQuietestWindow()
                    ? R.color.primary_forest
                    : (f.getPredictedPercent() > 80 ? R.color.status_high_text : R.color.secondary_sage);
            bg.setColor(ContextCompat.getColor(requireContext(), colorRes));
            bar.setBackground(bg);

            TextView label = new TextView(requireContext());
            label.setText(f.getLabel());
            label.setTextSize(10f);
            label.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_slate));
            label.setPadding(0, (int) (4 * density), 0, 0);

            col.addView(bar);
            col.addView(label);
            binding.llForecastBars.addView(col);
        }
    }

    private void runRecommendation() {
        String noise = "Quiet";
        int noiseId = binding.cgNoise.getCheckedChipId();
        if (noiseId == R.id.chip_noise_moderate) noise = "Moderate";
        else if (noiseId == R.id.chip_noise_group) noise = "Group";

        int groupSize = 1;
        int groupId = binding.cgGroupSize.getCheckedChipId();
        if (groupId == R.id.chip_small) groupSize = 3;
        else if (groupId == R.id.chip_large) groupSize = 6;

        int floor = 0;
        int floorId = binding.cgFloorPref.getCheckedChipId();
        if (floorId == R.id.chip_floor_1) floor = 1;
        else if (floorId == R.id.chip_floor_2) floor = 2;
        else if (floorId == R.id.chip_floor_3) floor = 3;

        boolean power = binding.chipPowerOutlet.isChecked();
        StudyPreferences prefs = new StudyPreferences(noise, power, groupSize, floor);

        recommender.recommend(latestZones, prefs, (recommendations, usedCloudAi) -> {
            if (!isAdded()) return;
            adapter.submitList(recommendations);
            if (usedCloudAi) {
                binding.tvAiEngineBadge.setText(R.string.ai_mode_gemini);
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (zonesListener != null) {
            zonesListener.remove();
            zonesListener = null;
        }
        binding = null;
    }
}
