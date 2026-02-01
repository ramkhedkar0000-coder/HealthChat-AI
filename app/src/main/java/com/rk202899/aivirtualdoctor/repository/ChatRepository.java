package com.rk202899.aivirtualdoctor.repository;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import com.rk202899.aivirtualdoctor.database.AppDatabase;
import com.rk202899.aivirtualdoctor.database.ChatDao;
import com.rk202899.aivirtualdoctor.model.Message;

import java.util.List;
import java.util.UUID;

/**
 * Repository for chat operations
 * Abstracts data sources and provides a clean API for ViewModels
 */
public class ChatRepository {
    
    private ChatDao chatDao;
    private LiveData<List<Message>> messages;
    private String currentSessionId;
    private com.rk202899.aivirtualdoctor.service.DatabaseService databaseService;
    
    public ChatRepository(Application application) {
        AppDatabase database = AppDatabase.getInstance(application);
        chatDao = database.chatDao();
        
        // Generate a new session ID for this chat
        currentSessionId = UUID.randomUUID().toString();
        messages = chatDao.getMessagesBySession(currentSessionId);
        
        // Initialize DatabaseService
        databaseService = new com.rk202899.aivirtualdoctor.service.DatabaseService(application);
    }
    
    /**
     * Get messages for current session
     */
    public LiveData<List<Message>> getMessages() {
        return messages;
    }
    
    /**
     * Get current session ID
     */
    public String getCurrentSessionId() {
        return currentSessionId;
    }
    
    /**
     * Start a new chat session
     */
    public void startNewSession() {
        currentSessionId = UUID.randomUUID().toString();
        messages = chatDao.getMessagesBySession(currentSessionId);
    }
    
    /**
     * Insert a user message
     */
    public void insertUserMessage(String content) {
        Message message = new Message(content, true, currentSessionId);
        new InsertMessageAsyncTask(chatDao).execute(message);
        
        // Sync to Supabase
        databaseService.saveMessage(content, true, currentSessionId, new com.rk202899.aivirtualdoctor.service.DatabaseService.DataCallback<com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseMessage>() {
            @Override
            public void onSuccess(com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseMessage data) {
                android.util.Log.d("ChatRepository", "User message synced to Supabase");
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("ChatRepository", "Failed to sync user message: " + error);
            }
        });
    }
    
    /**
     * Insert an AI response
     */
    public void insertAIMessage(String content) {
        Message message = new Message(content, false, currentSessionId);
        new InsertMessageAsyncTask(chatDao).execute(message);
        
        // Sync to Supabase
        databaseService.saveMessage(content, false, currentSessionId, new com.rk202899.aivirtualdoctor.service.DatabaseService.DataCallback<com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseMessage>() {
            @Override
            public void onSuccess(com.rk202899.aivirtualdoctor.network.SupabaseModels.SupabaseMessage data) {
                android.util.Log.d("ChatRepository", "AI message synced to Supabase");
            }
            
            @Override
            public void onError(String error) {
                android.util.Log.e("ChatRepository", "Failed to sync AI message: " + error);
            }
        });
    }
    
    /**
     * Delete all messages in current session
     */
    public void clearChat() {
        new DeleteSessionAsyncTask(chatDao).execute(currentSessionId);
    }
    
    /**
     * AsyncTask to insert message in background
     */
    private static class InsertMessageAsyncTask extends AsyncTask<Message, Void, Void> {
        private ChatDao chatDao;
        
        InsertMessageAsyncTask(ChatDao chatDao) {
            this.chatDao = chatDao;
        }
        
        @Override
        protected Void doInBackground(Message... messages) {
            chatDao.insertMessage(messages[0]);
            return null;
        }
    }
    
    /**
     * AsyncTask to delete session messages in background
     */
    private static class DeleteSessionAsyncTask extends AsyncTask<String, Void, Void> {
        private ChatDao chatDao;
        
        DeleteSessionAsyncTask(ChatDao chatDao) {
            this.chatDao = chatDao;
        }
        
        @Override
        protected Void doInBackground(String... sessionIds) {
            chatDao.deleteSessionMessages(sessionIds[0]);
            return null;
        }
    }
}
