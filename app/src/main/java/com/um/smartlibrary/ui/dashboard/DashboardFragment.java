package com.um.smartlibrary.ui.dashboard;

import android.content.res.ColorStateList;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.repository.ZoneRepository;
import com.um.smartlibrary.databinding.FragmentDashboardBinding;
import com.um.smartlibrary.utils.OccupancyUtils;

import java.util.ArrayList;
import java.util.List;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private ZoneRepository zoneRepository;
    private ZoneAdapter zoneAdapter;
    private ListenerRegistration zonesListener;
    private List<StudyZone> allZones = new ArrayList<>();
    private int selectedFloor = 0; // 0 = All, 1/2/3 = Level

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        zoneRepository = new ZoneRepository();
        zoneAdapter = new ZoneAdapter();

        binding.rvZones.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvZones.setAdapter(zoneAdapter);

        binding.cgFloorFilters.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            int id = checkedIds.get(0);
            if (id == R.id.chip_level1) selectedFloor = 1;
            else if (id == R.id.chip_level2) selectedFloor = 2;
            else if (id == R.id.chip_level3) selectedFloor = 3;
            else selectedFloor = 0;
            applyFilter();
        });

        zonesListener = zoneRepository.observeZones(new ZoneRepository.ZonesListener() {
            @Override
            public void onZonesUpdated(List<StudyZone> zones, boolean isFromFallback) {
                if (!isAdded()) return;
                allZones = zones;
                binding.tvFallbackNotice.setVisibility(isFromFallback ? View.VISIBLE : View.GONE);
                updateOverallCard(zones);
                applyFilter();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                binding.tvFallbackNotice.setVisibility(View.VISIBLE);
            }
        });
    }

    private void updateOverallCard(List<StudyZone> zones) {
        int totalOccupied = 0;
        int totalCapacity = 0;
        for (StudyZone z : zones) {
            totalOccupied += z.getOccupiedSeats();
            totalCapacity += z.getTotalSeats();
        }
        int pct = OccupancyUtils.calculatePercentage(totalOccupied, totalCapacity);
        OccupancyUtils.Status status = OccupancyUtils.getStatus(pct);
        int textColor = ContextCompat.getColor(requireContext(), OccupancyUtils.getStatusTextColorRes(status));

        binding.tvOverallPercent.setText(pct + "%");
        binding.tvOverallSeats.setText(getString(R.string.seats_format, totalOccupied, totalCapacity));
        binding.pbOverall.setProgress(pct);
        binding.pbOverall.setProgressTintList(ColorStateList.valueOf(textColor));
    }

    private void applyFilter() {
        List<StudyZone> filtered = new ArrayList<>();
        for (StudyZone z : allZones) {
            if (selectedFloor == 0 || z.getFloorLevel() == selectedFloor) {
                filtered.add(z);
            }
        }
        zoneAdapter.submitList(filtered);
        binding.tvEmptyZones.setVisibility(filtered.isEmpty() ? View.VISIBLE : View.GONE);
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
