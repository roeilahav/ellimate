package com.roeilahav.ellimate;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;

import java.util.Random;

public class ChatActivity extends AppCompatActivity {

    private EditText messageEditText;
    private Button sendButton, logoutButton;
    private LinearLayout messagesContainer;
    private ScrollView chatScrollView;
    private ProgressBar loadingProgressBar;
    private FirebaseAuth mAuth;

    // Simple caring responses for demo


    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_chat);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();

        // Find views
        messageEditText = findViewById(R.id.messageEditText);
        sendButton = findViewById(R.id.sendButton);
        logoutButton = findViewById(R.id.logoutButton);
        messagesContainer = findViewById(R.id.messagesContainer);
        chatScrollView = findViewById(R.id.chatScrollView);
        loadingProgressBar = findViewById(R.id.loadingProgressBar);

        // Set click listeners
        sendButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                sendMessage();
            }
        });

        logoutButton.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                logout();
            }
        });


    }

    private void sendMessage() {
        String message = messageEditText.getText().toString().trim();

        if (message.isEmpty()) {
            Toast.makeText(this, "Please type a message", Toast.LENGTH_SHORT).show();
            return;
        }

        // Add user message to chat
        addUserMessage(message);

        // Clear input
        messageEditText.setText("");

        // Show loading
        showLoading(true);

        // Simulate AI response (we'll add real AI later)
        simulateAIResponse(message);
    }

    private void simulateAIResponse(String userMessage) {
        // Call real Hugging Face API
        GeminiHelper.getAIResponse(userMessage, new GeminiHelper.AIResponseCallback() {
            @Override
            public void onResponse(String response) {
                // Make sure we're on UI thread
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showLoading(false);
                        addAIMessage(response);
                        scrollToBottom();
                    }
                });
            }

            @Override
            public void onError(String error) {
                // Even on error, we get fallback response in onResponse
                // This method is here for future error handling if needed
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        showLoading(false);
                        addAIMessage("I'm here for you. Sometimes I need a moment to think, but I'm always listening. 💙");
                        scrollToBottom();
                    }
                });
            }
        });
    }

    private void addUserMessage(String message) {
        // Create card container
        androidx.cardview.widget.CardView cardView = new androidx.cardview.widget.CardView(this);
        cardView.setRadius(20);
        cardView.setElevation(4);
        cardView.setCardBackgroundColor(getResources().getColor(android.R.color.white));

        // Card layout params - align to right
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(60, 8, 16, 8); // Left margin 60 to push right
        cardParams.gravity = android.view.Gravity.END;
        cardView.setLayoutParams(cardParams);

        // Create inner layout
        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.HORIZONTAL);
        innerLayout.setPadding(16, 12, 16, 12);

        // Message text
        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(16);
        messageText.setTextColor(getResources().getColor(android.R.color.black));
        messageText.setLineSpacing(2, 1.2f);
        messageText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        // User emoji
        TextView userEmoji = new TextView(this);
        userEmoji.setText("👤");
        userEmoji.setTextSize(18);
        userEmoji.setPadding(8, 0, 0, 0);

        innerLayout.addView(messageText);
        innerLayout.addView(userEmoji);
        cardView.addView(innerLayout);
        messagesContainer.addView(cardView);

        scrollToBottom();
    }

    private void addAIMessage(String message) {
        // Create card container
        androidx.cardview.widget.CardView cardView = new androidx.cardview.widget.CardView(this);
        cardView.setRadius(20);
        cardView.setElevation(4);
        cardView.setCardBackgroundColor(getResources().getColor(android.R.color.holo_blue_light));

        // Card layout params - align to left
        LinearLayout.LayoutParams cardParams = new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        );
        cardParams.setMargins(16, 8, 60, 8); // Right margin 60 for left alignment
        cardParams.gravity = android.view.Gravity.START;
        cardView.setLayoutParams(cardParams);

        // Create inner layout
        LinearLayout innerLayout = new LinearLayout(this);
        innerLayout.setOrientation(LinearLayout.HORIZONTAL);
        innerLayout.setPadding(16, 12, 16, 12);

        // AI emoji
        TextView aiEmoji = new TextView(this);
        aiEmoji.setText("🤖");
        aiEmoji.setTextSize(18);
        aiEmoji.setPadding(0, 0, 8, 0);

        // Message text
        TextView messageText = new TextView(this);
        messageText.setText(message);
        messageText.setTextSize(16);
        messageText.setTextColor(getResources().getColor(android.R.color.white));
        messageText.setLineSpacing(2, 1.2f);
        messageText.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
        ));

        innerLayout.addView(aiEmoji);
        innerLayout.addView(messageText);
        cardView.addView(innerLayout);
        messagesContainer.addView(cardView);

        scrollToBottom();
    }

    private void showLoading(boolean show) {
        if (show) {
            loadingProgressBar.setVisibility(View.VISIBLE);
            sendButton.setEnabled(false);
        } else {
            loadingProgressBar.setVisibility(View.GONE);
            sendButton.setEnabled(true);
        }
    }

    private void scrollToBottom() {
        chatScrollView.post(new Runnable() {
            @Override
            public void run() {
                chatScrollView.fullScroll(View.FOCUS_DOWN);
            }
        });
    }

    private void logout() {
        mAuth.signOut();
        startActivity(new Intent(this, MainActivity.class));
        finish();
        Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
    }
}