package com.rk202899.aivirtualdoctor.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;
import androidx.room.TypeConverters;

import com.rk202899.aivirtualdoctor.model.Message;

/**
 * Room Database class
 * Main database for the app
 */
@Database(entities = {Message.class}, version = 1, exportSchema = false)
@TypeConverters(DateConverter.class)
public abstract class AppDatabase extends RoomDatabase {
    
    private static AppDatabase instance;
    
    /**
     * Get the DAO for messages
     */
    public abstract ChatDao chatDao();
    
    /**
     * Get singleton instance of the database
     */
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                context.getApplicationContext(),
                AppDatabase.class,
                "healthchat_database"
            )
            .fallbackToDestructiveMigration() // For development - removes data on schema change
            .build();
        }
        return instance;
    }
}
