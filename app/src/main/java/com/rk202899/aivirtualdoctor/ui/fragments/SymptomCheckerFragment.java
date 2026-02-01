package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.service.SubscriptionService;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;
import com.rk202899.aivirtualdoctor.utils.NetworkUtils;
import com.rk202899.aivirtualdoctor.viewmodel.ChatViewModel;

/**
 * Symptom Checker Fragment
 * Allows users to describe symptoms and get AI-powered analysis
 */
public class SymptomCheckerFragment extends Fragment {
    
    private TextInputLayout tilSymptoms;
    private TextInputEditText etSymptoms;
    private MaterialButton btnAnalyze;
    private MaterialCardView cardResult;
    private TextView tvResultTitle, tvResult;
    private ProgressBar progressBar;
    private ChatViewModel chatViewModel;
    private SubscriptionService subscriptionService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_symptom_checker, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize ViewModel
        chatViewModel = new androidx.lifecycle.ViewModelProvider(this).get(ChatViewModel.class);
        
        // Initialize SubscriptionService
        subscriptionService = new SubscriptionService(requireContext());
        
        // Check subscription for symptom checker
        if (!subscriptionService.isFeatureAvailable("symptom_checker")) {
            // Show paywall or limit access
            showPaywall();
            return;
        }
        
        // Initialize views
        tilSymptoms = view.findViewById(R.id.tilSymptoms);
        etSymptoms = view.findViewById(R.id.etSymptoms);
        btnAnalyze = view.findViewById(R.id.btnAnalyze);
        cardResult = view.findViewById(R.id.cardResult);
        tvResultTitle = view.findViewById(R.id.tvResultTitle);
        tvResult = view.findViewById(R.id.tvResult);
        progressBar = view.findViewById(R.id.progressBar);
        
        // Set up click listener with haptic feedback
        btnAnalyze.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            analyzeSymptoms();
        });
        
        // Observe loading state
        chatViewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            btnAnalyze.setEnabled(!isLoading);
        });
        
        // Observe error messages
        chatViewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                tilSymptoms.setError(error);
            }
        });
    }
    
    private void analyzeSymptoms() {
        // Check network connectivity
        if (!NetworkUtils.isNetworkAvailable(requireContext())) {
            tilSymptoms.setError("No internet connection. Please check your network.");
            HapticFeedbackHelper.performError(btnAnalyze);
            return;
        }
        
        // Clear previous errors
        tilSymptoms.setError(null);
        cardResult.setVisibility(View.GONE);
        
        String symptoms = etSymptoms.getText().toString().trim();
        
        // Validate input
        if (TextUtils.isEmpty(symptoms)) {
            tilSymptoms.setError("Please describe your symptoms");
            HapticFeedbackHelper.performError(etSymptoms);
            return;
        }
        
        // Hide result card and show loading
        cardResult.setVisibility(View.GONE);
        progressBar.setVisibility(View.VISIBLE);
        
        // Create a prompt for symptom analysis
        String prompt = "I have the following symptoms: " + symptoms + 
                       ". Please provide a detailed analysis including possible causes, " +
                       "recommended actions, and when to seek medical attention. " +
                       "Be clear and professional.";
        
        // Use ChatViewModel to get AI response
        chatViewModel.sendMessage(prompt);
        
        // Observe messages to get the AI response
        chatViewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            if (messages != null && !messages.isEmpty()) {
                // Get the last AI message
                for (int i = messages.size() - 1; i >= 0; i--) {
                    if (!messages.get(i).isUser()) {
                        String aiResponse = messages.get(i).getContent();
                        displayResult(aiResponse);
                        break;
                    }
                }
            }
        });
    }
    
    private void displayResult(String result) {
        progressBar.setVisibility(View.GONE);
        cardResult.setVisibility(View.VISIBLE);
        tvResult.setText(result);
    }
    
    private void showPaywall() {
        // Navigate to paywall
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_symptomCheckerFragment_to_paywallFragment);
    }
}
