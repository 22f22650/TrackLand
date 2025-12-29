package com.example.splash;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class AdminBosslogin extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;

    // Fixed admin credentials
    private static final String ADMIN_EMAIL = "admin@boss.com";
    private static final String ADMIN_PASSWORD = "12345";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_bosslogin);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            // Check if fields are empty
            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Please enter your Email");
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                etPassword.setError("Please enter your Password");
                return;
            }

            // Validate admin credentials
            if (email.equals(ADMIN_EMAIL) && pass.equals(ADMIN_PASSWORD)) {
                Toast.makeText(this, "Login Successful! Welcome Admin Boss", Toast.LENGTH_SHORT).show();
                startActivity(new Intent(AdminBosslogin.this, AdminBoss.class));
                finish();
            } else {
                Toast.makeText(this, "Wrong Email or Password!", Toast.LENGTH_SHORT).show();
            }
        });
    }
}