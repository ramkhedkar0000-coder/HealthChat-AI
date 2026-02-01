package com.rk202899.aivirtualdoctor.network;

import com.google.gson.annotations.SerializedName;

import java.util.Date;

/**
 * Supabase API Models
 */
public class SupabaseModels {
    
    /**
     * Authentication Request
     */
    public static class SupabaseAuthRequest {
        @SerializedName("email")
        private String email;
        
        @SerializedName("password")
        private String password;
        
        public SupabaseAuthRequest(String email, String password) {
            this.email = email;
            this.password = password;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getPassword() {
            return password;
        }
        
        public void setPassword(String password) {
            this.password = password;
        }
    }
    
    /**
     * Password Reset Request
     */
    public static class SupabasePasswordResetRequest {
        @SerializedName("email")
        private String email;
        
        public SupabasePasswordResetRequest(String email) {
            this.email = email;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
    }
    
    /**
     * Authentication Response
     */
    public static class SupabaseAuthResponse {
        @SerializedName("access_token")
        private String accessToken;
        
        @SerializedName("token_type")
        private String tokenType;
        
        @SerializedName("expires_in")
        private long expiresIn;
        
        @SerializedName("refresh_token")
        private String refreshToken;
        
        @SerializedName("user")
        private SupabaseUser user;
        
        @SerializedName("error")
        private String error;
        
        @SerializedName("error_description")
        private String errorDescription;
        
        public String getAccessToken() {
            return accessToken;
        }
        
        public void setAccessToken(String accessToken) {
            this.accessToken = accessToken;
        }
        
        public String getTokenType() {
            return tokenType;
        }
        
        public void setTokenType(String tokenType) {
            this.tokenType = tokenType;
        }
        
        public long getExpiresIn() {
            return expiresIn;
        }
        
        public void setExpiresIn(long expiresIn) {
            this.expiresIn = expiresIn;
        }
        
        public String getRefreshToken() {
            return refreshToken;
        }
        
        public void setRefreshToken(String refreshToken) {
            this.refreshToken = refreshToken;
        }
        
        public SupabaseUser getUser() {
            return user;
        }
        
        public void setUser(SupabaseUser user) {
            this.user = user;
        }
        
        public String getError() {
            return error;
        }
        
        public void setError(String error) {
            this.error = error;
        }
        
        public String getErrorDescription() {
            return errorDescription;
        }
        
        public void setErrorDescription(String errorDescription) {
            this.errorDescription = errorDescription;
        }
    }
    
    /**
     * Supabase User
     */
    public static class SupabaseUser {
        @SerializedName("id")
        private String id;
        
        @SerializedName("email")
        private String email;
        
        @SerializedName("created_at")
        private String createdAt;
        
        public String getId() {
            return id;
        }
        
        public void setId(String id) {
            this.id = id;
        }
        
        public String getEmail() {
            return email;
        }
        
        public void setEmail(String email) {
            this.email = email;
        }
        
        public String getCreatedAt() {
            return createdAt;
        }
        
        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }
    }
    
    /**
     * Supabase Message (for database sync)
     */
    public static class SupabaseMessage {
        @SerializedName("id")
        private Long id;
        
        @SerializedName("user_id")
        private String userId;
        
        @SerializedName("content")
        private String content;
        
        @SerializedName("is_user")
        private Boolean isUser;
        
        @SerializedName("timestamp")
        private String timestamp;
        
        @SerializedName("chat_session_id")
        private String chatSessionId;
        
        @SerializedName("created_at")
        private String createdAt;
        
        public Long getId() {
            return id;
        }
        
        public void setId(Long id) {
            this.id = id;
        }
        
        public String getUserId() {
            return userId;
        }
        
        public void setUserId(String userId) {
            this.userId = userId;
        }
        
        public String getContent() {
            return content;
        }
        
        public void setContent(String content) {
            this.content = content;
        }
        
        public Boolean getIsUser() {
            return isUser;
        }
        
        public void setIsUser(Boolean isUser) {
            this.isUser = isUser;
        }
        
        public String getTimestamp() {
            return timestamp;
        }
        
        public void setTimestamp(String timestamp) {
            this.timestamp = timestamp;
        }
        
        public String getChatSessionId() {
            return chatSessionId;
        }
        
        public void setChatSessionId(String chatSessionId) {
            this.chatSessionId = chatSessionId;
        }
        
        public String getCreatedAt() {
            return createdAt;
        }
        
        public void setCreatedAt(String createdAt) {
            this.createdAt = createdAt;
        }
    }
    /**
     * Health Record Model
     */
    public static class HealthRecord {
        @SerializedName("id")
        private Long id;
        
        @SerializedName("user_id")
        private String userId;
        
        @SerializedName("title")
        private String title;
        
        @SerializedName("description")
        private String description;
        
        @SerializedName("record_date")
        private String recordDate;
        
        @SerializedName("created_at")
        private String createdAt;
        
        public Long getId() { return id; }
        public void setId(Long id) { this.id = id; }
        
        public String getUserId() { return userId; }
        public void setUserId(String userId) { this.userId = userId; }
        
        public String getTitle() { return title; }
        public void setTitle(String title) { this.title = title; }
        
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }
        
        public String getRecordDate() { return recordDate; }
        public void setRecordDate(String recordDate) { this.recordDate = recordDate; }
        
        public String getCreatedAt() { return createdAt; }
        public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
    }
}
