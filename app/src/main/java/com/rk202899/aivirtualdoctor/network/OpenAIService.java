package com.rk202899.aivirtualdoctor.network;

import retrofit2.Call;
import retrofit2.http.Body;
import retrofit2.http.Header;
import retrofit2.http.POST;

/**
 * Retrofit service interface for OpenAI API
 */
public interface OpenAIService {
    
    /**
     * Send a chat completion request to OpenAI
     * 
     * @param authorization Bearer token (API key)
     * @param request Chat request with messages
     * @return Chat response with AI-generated message
     */
    @POST("v1/chat/completions")
    Call<ApiModels.ChatResponse> chatCompletion(
        @Header("Authorization") String authorization,
        @Body ApiModels.ChatRequest request
    );
}
