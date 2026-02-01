package com.rk202899.aivirtualdoctor.network;

import android.util.Log;

import com.rk202899.aivirtualdoctor.Config;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Retrofit client for API calls
 * Handles API key authentication and request/response logging
 */
public class RetrofitClient {
    
    private static final String TAG = "RetrofitClient";
    private static RetrofitClient instance;
    private Retrofit retrofit;
    private OpenAIService openAIService;
    
    private RetrofitClient() {
        // Create OkHttpClient with interceptors
        OkHttpClient.Builder httpClient = new OkHttpClient.Builder();
        
        // Add API key interceptor - automatically adds Authorization header
        httpClient.addInterceptor(new Interceptor() {
            @Override
            public Response intercept(Chain chain) throws IOException {
                Request original = chain.request();
                
                // Add Authorization header with API key
                String apiKey = Config.OPENAI_API_KEY;
                Request.Builder requestBuilder = original.newBuilder()
                    .header("Content-Type", "application/json");
                
                // Only add Authorization if API key is configured
                if (apiKey != null && !apiKey.isEmpty() && !apiKey.equals("YOUR_OPENAI_API_KEY_HERE")) {
                    requestBuilder.header("Authorization", "Bearer " + apiKey);
                }
                
                Request request = requestBuilder.build();
                return chain.proceed(request);
            }
        });
        
        // Add logging interceptor (for debugging)
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);
        httpClient.addInterceptor(loggingInterceptor);
        
        // Set timeouts
        httpClient.connectTimeout(30, TimeUnit.SECONDS);
        httpClient.readTimeout(30, TimeUnit.SECONDS);
        httpClient.writeTimeout(30, TimeUnit.SECONDS);
        
        // Build Retrofit instance
        retrofit = new Retrofit.Builder()
            .baseUrl(Config.OPENAI_BASE_URL)
            .client(httpClient.build())
            .addConverterFactory(GsonConverterFactory.create())
            .build();
        
        openAIService = retrofit.create(OpenAIService.class);
    }
    
    public static synchronized RetrofitClient getInstance() {
        if (instance == null) {
            instance = new RetrofitClient();
        }
        return instance;
    }
    
    public OpenAIService getOpenAIService() {
        return openAIService;
    }
}
