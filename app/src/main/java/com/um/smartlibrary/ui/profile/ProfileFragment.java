package com.um.smartlibrary.ui.profile;

import android.app.AlertDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.um.smartlibrary.R;
import com.um.smartlibrary.data.model.Student;
import com.um.smartlibrary.data.repository.AuthRepository;
import com.um.smartlibrary.data.repository.SeedDataHelper;
import com.um.smartlibrary.databinding.DialogEditProfileBinding;
import com.um.smartlibrary.databinding.FragmentProfileBinding;

public class ProfileFragment extends Fragment {

    private FragmentProfileBinding binding;
    private AuthRepository authRepository;
    private ListenerRegistration studentListener;
    private Student currentStudent;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository();

        updateEmailVerificationUi();
        authRepository.refreshAuthState(new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                if (isAdded()) updateEmailVerificationUi();
            }

            @Override
            public void onError(String message) {
                // Non-blocking refresh
            }
        });

        studentListener = authRepository.observeCurrentStudent(new AuthRepository.StudentCallback() {
            @Override
            public void onLoaded(Student student) {
                if (!isAdded()) return;
                currentStudent = student;
                bindStudent(student);
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
            }
        });

        binding.btnEditProfile.setOnClickListener(v -> showEditProfileDialog());
        binding.btnSeedDemo.setOnClickListener(v -> seedDemoData());
        binding.btnResendVerify.setOnClickListener(v -> resendVerificationEmail());
        binding.btnLogout.setOnClickListener(v -> {
            authRepository.signOut();
            NavHostFragment.findNavController(this).navigate(R.id.action_profile_to_login);
        });
    }

    private void updateEmailVerificationUi() {
        boolean verified = authRepository.isEmailVerified();
        binding.tvEmailVerifyPill.setText(getString(
                verified ? R.string.email_verified_badge : R.string.email_unverified_badge));
        binding.tvEmailVerifyPill.setTextColor(ContextCompat.getColor(requireContext(),
                verified ? R.color.status_low_text : R.color.status_moderate_text));
        binding.tvEmailVerifyPill.getBackground().setTint(ContextCompat.getColor(requireContext(),
                verified ? R.color.status_low_bg : R.color.status_moderate_bg));
        binding.btnResendVerify.setVisibility(verified ? View.GONE : View.VISIBLE);
    }

    private void resendVerificationEmail() {
        binding.btnResendVerify.setEnabled(false);
        authRepository.sendEmailVerification(new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) return;
                binding.btnResendVerify.setEnabled(true);
                Toast.makeText(requireContext(), R.string.msg_verify_email_sent, Toast.LENGTH_LONG).show();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                binding.btnResendVerify.setEnabled(true);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void bindStudent(Student student) {
        binding.tvStudentName.setText(student.getFullName());
        binding.tvMatricValue.setText(student.getUserId());
        binding.tvEmailValue.setText(student.getEmail());
        binding.tvFacultyValue.setText(student.getFaculty());
        binding.tvLevelValue.setText(student.getStudyLevel());

        String zone = student.getCurrentCheckInZone();
        String zoneName = student.getCurrentCheckInZoneName();
        if (zone != null && !zone.isEmpty()) {
            String display = zoneName != null && !zoneName.isEmpty() ? zoneName : zone;
            binding.tvCheckinPill.setText(getString(R.string.checkin_status_checked_in, display));
            binding.tvCheckinPill.setTextColor(ContextCompat.getColor(requireContext(), R.color.status_low_text));
            binding.tvCheckinPill.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.status_low_bg));
        } else {
            binding.tvCheckinPill.setText(getString(R.string.checkin_status_checked_out));
            binding.tvCheckinPill.setTextColor(ContextCompat.getColor(requireContext(), R.color.text_slate));
            binding.tvCheckinPill.getBackground().setTint(ContextCompat.getColor(requireContext(), R.color.divider_subtle));
        }
    }

    private void showEditProfileDialog() {
        if (currentStudent == null) return;
        DialogEditProfileBinding dialogBinding = DialogEditProfileBinding.inflate(getLayoutInflater());
        dialogBinding.etEditName.setText(currentStudent.getFullName());
        dialogBinding.etEditFaculty.setText(currentStudent.getFaculty());
        if (getString(R.string.level_postgraduate).equalsIgnoreCase(currentStudent.getStudyLevel())) {
            dialogBinding.rbPostgrad.setChecked(true);
        } else {
            dialogBinding.rbUndergrad.setChecked(true);
        }

        new AlertDialog.Builder(requireContext())
                .setTitle(R.string.btn_edit_profile)
                .setView(dialogBinding.getRoot())
                .setPositiveButton(android.R.string.ok, (dialog, which) -> {
                    String newName = dialogBinding.etEditName.getText() != null
                            ? dialogBinding.etEditName.getText().toString().trim() : "";
                    String newFaculty = dialogBinding.etEditFaculty.getText() != null
                            ? dialogBinding.etEditFaculty.getText().toString().trim() : "";
                    String newLevel = dialogBinding.rbPostgrad.isChecked()
                            ? getString(R.string.level_postgraduate)
                            : getString(R.string.level_undergraduate);

                    if (newName.isEmpty() || newFaculty.isEmpty()) {
                        Toast.makeText(requireContext(), R.string.error_field_required, Toast.LENGTH_SHORT).show();
                        return;
                    }
                    authRepository.updateProfile(newName, newFaculty, newLevel, new AuthRepository.AuthCallback() {
                        @Override
                        public void onSuccess() {
                            if (isAdded()) {
                                Toast.makeText(requireContext(), "Profile updated", Toast.LENGTH_SHORT).show();
                            }
                        }

                        @Override
                        public void onError(String message) {
                            if (isAdded()) {
                                Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show();
                            }
                        }
                    });
                })
                .setNegativeButton(android.R.string.cancel, null)
                .show();
    }

    private void seedDemoData() {
        binding.btnSeedDemo.setEnabled(false);
        SeedDataHelper.seedFirestore(FirebaseFirestore.getInstance(), (success, message) -> {
            if (!isAdded()) return;
            binding.btnSeedDemo.setEnabled(true);
            Toast.makeText(requireContext(),
                    success ? getString(R.string.seed_success) : message,
                    Toast.LENGTH_LONG).show();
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
