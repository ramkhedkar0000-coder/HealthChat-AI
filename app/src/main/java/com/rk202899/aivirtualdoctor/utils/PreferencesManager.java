package com.rk202899.aivirtualdoctor.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Utility class to manage SharedPreferences
 * Used for storing user preferences, onboarding status, etc.
 */
public class PreferencesManager {
    
    private static final String PREFS_NAME = "HealthChatAI_Prefs";
    private static final String KEY_ONBOARDING_COMPLETED = "onboarding_completed";
    private static final String KEY_USER_LOGGED_IN = "user_logged_in";
    private static final String KEY_USER_EMAIL = "user_email";
    private static final String KEY_USER_ID = "user_id";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_SUBSCRIPTION_STATUS = "subscription_status";
    private static final String KEY_REMEMBER_ME_ENABLED = "remember_me_enabled";
    
    private final SharedPreferences prefs;
    
    public PreferencesManager(Context context) {
        prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }
    
    /**
     * Check if user has completed onboarding
     */
    public boolean isOnboardingCompleted() {
        return prefs.getBoolean(KEY_ONBOARDING_COMPLETED, false);
    }
    
    /**
     * Mark onboarding as completed
     */
    public void setOnboardingCompleted(boolean completed) {
        prefs.edit().putBoolean(KEY_ONBOARDING_COMPLETED, completed).apply();
    }
    
    /**
     * Check if user is logged in
     */
    public boolean isUserLoggedIn() {
        return prefs.getBoolean(KEY_USER_LOGGED_IN, false);
    }
    
    /**
     * Set user login status
     */
    public void setUserLoggedIn(boolean loggedIn) {
        prefs.edit().putBoolean(KEY_USER_LOGGED_IN, loggedIn).apply();
    }
    
    /**
     * Save user email
     */
    public void saveUserEmail(String email) {
        prefs.edit().putString(KEY_USER_EMAIL, email).apply();
    }
    
    /**
     * Get saved user email
     */
    public String getUserEmail() {
        return prefs.getString(KEY_USER_EMAIL, "");
    }
    
    /**
     * Save user ID
     */
    public void saveUserId(String userId) {
        prefs.edit().putString(KEY_USER_ID, userId).apply();
    }
    
    /**
     * Get saved user ID
     */
    public String getUserId() {
        return prefs.getString(KEY_USER_ID, "");
    }
    
    /**
     * Save access token
     */
    public void saveAccessToken(String token) {
        prefs.edit().putString(KEY_ACCESS_TOKEN, token).apply();
    }
    
    /**
     * Get saved access token
     */
    public String getAccessToken() {
        return prefs.getString(KEY_ACCESS_TOKEN, "");
    }
    
    /**
     * Save subscription status
     */
    public void saveSubscriptionStatus(String status) {
        prefs.edit().putString(KEY_SUBSCRIPTION_STATUS, status).apply();
    }
    
    /**
     * Get subscription status
     */
    public String getSubscriptionStatus() {
        return prefs.getString(KEY_SUBSCRIPTION_STATUS, "free");
    }
    
    /**
     * Clear all preferences (for logout)
     */
    public void clearAll() {
        // Keep remember me settings if enabled, otherwise clear everything
        boolean rememberMe = isRememberMeEnabled();
        String savedEmail = getUserEmail();
        
        prefs.edit().clear().apply();
        
        if (rememberMe) {
            setRememberMeEnabled(true);
            saveUserEmail(savedEmail);
        }
    }
    
    /**
     * Check if remember me is enabled
     */
    public boolean isRememberMeEnabled() {
        return prefs.getBoolean(KEY_REMEMBER_ME_ENABLED, false);
    }
    
    /**
     * Set remember me status
     */
    public void setRememberMeEnabled(boolean enabled) {
        prefs.edit().putBoolean(KEY_REMEMBER_ME_ENABLED, enabled).apply();
    }
}
