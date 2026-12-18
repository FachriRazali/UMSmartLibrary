package com.um.smartlibrary.ui.auth;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.fragment.NavHostFragment;

import com.um.smartlibrary.R;
import com.um.smartlibrary.data.repository.AuthRepository;
import com.um.smartlibrary.databinding.FragmentRegisterBinding;
import com.um.smartlibrary.utils.ValidationUtils;

public class RegisterFragment extends Fragment {

    private FragmentRegisterBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentRegisterBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository();

        binding.btnRegister.setOnClickListener(v -> attemptRegister());
        binding.tvGoLogin.setOnClickListener(v ->
                NavHostFragment.findNavController(this).navigateUp());
    }

    private void attemptRegister() {
        binding.tilFullName.setError(null);
        binding.tilMatricId.setError(null);
        binding.tilEmail.setError(null);
        binding.tilFaculty.setError(null);
        binding.tilPassword.setError(null);

        String fullName = getText(binding.etFullName);
        String matricId = getText(binding.etMatricId);
        String email = getText(binding.etEmail);
        String faculty = getText(binding.etFaculty);
        String password = binding.etPassword.getText() != null ? binding.etPassword.getText().toString() : "";
        String studyLevel = binding.chipPostgrad.isChecked()
                ? getString(R.string.level_postgraduate)
                : getString(R.string.level_undergraduate);

        if (!ValidationUtils.isNonEmpty(fullName)) {
            binding.tilFullName.setError(getString(R.string.error_field_required));
            return;
        }
        if (!ValidationUtils.isNonEmpty(matricId)) {
            binding.tilMatricId.setError(getString(R.string.error_field_required));
            return;
        }
        if (!ValidationUtils.isValidUmStudentEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_email_domain));
            return;
        }
        if (!ValidationUtils.isNonEmpty(faculty)) {
            binding.tilFaculty.setError(getString(R.string.error_field_required));
            return;
        }
        if (!ValidationUtils.isValidPassword(password)) {
            binding.tilPassword.setError(getString(R.string.error_password_short));
            return;
        }

        setLoading(true);
        authRepository.register(fullName, matricId, email, faculty, studyLevel, password,
                new AuthRepository.AuthCallback() {
                    @Override
                    public void onSuccess() {
                        if (!isAdded()) return;
                        setLoading(false);
                        NavHostFragment.findNavController(RegisterFragment.this)
                                .navigate(R.id.action_register_to_dashboard);
                    }

                    @Override
                    public void onError(String message) {
                        if (!isAdded()) return;
                        setLoading(false);
                        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
                    }
                });
    }

    private String getText(com.google.android.material.textfield.TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }

    private void setLoading(boolean loading) {
        binding.progressLoading.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.btnRegister.setEnabled(!loading);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
