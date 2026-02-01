package com.rk202899.aivirtualdoctor.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.DiffUtil;
import androidx.recyclerview.widget.ListAdapter;
import androidx.recyclerview.widget.RecyclerView;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.model.Message;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/**
 * Adapter for chat messages RecyclerView
 * Displays user and AI messages with different layouts
 */
public class ChatAdapter extends ListAdapter<Message, ChatAdapter.MessageViewHolder> {
    
    private static final DiffUtil.ItemCallback<Message> DIFF_CALLBACK = new DiffUtil.ItemCallback<Message>() {
        @Override
        public boolean areItemsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
            return oldItem.getId() == newItem.getId();
        }
        
        @Override
        public boolean areContentsTheSame(@NonNull Message oldItem, @NonNull Message newItem) {
            return oldItem.getContent().equals(newItem.getContent()) &&
                   oldItem.isUser() == newItem.isUser() &&
                   oldItem.getTimestamp().equals(newItem.getTimestamp());
        }
    };
    
    public ChatAdapter() {
        super(DIFF_CALLBACK);
    }
    
    @Override
    public int getItemViewType(int position) {
        Message message = getItem(position);
        return message.isUser() ? 0 : 1; // 0 = user message, 1 = AI message
    }
    
    @NonNull
    @Override
    public MessageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        LayoutInflater inflater = LayoutInflater.from(parent.getContext());
        
        if (viewType == 0) {
            // User message layout
            View view = inflater.inflate(R.layout.item_message_user, parent, false);
            return new MessageViewHolder(view, true);
        } else {
            // AI message layout
            View view = inflater.inflate(R.layout.item_message_ai, parent, false);
            return new MessageViewHolder(view, false);
        }
    }
    
    @Override
    public void onBindViewHolder(@NonNull MessageViewHolder holder, int position) {
        Message message = getItem(position);
        holder.bind(message);
    }
    
    static class MessageViewHolder extends RecyclerView.ViewHolder {
        private TextView tvMessage;
        private TextView tvTimestamp;
        private boolean isUser;
        
        public MessageViewHolder(@NonNull View itemView, boolean isUser) {
            super(itemView);
            this.isUser = isUser;
            tvMessage = itemView.findViewById(R.id.tvMessage);
            tvTimestamp = itemView.findViewById(R.id.tvTimestamp);
        }
        
        public void bind(Message message) {
            tvMessage.setText(message.getContent());
            
            // Format timestamp
            SimpleDateFormat sdf = new SimpleDateFormat("hh:mm a", Locale.getDefault());
            String timeString = sdf.format(message.getTimestamp());
            tvTimestamp.setText(timeString);
        }
    }
}
