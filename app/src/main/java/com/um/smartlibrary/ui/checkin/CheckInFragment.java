package com.um.smartlibrary.ui.checkin;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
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
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.CheckInLog;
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
    private CheckInLogAdapter logAdapter;
    private ListenerRegistration studentListener;
    private ListenerRegistration logsListener;
    private String observingLogsForUserId;
    private Student currentStudent;

    private final ActivityResultLauncher<String> cameraPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) {
                    launchScanner();
                } else if (isAdded()) {
                    if (!shouldShowRequestPermissionRationale(Manifest.permission.CAMERA)) {
                        showOpenSettingsDialog();
                    } else {
                        Toast.makeText(requireContext(), R.string.camera_permission_rationale, Toast.LENGTH_LONG).show();
                    }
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
        logAdapter = new CheckInLogAdapter();

        binding.rvCheckinLogs.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvCheckinLogs.setAdapter(logAdapter);

        studentListener = authRepository.observeCurrentStudent(new AuthRepository.StudentCallback() {
            @Override
            public void onLoaded(Student student) {
                if (!isAdded()) return;
                currentStudent = student;
                bindStudentPass(student);
                subscribeToLogs(student.getUserId());
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnCheckOut.setOnClickListener(v -> {
            if (currentStudent != null && currentStudent.getCurrentCheckInZone() != null) {
                performZoneToggle(currentStudent.getCurrentCheckInZone());
            }
        });
        binding.btnScanQr.setOnClickListener(v -> checkPermissionAndScan());
        binding.btnSimulateScan.setOnClickListener(v -> showSimulateScanDialog());
    }

    private void subscribeToLogs(String userId) {
        if (userId == null || userId.equals(observingLogsForUserId)) {
            return;
        }
        if (logsListener != null) {
            logsListener.remove();
            logsListener = null;
        }
        observingLogsForUserId = userId;
        logsListener = checkInRepository.observeUserCheckInLogs(userId, new CheckInRepository.LogsListener() {
            @Override
            public void onLogsUpdated(List<CheckInLog> logs) {
                if (!isAdded()) return;
                boolean hasLogs = logs != null && !logs.isEmpty();
                binding.tvHistoryEmpty.setText(getString(R.string.checkin_history_empty));
                binding.tvHistoryEmpty.setVisibility(hasLogs ? View.GONE : View.VISIBLE);
                binding.rvCheckinLogs.setVisibility(hasLogs ? View.VISIBLE : View.GONE);
                logAdapter.submitList(logs);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                binding.tvHistoryEmpty.setText(getString(R.string.checkin_history_error,
                        message != null ? message : "Unknown error"));
                binding.tvHistoryEmpty.setVisibility(View.VISIBLE);
                binding.rvCheckinLogs.setVisibility(View.GONE);
            }
        });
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
            binding.btnCheckOut.setText(getString(R.string.btn_check_out_format, display));
            binding.btnCheckOut.setVisibility(View.VISIBLE);
        } else {
            binding.tvCheckinStatus.setText(getString(R.string.checkin_status_checked_out));
            binding.tvCheckinStatus.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_slate));
            binding.tvCheckinStatus.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.divider_subtle));
            binding.btnCheckOut.setVisibility(View.GONE);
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

    private void showOpenSettingsDialog() {
        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.camera_permission_settings_title)
                .setMessage(R.string.camera_permission_settings_msg)
                .setPositiveButton(R.string.btn_open_settings, (dialog, which) -> {
                    Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
                    intent.setData(Uri.fromParts("package", requireContext().getPackageName(), null));
                    startActivity(intent);
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void launchScanner() {
        Intent intent = new Intent(requireContext(), QrScannerActivity.class);
        scannerLauncher.launch(intent);
    }

    private void showSimulateScanDialog() {
        List<StudyZone> zones = SeedDataHelper.getDefaultZones();
        String[] labels = new String[zones.size()];
        String currentZone = currentStudent != null ? currentStudent.getCurrentCheckInZone() : null;
        for (int i = 0; i < zones.size(); i++) {
            StudyZone z = zones.get(i);
            String base = z.getName() + " (" + z.getFloorLabel() + ")";
            labels[i] = z.getZoneId().equals(currentZone)
                    ? base + " " + getString(R.string.simulate_checked_in_suffix)
                    : base;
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
        binding.btnCheckOut.setEnabled(false);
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
                        binding.btnCheckOut.setEnabled(true);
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
                        binding.btnCheckOut.setEnabled(true);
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
        if (logsListener != null) {
            logsListener.remove();
            logsListener = null;
        }
        observingLogsForUserId = null;
        binding = null;
    }
}
