package com.rk202899.aivirtualdoctor.network;

import com.google.gson.annotations.SerializedName;

import java.util.List;

/**
 * API Models for OpenAI Chat API
 */
public class ApiModels {
    
    /**
     * Request model for OpenAI Chat API
     */
    public static class ChatRequest {
        @SerializedName("model")
        private String model;
        
        @SerializedName("messages")
        private List<Message> messages;
        
        @SerializedName("temperature")
        private double temperature;
        
        @SerializedName("max_tokens")
        private Integer maxTokens;
        
        public ChatRequest(String model, List<Message> messages, double temperature, Integer maxTokens) {
            this.model = model;
            this.messages = messages;
            this.temperature = temperature;
            this.maxTokens = maxTokens;
        }
        
        // Getters and setters
        public String getModel() {
            return model;
        }
        
        public void setModel(String model) {
            this.model = model;
        }
        
        public List<Message> getMessages() {
            return messages;
        }
        
        public void setMessages(List<Message> messages) {
            this.messages = messages;
        }
        
        public double getTemperature() {
            return temperature;
        }
        
        public void setTemperature(double temperature) {
            this.temperature = temperature;
        }
        
        public Integer getMaxTokens() {
            return maxTokens;
        }
        
        public void setMaxTokens(Integer maxTokens) {
            this.maxTokens = maxTokens;
        }
    }
    
    /**
     * Message in chat request
     */
    public static class Message {
        @SerializedName("role")
        private String role; // "user", "assistant", or "system"
        
        @SerializedName("content")
        private String content;
        
        public Message(String role, String content) {
            this.role = role;
            this.content = content;
        }
        
        public String getRole() {
            return role;
        }
        
        public void setRole(String role) {
            this.role = role;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
    }
    
    /**
     * Response model for OpenAI Chat API
     */
    public static class ChatResponse {
        @SerializedName("id")
        private String id;
        
        @SerializedName("object")
        private String object;
        
        @SerializedName("created")
        private long created;
        
        @SerializedName("model")
        private String model;
        
        @SerializedName("choices")
        private List<Choice> choices;
        
        @SerializedName("usage")
        private Usage usage;
        
        @SerializedName("error")
        private Error error;
        
        // Getters and setters
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public String getObject() {
            return object;
        }
        
        public void setObject(String object) {
            this.object = object;
        }
        
        public long getCreated() {
            return created;
        }
        
        public void setCreated(long created) {
            this.created = created;
        }
        
        public String getModel() {
            return model;
        }
        
        public void setModel(String model) {
            this.model = model;
        }
        
        public List<Choice> getChoices() {
            return choices;
        }
        
        public void setChoices(List<Choice> choices) {
            this.choices = choices;
        }
        
        public Usage getUsage() {
            return usage;
        }
        
        public void setUsage(Usage usage) {
            this.usage = usage;
        }
        
        public Error getError() {
            return error;
        }
        
        public void setError(Error error) {
            this.error = error;
        }
        
        public String getContent() {
            if (choices != null && !choices.isEmpty() && choices.get(0).getMessage() != null) {
                return choices.get(0).getMessage().getContent();
            }
            return null;
        }
    }
    
    /**
     * Choice in chat response
     */
    public static class Choice {
        @SerializedName("index")
        private int index;
        
        @SerializedName("message")
        private Message message;
        
        @SerializedName("finish_reason")
        private String finishReason;
        
        public int getIndex() {
            return index;
        }
        
        public void setIndex(int index) {
            this.index = index;
        }
        
        public Message getMessage() {
            return message;
        }
        
        public void setMessage(Message message) {
            this.message = message;
        }
        
        public String getFinishReason() {
            return finishReason;
        }
        
        public void setFinishReason(String finishReason) {
            this.finishReason = finishReason;
        }
    }
    
    /**
     * Usage information
     */
    public static class Usage {
        @SerializedName("prompt_tokens")
        private int promptTokens;
        
        @SerializedName("completion_tokens")
        private int completionTokens;
        
        @SerializedName("total_tokens")
        private int totalTokens;
        
        public int getPromptTokens() {
            return promptTokens;
        }
        
        public void setPromptTokens(int promptTokens) {
            this.promptTokens = promptTokens;
        }
        
        public int getCompletionTokens() {
            return completionTokens;
        }
        
        public void setCompletionTokens(int completionTokens) {
            this.completionTokens = completionTokens;
        }
        
        public int getTotalTokens() {
            return totalTokens;
        }
        
        public void setTotalTokens(int totalTokens) {
            this.totalTokens = totalTokens;
        }
    }
    
    /**
     * Error response
     */
    public static class Error {
        @SerializedName("message")
        private String message;
        
        @SerializedName("type")
        private String type;
        
        @SerializedName("code")
        private String code;
        
        public String getMessage() {
            return message;
        }
        
        public void setMessage(String message) {
            this.message = message;
        }
        
        public String getType() {
            return type;
        }
        
        public void setType(String type) {
            this.type = type;
        }
        
        public String getCode() {
            return code;
        }
        
        public void setCode(String code) {
            this.code = code;
        }
    }
}
