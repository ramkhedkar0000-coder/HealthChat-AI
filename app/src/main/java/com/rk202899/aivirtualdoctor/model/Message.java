package com.rk202899.aivirtualdoctor.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.TypeConverters;

import com.rk202899.aivirtualdoctor.database.DateConverter;

import java.util.Date;

/**
 * Message entity for Room database
 * Represents a chat message (either user or AI)
 */
@Entity(tableName = "messages")
@TypeConverters(DateConverter.class)
public class Message {
    
    @PrimaryKey(autoGenerate = true)
    private long id;
    
    private String content; // Message text
    private boolean isUser; // true if from user, false if from AI
    private Date timestamp; // When the message was sent
    private String chatSessionId; // Group messages by session
    
    // Default constructor
    public Message() {
        this.timestamp = new Date();
    }
    
    // Constructor for creating new messages
    public Message(String content, boolean isUser, String chatSessionId) {
        this.content = content;
        this.isUser = isUser;
        this.chatSessionId = chatSessionId;
        this.timestamp = new Date();
    }
    
    // Getters and Setters
    public long getId() {
        return id;
    }
    
    public void setId(long id) {
        this.id = id;
    }
    
    public String getContent() {
        return content;
    }
    
    public void setContent(String content) {
        this.content = content;
    }
    
    public boolean isUser() {
        return isUser;
    }
    
    public void setUser(boolean user) {
        isUser = user;
    }
    
    public Date getTimestamp() {
        return timestamp;
    }
    
    public void setTimestamp(Date timestamp) {
        this.timestamp = timestamp;
    }
    
    public String getChatSessionId() {
        return chatSessionId;
    }
    
    public void setChatSessionId(String chatSessionId) {
        this.chatSessionId = chatSessionId;
    }
}
