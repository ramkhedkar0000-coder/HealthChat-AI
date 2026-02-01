package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.service.AuthService;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;

/**
 * Forgot Password Fragment - Password reset screen
 */
public class ForgotPasswordFragment extends Fragment {
    
    private TextInputEditText etEmail;
    private TextInputLayout tilEmail;
    private MaterialButton btnSubmit;
    private ImageButton btnBack;
    private AuthService authService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_forgot_password, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize AuthService
        authService = new AuthService(requireContext());
        
        // Initialize views
        etEmail = view.findViewById(R.id.etEmail);
        tilEmail = view.findViewById(R.id.tilEmail);
        btnSubmit = view.findViewById(R.id.btnSubmit);
        btnBack = view.findViewById(R.id.btnBack);
        
        // Set up listeners with haptic feedback
        btnSubmit.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handlePasswordReset();
        });
        btnBack.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            navigateBack();
        });
    }
    
    private void handlePasswordReset() {
        // Clear previous errors
        tilEmail.setError(null);
        
        String email = etEmail.getText().toString().trim();
        
        // Validate input
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError("Email is required");
            HapticFeedbackHelper.performError(etEmail);
            return;
        }
        
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError("Please enter a valid email");
            HapticFeedbackHelper.performError(etEmail);
            return;
        }
        
        // Disable button during request
        btnSubmit.setEnabled(false);
        
        // Request password reset with Supabase
        authService.resetPassword(email, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseUser user) {
                HapticFeedbackHelper.performSuccess(requireView());
                Toast.makeText(requireContext(), "Password reset email sent! Check your inbox.", Toast.LENGTH_LONG).show();
                
                // Navigate back to login after showing success message
                androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_forgotPasswordFragment_to_loginFragment);
            }
            
            @Override
            public void onError(String error) {
                btnSubmit.setEnabled(true);
                tilEmail.setError(error);
                HapticFeedbackHelper.performError(btnSubmit);
                Toast.makeText(requireContext(), "Failed to send reset email: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void navigateBack() {
        androidx.navigation.Navigation.findNavController(requireView()).popBackStack();
    }
}
