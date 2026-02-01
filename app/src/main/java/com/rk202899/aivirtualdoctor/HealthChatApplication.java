package com.rk202899.aivirtualdoctor;

import android.app.Application;

/**
 * Application class for HealthChat AI
 * This is initialized when the app starts and can be used for:
 * - Initializing libraries (Room, Retrofit, etc.)
 * - Setting up dependency injection
 * - Global app configuration
 */

import com.revenuecat.purchases.Purchases;
import com.revenuecat.purchases.PurchasesConfiguration;
import com.revenuecat.purchases.LogLevel;

/**
 * Application class for HealthChat AI
 * This is initialized when the app starts.
 */
public class HealthChatApplication extends Application {
    
    @Override
    public void onCreate() {
        super.onCreate();
        
        // Initialize RevenueCat
        Purchases.setLogLevel(LogLevel.DEBUG);
        PurchasesConfiguration purchasesConfiguration = new PurchasesConfiguration.Builder(this, Config.REVENUECAT_API_KEY)
            .build();
        Purchases.configure(purchasesConfiguration);
    }
}
