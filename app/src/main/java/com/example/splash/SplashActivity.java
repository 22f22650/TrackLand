package com.example.splash;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import androidx.appcompat.app.AppCompatActivity;

public class SplashActivity extends AppCompatActivity {

    // Delay time for splash screen (3 seconds)
    private static final long SPLASH_DELAY = 3000;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set the splash layout
        setContentView(R.layout.activity_splash);

        // Delay for 3 seconds, then move to Home Page
        new Handler(Looper.getMainLooper()).postDelayed(() -> {
            // Create intent to go to Home_page activity
            Intent intent = new Intent(SplashActivity.this, Home_page.class);

            // Clear previous activities and start fresh (no back to splash)
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);

            startActivity(intent);

            // Close the splash activity
            finish();
        }, SPLASH_DELAY);
    }
}
