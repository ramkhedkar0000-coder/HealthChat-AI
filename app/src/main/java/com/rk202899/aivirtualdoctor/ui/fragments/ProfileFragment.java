package com.rk202899.aivirtualdoctor.ui.fragments;

import android.content.DialogInterface;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.google.android.material.button.MaterialButton;
import com.rk202899.aivirtualdoctor.Config;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.FragmentProfileBinding;
import com.rk202899.aivirtualdoctor.service.SubscriptionService;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;

/**
 * Profile Fragment
 * Displays user profile and settings
 */
public class ProfileFragment extends Fragment {
    
    private FragmentProfileBinding binding;
    private PreferencesManager preferencesManager;
    private SubscriptionService subscriptionService;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentProfileBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesManager = new PreferencesManager(requireContext());
        subscriptionService = new SubscriptionService(requireContext());
        
        // Load user data
        String userEmail = preferencesManager.getUserEmail();
        if (!userEmail.isEmpty()) {
            binding.tvUserEmail.setText(userEmail);
            // Extract name from email (before @)
            String userName = userEmail.split("@")[0];
            binding.tvUserName.setText(userName.substring(0, 1).toUpperCase() + userName.substring(1));
        }
        
        // Set app version
        binding.tvVersion.setText(Config.APP_VERSION);
        
        // Update subscription status
        updateSubscriptionStatus();
        
        // Set up click listeners with haptic feedback
        binding.llAccount.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            showAccountSettings();
        });
        binding.llNotifications.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            showNotificationSettings();
        });
        binding.llAbout.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            showAboutDialog();
        });
        binding.btnLogout.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            handleLogout();
        });
    }
    
    private void updateSubscriptionStatus() {
        // Find subscription status view if it exists in layout
        // For now, we'll add it programmatically or update layout later
        String tier = subscriptionService.getSubscriptionTier();
        // You can add a TextView to show subscription tier
    }
    
    private void showAccountSettings() {
        // Check if user wants to manage subscription
        if (subscriptionService.isSubscribed()) {
            Toast.makeText(requireContext(), "Manage subscription in Play Store", Toast.LENGTH_SHORT).show();
        } else {
            // Navigate to paywall
            androidx.navigation.Navigation.findNavController(requireView())
                .navigate(R.id.action_profileFragment_to_paywallFragment);
        }
    }
    
    private void showNotificationSettings() {
        Toast.makeText(requireContext(), "Notification settings coming soon", Toast.LENGTH_SHORT).show();
    }
    
    private void showAboutDialog() {
        new AlertDialog.Builder(requireContext())
            .setTitle(Config.APP_NAME)
            .setMessage(Config.APP_INFO + "\n\nVersion: " + Config.APP_VERSION)
            .setPositiveButton(android.R.string.ok, null)
            .show();
    }
    
    private void handleLogout() {
        new AlertDialog.Builder(requireContext())
            .setTitle("Logout")
            .setMessage("Are you sure you want to logout?")
            .setPositiveButton("Logout", new DialogInterface.OnClickListener() {
                @Override
                public void onClick(DialogInterface dialog, int which) {
                    // Clear user data
                    preferencesManager.setUserLoggedIn(false);
                    preferencesManager.clearAll();
                    
                    // Navigate to login
                    androidx.navigation.Navigation.findNavController(requireView())
                        .navigate(R.id.action_profileFragment_to_loginFragment);
                }
            })
            .setNegativeButton(android.R.string.cancel, null)
            .show();
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
