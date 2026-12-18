package com.um.smartlibrary.ui.checkin;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.Student;
import com.um.smartlibrary.data.model.StudyZone;
import com.um.smartlibrary.data.repository.AuthRepository;
import com.um.smartlibrary.data.repository.CheckInRepository;
import com.um.smartlibrary.data.repository.SeedDataHelper;
import com.um.smartlibrary.databinding.FragmentCheckinBinding;
import com.um.smartlibrary.utils.QrCodeUtils;

import java.util.List;

public class CheckInFragment extends Fragment {

    private FragmentCheckinBinding binding;
    private AuthRepository authRepository;
    private CheckInRepository checkInRepository;
    private ListenerRegistration studentListener;
    private Student currentStudent;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchScanner();
                } else if (isAdded()) {
                    Toast.makeText(requireContext(), R.string.camera_permission_rationale, Toast.LENGTH_LONG).show();
                }
            });

    private final ActivityResultLauncher<Intent> scannerLauncher =
            registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
                if (result.getResultCode() == Activity.RESULT_OK && result.getData() != null) {
                    String rawQr = result.getData().getStringExtra(QrScannerActivity.EXTRA_QR_RESULT);
                    String zoneId = QrCodeUtils.parseZoneIdFromQr(rawQr);
                    if (zoneId != null) {
                        performZoneToggle(zoneId);
                    } else if (isAdded()) {
                        Toast.makeText(requireContext(), "Invalid library zone QR code.", Toast.LENGTH_SHORT).show();
                    }
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentCheckinBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository();
        checkInRepository = new CheckInRepository();

        studentListener = authRepository.observeCurrentStudent(new AuthRepository.StudentCallback() {
            @Override
            public void onLoaded(Student student) {
                if (!isAdded()) return;
                currentStudent = student;
                bindStudentPass(student);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnScanQr.setOnClickListener(v -> checkPermissionAndScan());
        binding.btnSimulateScan.setOnClickListener(v -> showSimulateScanDialog());
    }

    private void bindStudentPass(Student student) {
        binding.tvPassStudentName.setText(student.getFullName());
        binding.tvPassMatric.setText(student.getUserId());

        Bitmap qrBitmap = QrCodeUtils.generateQrBitmap(student.getUserId(), 512);
        if (qrBitmap != null) {
            binding.ivQrCode.setImageBitmap(qrBitmap);
        }

        String zone = student.getCurrentCheckInZone();
        String zoneName = student.getCurrentCheckInZoneName();
        if (zone != null && !zone.isEmpty()) {
            String display = zoneName != null && !zoneName.isEmpty() ? zoneName : zone;
            binding.tvCheckinStatus.setText(getString(R.string.checkin_status_checked_in, display));
            binding.tvCheckinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_low_text));
            binding.tvCheckinStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.status_low_bg));
        } else {
            binding.tvCheckinStatus.setText(getString(R.string.checkin_status_checked_out));
            binding.tvCheckinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_slate));
            binding.tvCheckinStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.divider_subtle));
        }
    }

    private void checkPermissionAndScan() {
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
                == PackageManager.PERMISSION_GRANTED) {
            launchScanner();
        } else {
            cameraPermissionLauncher.launch(Manifest.permission.CAMERA);
        }
    }

    private void launchScanner() {
        Intent intent = new Intent(requireContext(), QrScannerActivity.class);
        scannerLauncher.launch(intent);
    }

    private void showSimulateScanDialog() {
        List<StudyZone> zones = SeedDataHelper.getDefaultZones();
        String[] labels = new String[zones.size()];
        for (int i = 0; i < zones.size(); i++) {
            labels[i] = zones.get(i).getName() + " (" + zones.get(i).getFloorLabel() + ")";
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.simulate_dialog_title)
                .setItems(labels, (dialog, which) -> performZoneToggle(zones.get(which).getZoneId()))
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void performZoneToggle(String zoneId) {
        if (currentStudent == null) {
            Toast.makeText(requireContext(), "Loading student profile...", Toast.LENGTH_SHORT).show();
            return;
        }
        binding.progressCheckin.setVisibility(View.VISIBLE);
        binding.btnScanQr.setEnabled(false);
        binding.btnSimulateScan.setEnabled(false);

        checkInRepository.toggleZoneCheckIn(
                currentStudent.getUid(),
                currentStudent.getUserId(),
                zoneId,
                new CheckInRepository.CheckInCallback() {
                    @Override
                    public void onResult(boolean checkedIn, String zoneName) {
                        if (!isAdded()) return;
                        binding.progressCheckin.setVisibility(View.GONE);
                        binding.btnScanQr.setEnabled(true);
                        binding.btnSimulateScan.setEnabled(true);
                        String msg = checkedIn
                                ? "Checked in to " + zoneName
                                : "Checked out from " + zoneName;
                        Toast.makeText(requireContext(), msg, Toast.LENGTH_LONG).show();
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded()) return;
                        binding.progressCheckin.setVisibility(View.GONE);
                        binding.btnScanQr.setEnabled(true);
                        binding.btnSimulateScan.setEnabled(true);
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (studentListener != null) {
            studentListener.remove();
            studentListener = null;
        }
        binding = null;
    }
}
