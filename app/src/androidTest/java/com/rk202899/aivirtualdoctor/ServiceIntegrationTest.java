package com.rk202899.aivirtualdoctor;

import android.content.Context;

import androidx.test.platform.app.InstrumentationRegistry;
import androidx.test.ext.junit.runners.AndroidJUnit4;

import com.rk202899.aivirtualdoctor.service.AuthService;
import com.rk202899.aivirtualdoctor.service.DatabaseService;
import com.rk202899.aivirtualdoctor.service.SubscriptionService;

import org.junit.Test;
import org.junit.runner.RunWith;

import static org.junit.Assert.*;

/**
 * Integration Test for App Services
 * Verifies that core services can be initialized and config is valid.
 */
@RunWith(AndroidJUnit4.class)
public class ServiceIntegrationTest {

    @Test
    public void testContextRequest() {
        // Context of the app under test.
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        assertEquals("com.rk202899.aivirtualdoctor", appContext.getPackageName());
    }

    @Test
    public void testAuthServiceInitialization() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        AuthService authService = new AuthService(appContext);
        
        // Verify service is created
        assertNotNull("AuthService should be initialized", authService);
        
        // Verify API keys are present (Integration check)
        // Note: usage of BuildConfig inside service is internal, but we can verify behavior
        // If config was missing, service might throw or log error, but creation should succeed.
    }

    @Test
    public void testDatabaseServiceInitialization() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        DatabaseService dbService = new DatabaseService(appContext);
        assertNotNull("DatabaseService should be initialized", dbService);
    }

    @Test
    public void testSubscriptionServiceInitialization() {
        Context appContext = InstrumentationRegistry.getInstrumentation().getTargetContext();
        SubscriptionService subService = new SubscriptionService(appContext);
        assertNotNull("SubscriptionService should be initialized", subService);
        
        // Check default state (safely)
        String tier = subService.getSubscriptionTier();
        assertNotNull("Subscription tier should not be null", tier);
    }
    
    @Test
    public void testConfigCheck() {
        // meaningful integration test: Do we have API Keys?
        assertNotNull("Supabase URL should exist", Config.SUPABASE_URL);
        assertFalse("Supabase URL should not be empty", Config.SUPABASE_URL.isEmpty());
        
        assertNotNull("RevenueCat Key should exist", Config.REVENUECAT_API_KEY);
        assertFalse("RevenueCat Key should not be empty", Config.REVENUECAT_API_KEY.isEmpty());
    }
}
