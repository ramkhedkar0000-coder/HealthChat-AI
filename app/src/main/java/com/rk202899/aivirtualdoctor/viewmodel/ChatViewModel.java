package com.rk202899.aivirtualdoctor.viewmodel;

import android.app.Application;
import android.util.Log;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.rk202899.aivirtualdoctor.Config;
import com.rk202899.aivirtualdoctor.model.Message;
import com.rk202899.aivirtualdoctor.network.ApiModels;
import com.rk202899.aivirtualdoctor.network.OpenAIService;
import com.rk202899.aivirtualdoctor.network.RetrofitClient;
import com.rk202899.aivirtualdoctor.repository.ChatRepository;
import com.rk202899.aivirtualdoctor.utils.NetworkUtils;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/**
 * ViewModel for Chat Fragment
 * Manages chat-related data and business logic
 * Now integrated with OpenAI API for real AI responses
 */
public class ChatViewModel extends AndroidViewModel {
    
    private static final String TAG = "ChatViewModel";
    private static final String AI_MODEL = "gpt-3.5-turbo"; // Can be changed to gpt-4 or other models
    private static final double TEMPERATURE = 0.7; // Controls randomness (0.0 to 2.0)
    private static final int MAX_TOKENS = 500; // Maximum response length
    
    private ChatRepository repository;
    private LiveData<List<Message>> messages;
    private MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private OpenAIService openAIService;
    
    public ChatViewModel(@NonNull Application application) {
        super(application);
        repository = new ChatRepository(application);
        messages = repository.getMessages();
        
        // Initialize API service
        try {
            RetrofitClient retrofitClient = RetrofitClient.getInstance();
            openAIService = retrofitClient.getOpenAIService();
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize API service", e);
        }
    }
    
    /**
     * Get messages LiveData
     */
    public LiveData<List<Message>> getMessages() {
        return messages;
    }
    
    /**
     * Get loading state
     */
    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }
    
    /**
     * Get error message
     */
    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }
    
    /**
     * Send a message (user input)
     */
    public void sendMessage(String userMessage) {
        if (userMessage == null || userMessage.trim().isEmpty()) {
            errorMessage.setValue("Please enter a message");
            return;
        }
        
        // Check network connectivity
        if (!NetworkUtils.isNetworkAvailable(getApplication())) {
            errorMessage.setValue("No internet connection. Please check your network and try again.");
            return;
        }
        
        // Save user message
        repository.insertUserMessage(userMessage.trim());
        
        // Get AI response
        isLoading.setValue(true);
        errorMessage.setValue(null);
        
        // Check if API key is configured
        if (Config.OPENAI_API_KEY == null || 
            Config.OPENAI_API_KEY.isEmpty() || 
            Config.OPENAI_API_KEY.equals("YOUR_OPENAI_API_KEY_HERE")) {
            // Fallback to mock response if API key not configured
            Log.w(TAG, "OpenAI API key not configured, using mock response");
            getApplication().getMainExecutor().execute(() -> {
                String mockResponse = generateMockResponse(userMessage.trim());
                repository.insertAIMessage(mockResponse);
                isLoading.setValue(false);
                errorMessage.setValue("API key not configured. Using demo response. Add your OpenAI API key in Config.java");
            });
            return;
        }
        
        // Get conversation history
        List<Message> currentMessages = messages.getValue();
        List<ApiModels.Message> conversationHistory = buildConversationHistory(currentMessages, userMessage.trim());
        
        // Create API request
        ApiModels.ChatRequest request = new ApiModels.ChatRequest(
            AI_MODEL,
            conversationHistory,
            TEMPERATURE,
            MAX_TOKENS
        );
        
        // Make API call (Authorization header is added by interceptor)
        Call<ApiModels.ChatResponse> call = openAIService.chatCompletion("Bearer " + Config.OPENAI_API_KEY, request);
        
        call.enqueue(new Callback<ApiModels.ChatResponse>() {
            @Override
            public void onResponse(Call<ApiModels.ChatResponse> call, Response<ApiModels.ChatResponse> response) {
                getApplication().getMainExecutor().execute(() -> {
                    isLoading.setValue(false);
                    
                    if (response.isSuccessful() && response.body() != null) {
                        ApiModels.ChatResponse chatResponse = response.body();
                        String aiResponse = chatResponse.getContent();
                        
                        if (aiResponse != null && !aiResponse.trim().isEmpty()) {
                            // Save AI response
                            repository.insertAIMessage(aiResponse.trim());
                            Log.d(TAG, "AI response received successfully");
                        } else {
                            errorMessage.setValue("Received empty response from AI");
                            Log.w(TAG, "Empty response from API");
                        }
                    } else {
                        // Handle API error
                        String errorMsg = "Failed to get AI response";
                        if (response.body() != null && response.body().getError() != null) {
                            errorMsg = response.body().getError().getMessage();
                        } else if (response.errorBody() != null) {
                            try {
                                errorMsg = "Error: " + response.errorBody().string();
                            } catch (Exception e) {
                                errorMsg = "Error code: " + response.code();
                            }
                        }
                        errorMessage.setValue(errorMsg);
                        Log.e(TAG, "API error: " + errorMsg);
                        
                        // Fallback to mock response on error
                        String mockResponse = generateMockResponse(userMessage.trim());
                        repository.insertAIMessage("[Demo Mode] " + mockResponse);
                    }
                });
            }
            
            @Override
            public void onFailure(Call<ApiModels.ChatResponse> call, Throwable t) {
                getApplication().getMainExecutor().execute(() -> {
                    isLoading.setValue(false);
                    String errorMsg = "Network error: " + t.getMessage();
                    errorMessage.setValue(errorMsg);
                    Log.e(TAG, "API call failed", t);
                    
                    // Fallback to mock response on network failure
                    String mockResponse = generateMockResponse(userMessage.trim());
                    repository.insertAIMessage("[Demo Mode - Network Error] " + mockResponse);
                });
            }
        });
    }
    
    /**
     * Build conversation history for API request
     * Converts local messages to API message format
     */
    private List<ApiModels.Message> buildConversationHistory(List<Message> localMessages, String newUserMessage) {
        List<ApiModels.Message> conversation = new ArrayList<>();
        
        // Add system message to set context
        conversation.add(new ApiModels.Message(
            "system",
            "You are a helpful AI health assistant. Provide clear, concise, and helpful health advice. " +
            "Always remind users to consult with healthcare professionals for serious concerns. " +
            "Be empathetic and professional in your responses."
        ));
        
        // Add previous messages from conversation
        if (localMessages != null) {
            for (Message localMsg : localMessages) {
                String role = localMsg.isUser() ? "user" : "assistant";
                conversation.add(new ApiModels.Message(role, localMsg.getContent()));
            }
        }
        
        // Add the new user message
        conversation.add(new ApiModels.Message("user", newUserMessage));
        
        return conversation;
    }
    
    /**
     * Generate a mock AI response (fallback when API is not available)
     */
    private String generateMockResponse(String userMessage) {
        String lowerMessage = userMessage.toLowerCase();
        
        if (lowerMessage.contains("headache") || lowerMessage.contains("head")) {
            return "Headaches can have various causes. Common remedies include:\n\n" +
                   "• Rest in a quiet, dark room\n" +
                   "• Stay hydrated\n" +
                   "• Apply a cold or warm compress\n" +
                   "• Consider over-the-counter pain relievers\n\n" +
                   "If headaches persist or are severe, please consult a healthcare professional.";
        } else if (lowerMessage.contains("fever") || lowerMessage.contains("temperature")) {
            return "For fever management:\n\n" +
                   "• Rest and stay hydrated\n" +
                   "• Take over-the-counter fever reducers if needed\n" +
                   "• Monitor your temperature regularly\n" +
                   "• Seek medical attention if fever is high (>103°F) or persists\n\n" +
                   "If you have other symptoms, please describe them for better advice.";
        } else if (lowerMessage.contains("cough") || lowerMessage.contains("cold")) {
            return "For cough and cold symptoms:\n\n" +
                   "• Get plenty of rest\n" +
                   "• Drink warm fluids (tea, soup)\n" +
                   "• Use a humidifier\n" +
                   "• Consider cough drops or honey\n\n" +
                   "If symptoms worsen or persist beyond a week, consult a doctor.";
        } else {
            return "Thank you for your question. I understand you're asking about: \"" + userMessage + "\"\n\n" +
                   "For personalized health advice, please provide more details about:\n" +
                   "• Your symptoms\n" +
                   "• How long you've experienced them\n" +
                   "• Any other relevant information\n\n" +
                   "Note: This is a demo response. Please configure your OpenAI API key for real AI responses.";
        }
    }
    
    /**
     * Clear chat history
     */
    public void clearChat() {
        repository.clearChat();
        repository.startNewSession();
    }
    
    /**
     * Start a new chat session
     */
    public void startNewSession() {
        repository.startNewSession();
        messages = repository.getMessages();
    }
}