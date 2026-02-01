package com.rk202899.aivirtualdoctor;

/**
 * Configuration class for API keys and environment variables
 * 
 * IMPORTANT: Never commit actual API keys to git!
 * 
 * For now, we'll use placeholder values. Later, you'll need to:
 * 1. Create a .env file in the project root
 * 2. Add your actual keys there
 * 3. Use a library like BuildConfig or gradle.properties to load them
 * 
 * For production, consider using:
 * - BuildConfig fields (set via gradle.properties)
 * - Android Keystore for sensitive data
 * - Remote config services
 */
public class Config {
    
    // Supabase Configuration
    public static final String SUPABASE_URL = BuildConfig.SUPABASE_URL;
    public static final String SUPABASE_ANON_KEY = BuildConfig.SUPABASE_ANON_KEY;
    
    // OpenAI API Key (for AI chat feature)
    public static final String OPENAI_API_KEY = BuildConfig.OPENAI_API_KEY;
    
    // RevenueCat Configuration
    public static final String REVENUECAT_API_KEY = BuildConfig.REVENUECAT_API_KEY;
    
    // App Configuration
    public static final String APP_NAME = "HealthChat AI";
    public static final String APP_VERSION = "1.0.0";
    public static final String APP_INFO = "HealthChat AI - Your AI Health Assistant";
    
    // API Configuration
    public static final String OPENAI_BASE_URL = "https://api.openai.com/";
    
    // Feature Flags
    public static final boolean ENABLE_ANALYTICS = false; // Set to true when ready
    public static final boolean ENABLE_CRASH_REPORTING = false; // Set to true when ready
    
    private Config() {
        // Prevent instantiation
    }
}
