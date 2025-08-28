package com.roeilahav.ellimate;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;

public class MainActivity extends AppCompatActivity {
    private FirebaseAuth mAuth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Initialize Firebase Auth
        mAuth = FirebaseAuth.getInstance();
    }

    @Override
    public void onStart() {
        super.onStart();

        // Check if user is signed in
        FirebaseUser currentUser = mAuth.getCurrentUser();

        if (currentUser != null) {
            // User is logged in - show welcome message for now
            showWelcomeScreen(currentUser.getEmail());
        } else {
            // User is not logged in - go to login screen
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        }
    }

    private void showWelcomeScreen(String email) {
        // Go directly to chat instead of welcome message
        startActivity(new Intent(this, ChatActivity.class));
        finish();
    }
}