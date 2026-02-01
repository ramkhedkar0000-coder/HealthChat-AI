package com.rk202899.aivirtualdoctor.service;

import android.content.Context;
import android.util.Log;

import com.rk202899.aivirtualdoctor.network.SupabaseClient;
import com.rk202899.aivirtualdoctor.network.SupabaseModels;
import com.rk202899.aivirtualdoctor.network.SupabaseService;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Authentication Service
 * Handles user authentication with Supabase
 */
public class AuthService {
    
    private static final String TAG = "AuthService";
    private final SupabaseService supabaseService;
    private final SupabaseClient supabaseClient;
    private final PreferencesManager preferencesManager;
    
    public AuthService(Context context) {
        supabaseClient = SupabaseClient.getInstance();
        supabaseService = supabaseClient.getSupabaseService();
        preferencesManager = new PreferencesManager(context);
    }
    
    /**
     * Sign up a new user
     */
    public void signUp(String email, String password, AuthCallback callback) {
        if (!isSupabaseConfigured()) {
            callback.onError("Supabase not configured. Please add your Supabase keys in Config.java");
            return;
        }
        
        SupabaseModels.SupabaseAuthRequest request = 
            new SupabaseModels.SupabaseAuthRequest(email, password);
        
        Call<SupabaseModels.SupabaseAuthResponse> call = supabaseService.signUp(
            supabaseClient.getApiKey(),
            "application/json",
            request
        );
        
        call.enqueue(new Callback<SupabaseModels.SupabaseAuthResponse>() {
            @Override
            public void onResponse(Call<SupabaseModels.SupabaseAuthResponse> call, 
                                 Response<SupabaseModels.SupabaseAuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SupabaseModels.SupabaseAuthResponse authResponse = response.body();
                    if (authResponse.getError() != null) {
                        callback.onError(authResponse.getErrorDescription() != null ? 
                                       authResponse.getErrorDescription() : authResponse.getError());
                    } else {
                        // Save user data
                        saveAuthData(authResponse);
                        callback.onSuccess(authResponse.getUser());
                    }
                } else {
                    String errorMsg = "Sign up failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorStr = response.errorBody().string();
                            org.json.JSONObject jsonObject = new org.json.JSONObject(errorStr);
                            if (jsonObject.has("error_description")) {
                                errorMsg = jsonObject.getString("error_description");
                            } else if (jsonObject.has("msg")) {
                                errorMsg = jsonObject.getString("msg");
                            } else if (jsonObject.has("error")) {
                                errorMsg = jsonObject.getString("error");
                            }
                        }
                    } catch (Exception e) {
                        errorMsg = "Error: " + response.code() + " " + response.message();
                    }
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(Call<SupabaseModels.SupabaseAuthResponse> call, Throwable t) {
                Log.e(TAG, "Sign up failed", t);
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Sign in an existing user
     */
    public void signIn(String email, String password, AuthCallback callback) {
        if (!isSupabaseConfigured()) {
            callback.onError("Supabase not configured. Please add your Supabase keys in Config.java");
            return;
        }
        
        SupabaseModels.SupabaseAuthRequest request = 
            new SupabaseModels.SupabaseAuthRequest(email, password);
        
        Call<SupabaseModels.SupabaseAuthResponse> call = supabaseService.signIn(
            supabaseClient.getApiKey(),
            "application/json",
            request
        );
        
        call.enqueue(new Callback<SupabaseModels.SupabaseAuthResponse>() {
            @Override
            public void onResponse(Call<SupabaseModels.SupabaseAuthResponse> call, 
                                 Response<SupabaseModels.SupabaseAuthResponse> response) {
                if (response.isSuccessful() && response.body() != null) {
                    SupabaseModels.SupabaseAuthResponse authResponse = response.body();
                    if (authResponse.getError() != null) {
                        callback.onError(authResponse.getErrorDescription() != null ? 
                                       authResponse.getErrorDescription() : authResponse.getError());
                    } else {
                        // Save user data
                        saveAuthData(authResponse);
                        callback.onSuccess(authResponse.getUser());
                    }
                } else {
                    String errorMsg = "Sign in failed";
                    try {
                        if (response.errorBody() != null) {
                            String errorStr = response.errorBody().string();
                            org.json.JSONObject jsonObject = new org.json.JSONObject(errorStr);
                            if (jsonObject.has("error_description")) {
                                errorMsg = jsonObject.getString("error_description");
                            } else if (jsonObject.has("msg")) {
                                errorMsg = jsonObject.getString("msg");
                            } else if (jsonObject.has("error")) {
                                errorMsg = jsonObject.getString("error");
                            }
                        }
                    } catch (Exception e) {
                        errorMsg = "Error: " + response.code() + " " + response.message();
                    }
                    callback.onError(errorMsg);
                }
            }
            
            @Override
            public void onFailure(Call<SupabaseModels.SupabaseAuthResponse> call, Throwable t) {
                Log.e(TAG, "Sign in failed", t);
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Reset password
     */
    public void resetPassword(String email, AuthCallback callback) {
        if (!isSupabaseConfigured()) {
            callback.onError("Supabase not configured. Please add your Supabase keys in Config.java");
            return;
        }
        
        SupabaseModels.SupabasePasswordResetRequest request = 
            new SupabaseModels.SupabasePasswordResetRequest(email);
        
        Call<Void> call = supabaseService.resetPassword(
            supabaseClient.getApiKey(),
            "application/json",
            request
        );
        
        call.enqueue(new Callback<Void>() {
            @Override
            public void onResponse(Call<Void> call, Response<Void> response) {
                if (response.isSuccessful()) {
                    callback.onSuccess(null);
                } else {
                    callback.onError("Failed to send password reset email");
                }
            }
            
            @Override
            public void onFailure(Call<Void> call, Throwable t) {
                Log.e(TAG, "Password reset failed", t);
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }
    
    /**
     * Get current access token
     */
    public String getAccessToken() {
        return preferencesManager.getAccessToken();
    }
    
    /**
     * Check if user is authenticated
     */
    public boolean isAuthenticated() {
        String token = getAccessToken();
        return token != null && !token.isEmpty();
    }
    
    /**
     * Logout
     */
    public void logout() {
        preferencesManager.clearAll();
    }
    
    /**
     * Save authentication data
     */
    private void saveAuthData(SupabaseModels.SupabaseAuthResponse response) {
        if (response.getAccessToken() != null) {
            preferencesManager.saveAccessToken(response.getAccessToken());
        }
        if (response.getUser() != null) {
            preferencesManager.saveUserEmail(response.getUser().getEmail());
            preferencesManager.saveUserId(response.getUser().getId());
        }
        preferencesManager.setUserLoggedIn(true);
    }
    
    /**
     * Check if Supabase is configured
     */
    private boolean isSupabaseConfigured() {
        String url = com.rk202899.aivirtualdoctor.Config.SUPABASE_URL;
        String key = com.rk202899.aivirtualdoctor.Config.SUPABASE_ANON_KEY;
        return url != null && !url.isEmpty() && !url.contains("YOUR_SUPABASE_URL") &&
               key != null && !key.isEmpty() && !key.contains("YOUR_SUPABASE_ANON_KEY");
    }
    
    /**
     * Callback interface for authentication operations
     */
    public interface AuthCallback {
        void onSuccess(SupabaseModels.SupabaseUser user);
        void onError(String error);
    }
}
