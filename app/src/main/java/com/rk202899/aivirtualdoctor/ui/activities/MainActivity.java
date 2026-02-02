package com.rk202899.aivirtualdoctor.ui.activities;

import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.view.WindowInsetsController;

import androidx.appcompat.app.AppCompatActivity;
import androidx.navigation.NavController;
import androidx.navigation.Navigation;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.ActivityMainBinding;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;

/**
 * Main Activity - Entry point of the app
 * Handles navigation between different screens
 */
public class MainActivity extends AppCompatActivity {
    
    private ActivityMainBinding binding;
    private NavController navController;
    private PreferencesManager preferencesManager;
    
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        
        // Initialize preferences manager
        preferencesManager = new PreferencesManager(this);
        
        // Set up view binding
        binding = ActivityMainBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        
        // Set up navigation
        navController = Navigation.findNavController(this, R.id.nav_host_fragment);
        
        // Make status bar transparent for modern look
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            getWindow().setDecorFitsSystemWindows(false);
            getWindow().getInsetsController().hide(android.view.WindowInsets.Type.statusBars());
            getWindow().getInsetsController().setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        } else {
            getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
            );
            getWindow().setStatusBarColor(android.graphics.Color.TRANSPARENT);
        }
        
        // Handle navigation based on app state
        handleInitialNavigation();
    }
    
    private void handleInitialNavigation() {
        // Check if user has completed onboarding
        if (!preferencesManager.isOnboardingCompleted()) {
            // Start with onboarding
            navController.setGraph(R.navigation.nav_graph);
            navController.navigate(R.id.onboardingFragment);
        } else if (!preferencesManager.isUserLoggedIn()) {
            // Onboarding done but not logged in - go to login
            navController.setGraph(R.navigation.nav_graph);
            navController.navigate(R.id.loginFragment);
        } else {
            // User is logged in - go to home
            navController.setGraph(R.navigation.nav_graph);
            navController.navigate(R.id.homeFragment);
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        return navController.navigateUp() || super.onSupportNavigateUp();
    }
    
    public PreferencesManager getPreferencesManager() {
        return preferencesManager;
    }
}