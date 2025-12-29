package com.example.splash;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Home_page extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Set the home page layout
        setContentView(R.layout.activity_home_page);

        // Find UI elements
        Button btnLogin = findViewById(R.id.btnLogin);
        Button btnRegister = findViewById(R.id.btnRegister);
        Button btnAdminBosslogin=findViewById(R.id.btnAdminlogin);
        TextView tvGuest = findViewById(R.id.txtGuest);

        // Login button: go to login screen
        btnLogin.setOnClickListener(v ->
                startActivity(new Intent(Home_page.this, login.class)));

        // Register button: go to register screen
        btnRegister.setOnClickListener(v ->
                startActivity(new Intent(Home_page.this, Register.class)));
        // Admin Login button: go to AdminBoss panel
        btnAdminBosslogin.setOnClickListener(v -> {
            Toast.makeText(this, "Welcome, Admin Boss!", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(Home_page.this, AdminBosslogin.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });

        // Continue as Guest: show message and go to admin panel (to add property)
        tvGuest.setOnClickListener(v -> {
            Toast.makeText(this, "Welcome, Guest! You can add a property.", Toast.LENGTH_SHORT).show();

            Intent intent = new Intent(Home_page.this, panel.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish(); // Close this activity (no back button to home page)
        });
    }
}