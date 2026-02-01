package com.rk202899.aivirtualdoctor.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.ui.fragments.HealthTipsFragment;

import java.util.List;

/**
 * Adapter for health tips RecyclerView
 */
public class HealthTipsAdapter extends RecyclerView.Adapter<HealthTipsAdapter.HealthTipViewHolder> {
    
    private final List<HealthTipsFragment.HealthTip> tips;
    
    public HealthTipsAdapter(List<HealthTipsFragment.HealthTip> tips) {
        this.tips = tips;
    }
    
    @NonNull
    @Override
    public HealthTipViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
            .inflate(R.layout.item_health_tip, parent, false);
        return new HealthTipViewHolder(view);
    }
    
    @Override
    public void onBindViewHolder(@NonNull HealthTipViewHolder holder, int position) {
        HealthTipsFragment.HealthTip tip = tips.get(position);
        holder.bind(tip);
    }
    
    @Override
    public int getItemCount() {
        return tips.size();
    }
    
    static class HealthTipViewHolder extends RecyclerView.ViewHolder {
        private final TextView tvTipTitle;
        private final TextView tvTipContent;
        
        public HealthTipViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTipTitle = itemView.findViewById(R.id.tvTipTitle);
            tvTipContent = itemView.findViewById(R.id.tvTipContent);
        }
        
        public void bind(HealthTipsFragment.HealthTip tip) {
            tvTipTitle.setText(tip.getTitle());
            tvTipContent.setText(tip.getContent());
        }
    }
}
