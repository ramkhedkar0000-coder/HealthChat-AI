package com.rk202899.aivirtualdoctor.service;

import android.content.Context;
import android.util.Log;

import androidx.annotation.NonNull;

import com.revenuecat.purchases.CustomerInfo;
import com.revenuecat.purchases.EntitlementInfo;
import com.revenuecat.purchases.Purchases;
import com.revenuecat.purchases.PurchasesError;
import com.revenuecat.purchases.interfaces.ReceiveCustomerInfoCallback;

import com.rk202899.aivirtualdoctor.Config;
import com.rk202899.aivirtualdoctor.utils.PreferencesManager;

/**
 * Subscription Service
 * Manages subscription status using RevenueCat
 */
public class SubscriptionService {
    
    private static final String TAG = "SubscriptionService";
    private static final String ENTITLEMENT_ID = "HealthChat Pro"; // Must match RevenueCat Entitlement ID
    
    private final PreferencesManager preferencesManager;
    
    public SubscriptionService(Context context) {
        preferencesManager = new PreferencesManager(context);
        refreshSubscriptionStatus();
    }
    
    /**
     * Check if user has active subscription
     * Checks local cache first, then can be updated by refreshSubscriptionStatus
     */
    public boolean isSubscribed() {
        return preferencesManager.getSubscriptionStatus().equals("pro");
    }
    
    /**
     * Refresh status from RevenueCat
     */
    public void refreshSubscriptionStatus() {
        if (!isRevenueCatConfigured()) return;

        Purchases.getSharedInstance().getCustomerInfo(new ReceiveCustomerInfoCallback() {
            @Override
            public void onReceived(@NonNull CustomerInfo customerInfo) {
                updateLocalStatus(customerInfo);
            }

            @Override
            public void onError(@NonNull PurchasesError error) {
                Log.e(TAG, "Error fetching customer info: " + error.getMessage());
            }
        });
    }

    private void updateLocalStatus(CustomerInfo customerInfo) {
        EntitlementInfo entitlement = customerInfo.getEntitlements().get(ENTITLEMENT_ID);
        boolean isActive = entitlement != null && entitlement.isActive();
        
        preferencesManager.saveSubscriptionStatus(isActive ? "pro" : "free");
        Log.d(TAG, "Subscription status updated: " + (isActive ? "PRO" : "FREE"));
    }
    
    /**
     * Get active tier name
     */
    public String getSubscriptionTier() {
        return isSubscribed() ? "Pro" : "Free";
    }

    /**
     * Restore purchases
     */
    public void restorePurchases(RestoreCallback callback) {
        if (!isRevenueCatConfigured()) {
            callback.onError("RevenueCat not configured");
            return;
        }
        
        Purchases.getSharedInstance().restorePurchases(new ReceiveCustomerInfoCallback() {
            @Override
            public void onReceived(@NonNull CustomerInfo customerInfo) {
                updateLocalStatus(customerInfo);
                callback.onSuccess();
            }

            @Override
            public void onError(@NonNull PurchasesError error) {
                callback.onError(error.getMessage());
            }
        });
    }
    
    public boolean isFeatureAvailable(String feature) {
        if ("chat".equals(feature) || "health_tips".equals(feature)) {
            return true;
        }
        if ("symptom_checker".equals(feature) || "unlimited_chat".equals(feature)) {
            return isSubscribed();
        }
        return true;
    }

    private boolean isRevenueCatConfigured() {
        String apiKey = Config.REVENUECAT_API_KEY;
        return apiKey != null && !apiKey.isEmpty() && !apiKey.contains("RevenueCat API Key");
    }
    
    public interface RestoreCallback {
        void onSuccess();
        void onError(String error);
    }
}
