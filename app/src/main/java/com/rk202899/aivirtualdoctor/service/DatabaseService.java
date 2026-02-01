package com.rk202899.aivirtualdoctor.service;

import android.content.Context;
import android.util.Log;

import com.rk202899.aivirtualdoctor.network.SupabaseClient;
import com.rk202899.aivirtualdoctor.network.SupabaseModels;
import com.rk202899.aivirtualdoctor.network.SupabaseService;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;

import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * Service to handle Database interactions (Messages, Health Records)
 * Enforces Row Level Security (RLS) by sending Auth token
 */
public class DatabaseService {

    private static final String TAG = "DatabaseService";
    private final SupabaseService supabaseService;
    private final SupabaseClient supabaseClient;
    private final PreferencesManager preferencesManager;

    public DatabaseService(Context context) {
        supabaseClient = SupabaseClient.getInstance();
        supabaseService = supabaseClient.getSupabaseService();
        preferencesManager = new PreferencesManager(context);
    }

    /**
     * Get chat messages for the current user
     * RLS ensures users only see their own messages
     */
    public void getMessages(DataCallback<List<SupabaseModels.SupabaseMessage>> callback) {
        if (!isAuthenticated()) {
            callback.onError("User not authenticated");
            return;
        }

        String token = "Bearer " + preferencesManager.getAccessToken();
        String userId = "eq." + preferencesManager.getUserId();

        supabaseService.getMessages(
            supabaseClient.getApiKey(),
            token,
            userId,
            "created_at.asc"
        ).enqueue(new Callback<List<SupabaseModels.SupabaseMessage>>() {
            @Override
            public void onResponse(Call<List<SupabaseModels.SupabaseMessage>> call, Response<List<SupabaseModels.SupabaseMessage>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch messages: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<SupabaseModels.SupabaseMessage>> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    /**
     * Save a new message
     */
    public void saveMessage(String content, boolean isUser, String sessionId, DataCallback<SupabaseModels.SupabaseMessage> callback) {
        if (!isAuthenticated()) {
            callback.onError("User not authenticated");
            return;
        }

        String token = "Bearer " + preferencesManager.getAccessToken();
        
        SupabaseModels.SupabaseMessage message = new SupabaseModels.SupabaseMessage();
        message.setUserId(preferencesManager.getUserId());
        message.setContent(content);
        message.setIsUser(isUser);
        message.setChatSessionId(sessionId);

        supabaseService.insertMessage(
            supabaseClient.getApiKey(),
            token,
            "application/json",
            "return=representation", // Prefer header to return the inserted object
            message
        ).enqueue(new Callback<SupabaseModels.SupabaseMessage>() {
            @Override
            public void onResponse(Call<SupabaseModels.SupabaseMessage> call, Response<SupabaseModels.SupabaseMessage> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to send message: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<SupabaseModels.SupabaseMessage> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    /**
     * Get health records for the current user
     */
    public void getHealthRecords(DataCallback<List<SupabaseModels.HealthRecord>> callback) {
        if (!isAuthenticated()) {
            callback.onError("User not authenticated");
            return;
        }

        String token = "Bearer " + preferencesManager.getAccessToken();
        String userId = "eq." + preferencesManager.getUserId();

        supabaseService.getHealthRecords(
            supabaseClient.getApiKey(),
            token,
            userId,
            "record_date.desc"
        ).enqueue(new Callback<List<SupabaseModels.HealthRecord>>() {
            @Override
            public void onResponse(Call<List<SupabaseModels.HealthRecord>> call, Response<List<SupabaseModels.HealthRecord>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to fetch records: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<List<SupabaseModels.HealthRecord>> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    /**
     * Save a new health record
     */
    public void saveHealthRecord(String title, String description, DataCallback<SupabaseModels.HealthRecord> callback) {
        if (!isAuthenticated()) {
            callback.onError("User not authenticated");
            return;
        }

        String token = "Bearer " + preferencesManager.getAccessToken();

        SupabaseModels.HealthRecord record = new SupabaseModels.HealthRecord();
        record.setUserId(preferencesManager.getUserId());
        record.setTitle(title);
        record.setDescription(description);

        supabaseService.insertHealthRecord(
            supabaseClient.getApiKey(),
            token,
            "application/json",
            "return=representation",
            record
        ).enqueue(new Callback<SupabaseModels.HealthRecord>() {
            @Override
            public void onResponse(Call<SupabaseModels.HealthRecord> call, Response<SupabaseModels.HealthRecord> response) {
                if (response.isSuccessful() && response.body() != null) {
                    callback.onSuccess(response.body());
                } else {
                    callback.onError("Failed to save record: " + response.message());
                }
            }

            @Override
            public void onFailure(Call<SupabaseModels.HealthRecord> call, Throwable t) {
                callback.onError("Network error: " + t.getMessage());
            }
        });
    }

    private boolean isAuthenticated() {
        String token = preferencesManager.getAccessToken();
        return token != null && !token.isEmpty();
    }

    public interface DataCallback<T> {
        void onSuccess(T data);
        void onError(String error);
    }
}
