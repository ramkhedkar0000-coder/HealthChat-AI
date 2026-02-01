package com.rk202899.aivirtualdoctor.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.rk202899.aivirtualdoctor.model.Message;

import java.util.List;

/**
 * Data Access Object for Message entity
 * Provides methods to interact with the messages table
 */
@Dao
public interface ChatDao {
    
    /**
     * Get all messages for a specific chat session
     */
    @Query("SELECT * FROM messages WHERE chatSessionId = :sessionId ORDER BY timestamp ASC")
    LiveData<List<Message>> getMessagesBySession(String sessionId);
    
    /**
     * Get all messages for a specific chat session (non-LiveData for one-time queries)
     */
    @Query("SELECT * FROM messages WHERE chatSessionId = :sessionId ORDER BY timestamp ASC")
    List<Message> getMessagesBySessionSync(String sessionId);
    
    /**
     * Get all messages (for debugging/admin purposes)
     */
    @Query("SELECT * FROM messages ORDER BY timestamp DESC")
    LiveData<List<Message>> getAllMessages();
    
    /**
     * Insert a new message
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMessage(Message message);
    
    /**
     * Insert multiple messages
     */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertMessages(List<Message> messages);
    
    /**
     * Delete a message
     */
    @Delete
    void deleteMessage(Message message);
    
    /**
     * Delete all messages for a session
     */
    @Query("DELETE FROM messages WHERE chatSessionId = :sessionId")
    void deleteSessionMessages(String sessionId);
    
    /**
     * Delete all messages
     */
    @Query("DELETE FROM messages")
    void deleteAllMessages();
    
    /**
     * Get message count for a session
     */
    @Query("SELECT COUNT(*) FROM messages WHERE chatSessionId = :sessionId")
    int getMessageCount(String sessionId);
}
