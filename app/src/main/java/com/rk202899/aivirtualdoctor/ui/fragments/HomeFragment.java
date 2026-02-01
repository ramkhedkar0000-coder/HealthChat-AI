package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.FragmentHomeBinding;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;

/**
 * Home Fragment - Main dashboard with feature cards
 */
public class HomeFragment extends Fragment {
    
    private FragmentHomeBinding binding;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHomeBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Set up click listeners for feature cards with haptic feedback
        binding.cardChat.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            navigateToChat();
        });
        binding.cardSymptomChecker.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            navigateToSymptomChecker();
        });
        binding.cardHealthTips.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            navigateToHealthTips();
        });
        binding.cardProfile.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            navigateToProfile();
        });
    }
    
    private void navigateToChat() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_homeFragment_to_chatFragment);
    }
    
    private void navigateToSymptomChecker() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_homeFragment_to_symptomCheckerFragment);
    }
    
    private void navigateToHealthTips() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_homeFragment_to_healthTipsFragment);
    }
    
    private void navigateToProfile() {
        androidx.navigation.Navigation.findNavController(requireView())
            .navigate(R.id.action_homeFragment_to_profileFragment);
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
