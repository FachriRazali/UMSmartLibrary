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
import com.um.smartlibrary.databinding.FragmentForgotPasswordBinding;
import com.um.smartlibrary.utils.ValidationUtils;

public class ForgotPasswordFragment extends Fragment {

    private FragmentForgotPasswordBinding binding;
    private AuthRepository authRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentForgotPasswordBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        authRepository = new AuthRepository();

        binding.btnSendReset.setOnClickListener(v -> sendReset());
    }

    private void sendReset() {
        binding.tilEmail.setError(null);
        String email = binding.etEmail.getText() != null ? binding.etEmail.getText().toString().trim() : "";

        if (!ValidationUtils.isValidUmStudentEmail(email)) {
            binding.tilEmail.setError(getString(R.string.error_email_domain));
            return;
        }

        binding.progressLoading.setVisibility(View.VISIBLE);
        binding.btnSendReset.setEnabled(false);

        authRepository.sendPasswordReset(email, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                if (!isAdded()) return;
                binding.progressLoading.setVisibility(View.GONE);
                binding.btnSendReset.setEnabled(true);
                Toast.makeText(requireContext(), R.string.msg_reset_sent, Toast.LENGTH_LONG).show();
                NavHostFragment.findNavController(ForgotPasswordFragment.this).navigateUp();
            }

            @Override
            public void onError(String message) {
                if (!isAdded()) return;
                binding.progressLoading.setVisibility(View.GONE);
                binding.btnSendReset.setEnabled(true);
                Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
