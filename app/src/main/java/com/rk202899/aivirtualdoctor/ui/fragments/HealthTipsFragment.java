package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.FragmentHealthTipsBinding;
import com.rk202899.aivirtualdoctor.ui.adapters.HealthTipsAdapter;

import java.util.ArrayList;
import java.util.List;

/**
 * Health Tips Fragment
 * Displays health tips and articles
 */
public class HealthTipsFragment extends Fragment {
    
    private FragmentHealthTipsBinding binding;
    private HealthTipsAdapter adapter;
    private List<HealthTip> healthTips;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentHealthTipsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize health tips data
        healthTips = getHealthTips();
        
        // Set up RecyclerView
        adapter = new HealthTipsAdapter(healthTips);
        binding.rvHealthTips.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvHealthTips.setAdapter(adapter);
        
        // Update empty state
        updateEmptyState();
    }
    
    private List<HealthTip> getHealthTips() {
        List<HealthTip> tips = new ArrayList<>();
        
        tips.add(new HealthTip(
            "Stay Hydrated",
            "Drink at least 8 glasses of water daily to maintain proper hydration and support overall health. Water helps regulate body temperature, aids digestion, and keeps your skin healthy."
        ));
        
        tips.add(new HealthTip(
            "Get Regular Exercise",
            "Aim for at least 30 minutes of moderate exercise most days of the week. Regular physical activity strengthens your heart, improves mood, and helps maintain a healthy weight."
        ));
        
        tips.add(new HealthTip(
            "Prioritize Sleep",
            "Adults should aim for 7-9 hours of quality sleep each night. Good sleep improves memory, boosts immune function, and helps your body repair itself."
        ));
        
        tips.add(new HealthTip(
            "Eat a Balanced Diet",
            "Include plenty of fruits, vegetables, whole grains, and lean proteins in your diet. Limit processed foods and added sugars for optimal health."
        ));
        
        tips.add(new HealthTip(
            "Manage Stress",
            "Practice stress-reduction techniques like meditation, deep breathing, or yoga. Chronic stress can negatively impact both physical and mental health."
        ));
        
        tips.add(new HealthTip(
            "Regular Health Checkups",
            "Schedule regular checkups with your healthcare provider. Early detection of health issues leads to better outcomes and treatment options."
        ));
        
        return tips;
    }
    
    private void updateEmptyState() {
        if (healthTips == null || healthTips.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.rvHealthTips.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvHealthTips.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
    
    /**
     * Data class for health tips
     */
    public static class HealthTip {
        private String title;
        private String content;
        
        public HealthTip(String title, String content) {
            this.title = title;
            this.content = content;
        }
        
        public String getTitle() {
            return title;
        }
        
        public String getContent() {
            return content;
        }
    }
}
