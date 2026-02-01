package com.rk202899.aivirtualdoctor.ui.fragments;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.LayoutInflater;
import android.view.Menu;
import android.view.MenuInflater;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.rk202899.aivirtualdoctor.R;
import com.rk202899.aivirtualdoctor.databinding.FragmentChatBinding;
import com.rk202899.aivirtualdoctor.model.Message;
import com.rk202899.aivirtualdoctor.ui.adapters.ChatAdapter;
import com.rk202899.aivirtualdoctor.utils.HapticFeedbackHelper;
import com.rk202899.aivirtualdoctor.utils.NetworkUtils;
import com.rk202899.aivirtualdoctor.viewmodel.ChatViewModel;

import java.util.List;

/**
 * Chat Fragment - Main chat interface
 * Users can ask health questions and get AI responses
 */
public class ChatFragment extends Fragment {
    
    private ChatViewModel viewModel;
    private FragmentChatBinding binding;
    private ChatAdapter adapter;
    
    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setHasOptionsMenu(true);
    }
    
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentChatBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }
    
    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        // Initialize ViewModel
        viewModel = new ViewModelProvider(this).get(ChatViewModel.class);
        
        // Initialize views
        adapter = new ChatAdapter();
        binding.rvMessages.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.rvMessages.setAdapter(adapter);
        
        // Scroll to bottom when new message is added
        adapter.registerAdapterDataObserver(new RecyclerView.AdapterDataObserver() {
            @Override
            public void onItemRangeInserted(int positionStart, int itemCount) {
                super.onItemRangeInserted(positionStart, itemCount);
                if (positionStart == adapter.getItemCount() - 1) {
                    binding.rvMessages.smoothScrollToPosition(adapter.getItemCount() - 1);
                }
            }
        });
        
        // Set up listeners with haptic feedback
        binding.fabSend.setOnClickListener(v -> {
            HapticFeedbackHelper.performButtonPress(v);
            sendMessage();
        });
        
        // Send on Enter key (but allow multi-line)
        binding.etMessage.setOnEditorActionListener((v, actionId, event) -> {
            if (event != null && event.getAction() == android.view.KeyEvent.ACTION_DOWN && 
                event.getKeyCode() == android.view.KeyEvent.KEYCODE_ENTER && 
                !event.isShiftPressed()) {
                sendMessage();
                return true;
            }
            return false;
        });
        
        // Observe messages
        viewModel.getMessages().observe(getViewLifecycleOwner(), messages -> {
            adapter.submitList(messages);
            updateEmptyState(messages);
        });
        
        // Observe loading state
        viewModel.getIsLoading().observe(getViewLifecycleOwner(), isLoading -> {
            binding.progressBar.setVisibility(isLoading ? View.VISIBLE : View.GONE);
            binding.fabSend.setEnabled(!isLoading);
        });
        
        // Observe error messages
        viewModel.getErrorMessage().observe(getViewLifecycleOwner(), error -> {
            if (error != null && !error.isEmpty()) {
                // Show error (you can use Snackbar here)
                binding.tilMessage.setError(error);
            }
        });
    }
    
    @Override
    public void onCreateOptionsMenu(@NonNull Menu menu, @NonNull MenuInflater inflater) {
        inflater.inflate(R.menu.menu_chat, menu);
        super.onCreateOptionsMenu(menu, inflater);
    }
    
    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_clear_chat) {
            HapticFeedbackHelper.performSelection(requireView());
            viewModel.clearChat();
            return true;
        } else if (item.getItemId() == R.id.action_new_chat) {
            HapticFeedbackHelper.performSelection(requireView());
            viewModel.startNewSession();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
    
    private void sendMessage() {
        // Check network connectivity
        if (!NetworkUtils.isNetworkAvailable(requireContext())) {
            binding.tilMessage.setError("No internet connection. Please check your network.");
            HapticFeedbackHelper.performError(binding.fabSend);
            return;
        }
        
        String message = binding.etMessage.getText().toString().trim();
        
        if (TextUtils.isEmpty(message)) {
            binding.tilMessage.setError("Please enter a message");
            HapticFeedbackHelper.performError(binding.etMessage);
            return;
        }
        
        // Clear error and input
        binding.tilMessage.setError(null);
        binding.etMessage.setText("");
        
        // Send message
        viewModel.sendMessage(message);
    }
    
    private void updateEmptyState(List<Message> messages) {
        if (messages == null || messages.isEmpty()) {
            binding.tvEmptyState.setVisibility(View.VISIBLE);
            binding.rvMessages.setVisibility(View.GONE);
        } else {
            binding.tvEmptyState.setVisibility(View.GONE);
            binding.rvMessages.setVisibility(View.VISIBLE);
        }
    }
    
    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}