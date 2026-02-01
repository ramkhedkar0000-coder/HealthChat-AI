package com.rk202899.aivirtualdoctor.network;

import android.util.Log;

import com.rk202899.aivirtualdoctor.Config;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Supabase Retrofit Client
 * Handles connection to Supabase backend
 */
public class SupabaseClient {
    
    private static final String TAG = "SupabaseClient";
    private static SupabaseClient instance;
    private Retrofit retrofit;
    private SupabaseService supabaseService;
    
    private SupabaseClient() {
        // Create OkHttpClient with interceptors
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        
        // Add logging interceptor (for debugging)
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.addInterceptor(loggingInterceptor);
        
        // Set timeouts
        httpClient.connectTimeout(30, TimeUnit.SECONDS);
        httpClient.readTimeout(30, TimeUnit.SECONDS);
        httpClient.writeTimeout(30, TimeUnit.SECONDS);
        
        // Build Retrofit instance
        String baseUrl = Config.SUPABASE_URL;
        if (baseUrl == null || baseUrl.isEmpty() || baseUrl.equals("YOUR_SUPABASE_URL_HERE")) {
            Log.w(TAG, "Supabase URL not configured");
            baseUrl = "https://placeholder.supabase.co/"; // Placeholder
        } else {
            // Ensure URL ends with /
            if (!baseUrl.endsWith("/")) {
                baseUrl += "/";
            }
        }
        
        retrofit = new Retrofit.Builder()
            .baseUrl(baseUrl)
            .client(httpClient.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        
        supabaseService = retrofit.create(SupabaseService.class);
    }
    
    public static synchronized SupabaseClient getInstance() {
        if (instance == null) {
            instance = new SupabaseClient();
        }
        return instance;
    }
    
    public SupabaseService getSupabaseService() {
        return supabaseService;
    }
    
    public String getApiKey() {
        String apiKey = Config.SUPABASE_ANON_KEY;
        if (apiKey == null || apiKey.isEmpty() || apiKey.equals("YOUR_SUPABASE_ANON_KEY_HERE")) {
            Log.w(TAG, "Supabase API key not configured");
            return "";
        }
        return apiKey;
    }
}
