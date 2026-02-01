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
import com.google.android.material.checkbox.MaterialCheckBox;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.service.AuthService;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;
import com.rk202899.aivirtualdoctor.utils.NetworkUtils;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;

/**
 * Login Fragment - User authentication screen
 */
public class LoginFragment extends Fragment {
    
    private TextInputEditText etEmail, etPassword;
    private TextInputLayout tilEmail, tilPassword;
    private MaterialButton btnLogin, btnGoogleLogin;
    private MaterialCheckBox cbRememberMe;
    private TextView tvForgotPassword, tvSignUp;
    private PreferencesManager preferencesManager;
    private AuthService authService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_login, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesManager = new PreferencesManager(requireContext());
        authService = new AuthService(requireContext());
        
        // Initialize views
        etEmail = view.findViewById(R.id.etEmail);
        etPassword = view.findViewById(R.id.etPassword);
        tilEmail = view.findViewById(R.id.tilEmail);
        tilPassword = view.findViewById(R.id.tilPassword);
        btnLogin = view.findViewById(R.id.btnLogin);
        btnGoogleLogin = view.findViewById(R.id.btnGoogleLogin);
        cbRememberMe = view.findViewById(R.id.cbRememberMe);
        tvForgotPassword = view.findViewById(R.id.tvForgotPassword);
        tvSignUp = view.findViewById(R.id.tvSignUp);
        
        // Load saved email if remember me was enabled
        if (preferencesManager.isRememberMeEnabled()) {
            String savedEmail = preferencesManager.getUserEmail();
            if (!savedEmail.isEmpty()) {
                etEmail.setText(savedEmail);
                cbRememberMe.setChecked(true);
            }
        }
        
        // Set up listeners with haptic feedback
        btnLogin.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handleLogin();
        });
        btnGoogleLogin.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handleGoogleLogin();
        });
        tvForgotPassword.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            navigateToForgotPassword();
        });
        tvSignUp.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            navigateToSignUp();
        });
    }
    
    private void handleLogin() {
        // Check network connectivity
        if (!NetworkUtils.isNetworkAvailable(requireContext())) {
            tilEmail.setError("No internet connection. Please check your network.");
            HapticFeedbackHelper.performError(btnLogin);
            return;
        }
        
        // Clear previous errors
        tilEmail.setError(null);
        tilPassword.setError(null);
        
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        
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
        
        // Disable button during login
        btnLogin.setEnabled(false);
        
        // Attempt login with Supabase
        authService.signIn(email, password, new AuthService.AuthCallback() {
            @Override
            public void onSuccess(com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseUser user) {
                // Save remember me preference
                preferencesManager.setRememberMeEnabled(cbRememberMe.isChecked());
                if (cbRememberMe.isChecked()) {
                    preferencesManager.saveUserEmail(email);
                }
                
                HapticFeedbackHelper.performSuccess(btnLogin);
                Toast.makeText(requireContext(), "Login successful!", Toast.LENGTH_SHORT).show();
                
                // Navigate to home after successful login
                androidx.navigation.Navigation.findNavController(requireView())
                    .navigate(R.id.action_loginFragment_to_homeFragment);
            }
            
            @Override
            public void onError(String error) {
                btnLogin.setEnabled(true);
                tilPassword.setError(error);
                HapticFeedbackHelper.performError(btnLogin);
                Toast.makeText(requireContext(), "Login failed: " + error, Toast.LENGTH_LONG).show();
            }
        });
    }
    
    private void handleGoogleLogin() {
        // TODO: Implement Google Sign-In
        Toast.makeText(requireContext(), "Google Sign-In will be implemented with Supabase", Toast.LENGTH_SHORT).show();
    }
    
    private void navigateToForgotPassword() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_loginFragment_to_forgotPasswordFragment);
    }
    
    private void navigateToSignUp() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_loginFragment_to_signupFragment);
    }
}
