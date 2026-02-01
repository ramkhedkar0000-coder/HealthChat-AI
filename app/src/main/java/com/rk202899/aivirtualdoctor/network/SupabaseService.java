package com.rk202899.aivirtualdoctor.network;

import com.rk202899.aivirtualdoctor.network.SupabaseModels;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.GET;
import retrofit2.http.Header;
import retrofit2.http.POST;
import retrofit2.http.PUT;
import retrofit2.http.Path;
import retrofit2.http.Query;

/**
 * Retrofit service interface for Supabase API
 * Handles authentication and database operations
 */
public interface SupabaseService {
    
    /**
     * Sign up a new user
     */
    @POST("auth/v1/signup")
    Call<SupabaseModels.SupabaseAuthResponse> signUp(
        @Header("apikey") String apiKey,
        @Header("Content-Type") String contentType,
        @Body SupabaseModels.SupabaseAuthRequest request
    );
    
    /**
     * Sign in an existing user
     */
    @POST("auth/v1/token?grant_type=password")
    Call<SupabaseModels.SupabaseAuthResponse> signIn(
        @Header("apikey") String apiKey,
        @Header("Content-Type") String contentType,
        @Body SupabaseModels.SupabaseAuthRequest request
    );
    
    /**
     * Reset password
     */
    @POST("auth/v1/recover")
    Call<Void> resetPassword(
        @Header("apikey") String apiKey,
        @Header("Content-Type") String contentType,
        @Body SupabaseModels.SupabasePasswordResetRequest request
    );
    
    /**
     * Get current user
     */
    @GET("auth/v1/user")
    Call<SupabaseModels.SupabaseUser> getCurrentUser(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization
    );
    
    /**
     * Insert a message to Supabase
     */
    @POST("rest/v1/messages")
    Call<SupabaseModels.SupabaseMessage> insertMessage(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization,
        @Header("Content-Type") String contentType,
        @Header("Prefer") String prefer,
        @Body SupabaseModels.SupabaseMessage message
    );
    
    /**
     * Get messages for a user
     */
    @GET("rest/v1/messages")
    Call<java.util.List<SupabaseModels.SupabaseMessage>> getMessages(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization,
        @Query("user_id") String userId,
        @Query("order") String order
    );
    
    /**
     * Update a message
     */
    @PUT("rest/v1/messages")
    Call<SupabaseModels.SupabaseMessage> updateMessage(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization,
        @Header("Content-Type") String contentType,
        @Header("Prefer") String prefer,
        @Query("id") String id,
        @Body SupabaseModels.SupabaseMessage message
    );

    /**
     * Insert a health record
     */
    @POST("rest/v1/health_records")
    Call<SupabaseModels.HealthRecord> insertHealthRecord(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization,
        @Header("Content-Type") String contentType,
        @Header("Prefer") String prefer,
        @Body SupabaseModels.HealthRecord record
    );

    /**
     * Get health records for a user
     */
    @GET("rest/v1/health_records")
    Call<java.util.List<SupabaseModels.HealthRecord>> getHealthRecords(
        @Header("apikey") String apiKey,
        @Header("Authorization") String authorization,
        @Query("user_id") String userId,
        @Query("order") String order
    );
}