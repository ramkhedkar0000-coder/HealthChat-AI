package com.rk202899.aivirtualdoctor.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.ui.fragments.OnboardingFragment;

import java.util.List;

/**
 * Adapter for onboarding ViewPager2
 */
public class OnboardingAdapter extends RecyclerView.Adapter<OnboardingAdapter.OnboardingViewHolder> {
    
    private final List<OnboardingFragment.OnboardingPage> pages;
    
    public OnboardingAdapter(List<OnboardingFragment.OnboardingPage> pages) {
        this.pages = pages;
    }
    
    @NonNull
    @Override
    public OnboardingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_onboarding_page, parent, false);
        return new OnboardingViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull OnboardingViewHolder holder, int position) {
        OnboardingFragment.OnboardingPage page = pages.get(position);
        holder.bind(page);
    }
    
    @Override
    public int getItemCount() {
        return pages.size();
    }
    
    static class OnboardingViewHolder extends RecyclerView.ViewHolder {
        private final ImageView ivIllustration;
        private final TextView tvTitle;
        private final TextView tvDescription;
        
        public OnboardingViewHolder(@NonNull View itemView) {
            super(itemView);
            ivIllustration = itemView.findViewById(R.id.ivIllustration);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvDescription = itemView.findViewById(R.id.tvDescription);
        }
        
        public void bind(OnboardingFragment.OnboardingPage page) {
            ivIllustration.setImageResource(page.getIconRes());
            tvTitle.setText(page.getTitleRes());
            tvDescription.setText(page.getDescriptionRes());
        }
    }
}
