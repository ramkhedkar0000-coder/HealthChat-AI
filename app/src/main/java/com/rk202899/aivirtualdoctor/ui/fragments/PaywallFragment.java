package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.android.billingclient.api.Purchase;
import com.revenuecat.purchases.CustomerInfo;
import com.revenuecat.purchases.Offerings;
import com.revenuecat.purchases.Package;
import com.revenuecat.purchases.Purchases;
import com.revenuecat.purchases.PurchasesError;
import com.revenuecat.purchases.interfaces.PurchaseCallback;
import com.revenuecat.purchases.interfaces.ReceiveOfferingsCallback;
import com.revenuecat.purchases.models.StoreTransaction;
import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.FragmentPaywallBinding;
import com.rk202899.aivirtualdoctor.service.SubscriptionService;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;

public class PaywallFragment extends Fragment {
    
    private static final String TAG = "PaywallFragment";
    private FragmentPaywallBinding binding;
    private SubscriptionService subscriptionService;
    private Package selectedPackage;
    private Package monthlyPackage;
    private Package yearlyPackage;
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentPaywallBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        subscriptionService = new SubscriptionService(requireContext());
        fetchOfferings();
        
        // Listeners
        binding.cardYearly.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            selectPackage(yearlyPackage);
        });
        
        binding.cardMonthly.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            selectPackage(monthlyPackage);
        });
        
        binding.btnSubscribe.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            initiatePurchase();
        });
        
        binding.tvRestorePurchases.setOnClickListener(v -> {
            HapticFeedbackHelper.performSelection(v);
            restorePurchases();
        });
    }
    
    private void fetchOfferings() {
        binding.btnSubscribe.setEnabled(false);
        binding.btnSubscribe.setText("Loading...");
        
        Purchases.getSharedInstance().getOfferings(new ReceiveOfferingsCallback() {
            @Override
            public void onReceived(@NonNull Offerings offerings) {
                if (offerings.getCurrent() != null) {
                    monthlyPackage = offerings.getCurrent().getMonthly();
                    yearlyPackage = offerings.getCurrent().getAnnual();
                    
                    if (monthlyPackage != null) {
                        binding.tvMonthlyPrice.setText(monthlyPackage.getProduct().getPrice().getFormatted());
                    }
                    if (yearlyPackage != null) {
                        binding.tvYearlyPrice.setText(yearlyPackage.getProduct().getPrice().getFormatted());
                    }
                    
                    // Default selection
                    selectPackage(monthlyPackage);
                    binding.btnSubscribe.setEnabled(true);
                    binding.btnSubscribe.setText(R.string.subscribe);
                } else {
                    showError("No offerings available");
                }
            }
            
            @Override
            public void onError(@NonNull PurchasesError error) {
                showError("Failed to load offerings: " + error.getMessage());
            }
        });
    }
    
    private void selectPackage(Package pkg) {
        if (pkg == null) return;
        selectedPackage = pkg;
        
        boolean isYearly = pkg.equals(yearlyPackage);
        
        binding.cardYearly.setCardElevation(isYearly ? 8f : 2f);
        binding.cardMonthly.setCardElevation(isYearly ? 2f : 8f);
        
        binding.cardYearly.setStrokeWidth(isYearly ? 4 : 0);
        binding.cardMonthly.setStrokeWidth(isYearly ? 0 : 4);
        
        int primaryColor = getResources().getColor(R.color.primary, null);
        binding.cardYearly.setStrokeColor(isYearly ? primaryColor : 0);
        binding.cardMonthly.setStrokeColor(isYearly ? 0 : primaryColor);
    }
    
    private void initiatePurchase() {
        if (selectedPackage == null) return;
        
        binding.btnSubscribe.setEnabled(false);
        Purchases.getSharedInstance().purchasePackage(requireActivity(), selectedPackage, new PurchaseCallback() {
            @Override
            public void onCompleted(@NonNull StoreTransaction storeTransaction, @NonNull CustomerInfo customerInfo) {
                binding.btnSubscribe.setEnabled(true);
                if (customerInfo.getEntitlements().get("HealthChat Pro") != null && 
                    customerInfo.getEntitlements().get("HealthChat Pro").isActive()) {
                    
                    subscriptionService.refreshSubscriptionStatus();
                    Toast.makeText(requireContext(), "Welcome to Pro!", Toast.LENGTH_LONG).show();
                    
                    // Go back
                    androidx.navigation.Navigation.findNavController(requireView()).popBackStack();
                }
            }
            
            @Override
            public void onError(@NonNull PurchasesError error, boolean userCancelled) {
                binding.btnSubscribe.setEnabled(true);
                if (!userCancelled) {
                    showError("Purchase failed: " + error.getMessage());
                }
            }
        });
    }
    
    private void restorePurchases() {
        binding.tvRestorePurchases.setEnabled(false);
        subscriptionService.restorePurchases(new SubscriptionService.RestoreCallback() {
            @Override
            public void onSuccess() {
                binding.tvRestorePurchases.setEnabled(true);
                Toast.makeText(requireContext(), "Purchases restored", Toast.LENGTH_SHORT).show();
                if (subscriptionService.isSubscribed()) {
                    androidx.navigation.Navigation.findNavController(requireView()).popBackStack();
                }
            }
            
            @Override
            public void onError(String error) {
                binding.tvRestorePurchases.setEnabled(true);
                showError(error);
            }
        });
    }
    
    private void showError(String message) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_LONG).show();
        Log.e(TAG, message);
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
