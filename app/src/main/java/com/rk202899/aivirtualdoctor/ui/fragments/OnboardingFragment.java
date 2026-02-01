package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.viewpager2.widget.ViewPager2;

import com.google.android.material.button.MaterialButton;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.ui.adapters.OnboardingAdapter;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;

import java.util.ArrayList;
import java.util.List;

/**
 * Onboarding Fragment - First screen users see
 * Shows 3 pages explaining the app's features
 */
public class OnboardingFragment extends Fragment {
    
    private ViewPager2 viewPager;
    private MaterialButton btnNext;
    private TextView btnSkip;
    private LinearLayout indicatorLayout;
    private OnboardingAdapter adapter;
    private PreferencesManager preferencesManager;
    
    // Onboarding page data
    private final List<OnboardingPage> pages = new ArrayList<OnboardingPage>() {{
        add(new OnboardingPage(
            R.string.onboarding_title_1,
            R.string.onboarding_desc_1,
            android.R.drawable.ic_dialog_info
        ));
        add(new OnboardingPage(
            R.string.onboarding_title_2,
            R.string.onboarding_desc_2,
            android.R.drawable.ic_menu_compass
        ));
        add(new OnboardingPage(
            R.string.onboarding_title_3,
            R.string.onboarding_desc_3,
            android.R.drawable.ic_menu_view
        ));
    }};
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_onboarding, container, false);
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        preferencesManager = new PreferencesManager(requireContext());
        
        // Initialize views
        viewPager = view.findViewById(R.id.viewPagerOnboarding);
        btnNext = view.findViewById(R.id.btnNext);
        btnSkip = view.findViewById(R.id.btnSkip);
        indicatorLayout = view.findViewById(R.id.indicatorLayout);
        
        // Set up adapter
        adapter = new OnboardingAdapter(pages);
        viewPager.setAdapter(adapter);
        
        // Set up page indicators
        setupIndicators();
        
        // Set up listeners with haptic feedback
        btnNext.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            if (viewPager.getCurrentItem() < pages.size() - 1) {
                viewPager.setCurrentItem(viewPager.getCurrentItem() + 1);
            } else {
                completeOnboarding();
            }
        });
        
        btnSkip.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            completeOnboarding();
        });
        
        // Update button text on page change
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
                super.onPageSelected(position);
                updateButtonText(position);
                updateIndicators(position);
            }
        });
        
        // Set initial button text
        updateButtonText(0);
    }
    
    private void setupIndicators() {
        TextView[] indicators = new TextView[pages.size()];
        LinearLayout.LayoutParams params = new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        );
        params.setMargins(8, 0, 8, 0);
        
        for (int i = 0; i < indicators.length; i++) {
            indicators[i] = new TextView(requireContext());
            indicators[i].setText("●");
            indicators[i].setTextSize(12);
            indicators[i].setLayoutParams(params);
            indicators[i].setTextColor(getResources().getColor(R.color.text_secondary, null));
            indicatorLayout.addView(indicators[i]);
        }
        
        // Highlight first indicator
        if (indicators.length > 0) {
            indicators[0].setTextColor(getResources().getColor(R.color.primary, null));
        }
    }
    
    private void updateIndicators(int position) {
        for (int i = 0; i < indicatorLayout.getChildCount(); i++) {
            TextView indicator = (TextView) indicatorLayout.getChildAt(i);
            if (i == position) {
                indicator.setTextColor(getResources().getColor(R.color.primary, null));
            } else {
                indicator.setTextColor(getResources().getColor(R.color.text_secondary, null));
            }
        }
    }
    
    private void updateButtonText(int position) {
        if (position == pages.size() - 1) {
            btnNext.setText(getString(R.string.get_started));
        } else {
            btnNext.setText(getString(R.string.next));
        }
    }
    
    private void completeOnboarding() {
        preferencesManager.setOnboardingCompleted(true);
        Navigation.findNavController(requireView()).navigate(R.id.action_onboardingFragment_to_loginFragment);
    }
    
    /**
     * Data class for onboarding pages
     */
    public static class OnboardingPage {
        private final int titleRes;
        private final int descriptionRes;
        private final int iconRes;
        
        public OnboardingPage(int titleRes, int descriptionRes, int iconRes) {
            this.titleRes = titleRes;
            this.descriptionRes = descriptionRes;
            this.iconRes = iconRes;
        }
        
        public int getTitleRes() {
            return titleRes;
        }
        
        public int getDescriptionRes() {
            return descriptionRes;
        }
        
        public int getIconRes() {
            return iconRes;
        }
    }
}
