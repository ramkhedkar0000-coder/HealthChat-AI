package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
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
 * Signup Fragment - User registration screen
 */
public class SignupFragment extends Fragment {
    
    private TextInputEditText etEmail, etPassword, etConfirmPassword;
    private TextInputLayout tilEmail, tilPassword, tilConfirmPassword;
    private MaterialButton btnSignUp, btnGoogleSignUp;
    private TextView tvLogin;
    private AuthService authService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_signup, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize AuthService
        authService = new AuthService(requireContext());
        
        // Initialize views
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        etConfirmPassword = view.findViewById(R.id.etConfirmPassword);
        tilEmail = view.findViewById(R.id.tilEmail);
        tilPassword = view.findViewById(R.id.tilPassword);
        tilConfirmPassword = view.findViewById(R.id.tilConfirmPassword);
        btnSignUp = view.findViewById(R.id.btnSignUp);
        btnGoogleSignUp = view.findViewById(R.id.btnGoogleSignUp);
        tvLogin = view.findViewById(R.id.tvLogin);
        
        // Set up listeners with haptic feedback
        btnSignUp.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handleSignUp();
        });
        btnGoogleSignUp.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handleGoogleSignUp();
        });
        tvLogin.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            navigateToLogin();
        });
    }
    
    private void handleSignUp() {
        // Clear previous errors
        tilEmail.setError(null);
        tilPassword.setError(null);
        tilConfirmPassword.setError(null);
        
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        String confirmPassword = etConfirmPassword.getText().toString();
        
        // Validate inputs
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
        
        if (TextUtils.isEmpty(password)) {
            tilPassword.setError("Password is required");
            HapticFeedbackHelper.performError(etPassword);
            return;
        }
        
        if (password.length() < 6) {
            tilPassword.setError("Password must be at least 6 characters");
            HapticFeedbackHelper.performError(etPassword);
            return;
        }
        
        if (TextUtils.isEmpty(confirmPassword)) {
            tilConfirmPassword.setError("Please confirm your password");
            HapticFeedbackHelper.performError(etConfirmPassword);
            return;
        }
        
        if (!password.equals(confirmPassword)) {
            tilConfirmPassword.setError("Passwords do not match");
            HapticFeedbackHelper.performError(etConfirmPassword);
            return;
        }
        
        // Disable button during signup
        btnSignUp.setEnabled(false);
        
        // Attempt signup with Supabase
        authService.signUp(email, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseUser user) {
                HapticFeedbackHelper.performSuccess(btnSignUp);
                Toast.makeText(requireContext(), "Signup successful!", Toast.LENGTH_SHORT).show();
                
                // Navigate to home after successful signup
                androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_signupFragment_to_homeFragment);
            }
            
            @Override
            public void onError(String error) {
                btnSignUp.setEnabled(true);
                tilPassword.setError(error);
                HapticFeedbackHelper.performError(btnSignUp);
                Toast.makeText(requireContext(), "Signup failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void handleGoogleSignUp() {
        // TODO: Implement Google Sign-In
        Toast.makeText(requireContext(), "Google Sign-In will be implemented with Supabase", Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToLogin() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_signupFragment_to_loginFragment);
    }
}
