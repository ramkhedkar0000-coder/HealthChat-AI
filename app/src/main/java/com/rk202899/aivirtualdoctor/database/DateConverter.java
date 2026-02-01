package com.rk202899.aivirtualdoctor.database;

import androidx.room.TypeConverter;

import java.util.Date;

/**
 * Type converter for Room database
 * Converts Date objects to/from Long for storage
 */
public class DateConverter {
    
    @TypeConverter
    public static Date fromTimestamp(Long value) {
        return value == null ? null : new Date(value);
    }
    
    @TypeConverter
    public static Long dateToTimestamp(Date date) {
        return date == null ? null : date.getTime();
    }
}
