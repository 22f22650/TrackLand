package com.example.splash;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class login extends AppCompatActivity {

    EditText etEmail, etPassword;
    Button btnLogin;
    DatabaseHelper dbHelper;
    SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        dbHelper = new DatabaseHelper(this);
        database = dbHelper.getReadableDatabase();

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);

        String prefilledEmail = getIntent().getStringExtra("email");
        if (prefilledEmail != null) {
            etEmail.setText(prefilledEmail);
        }

        btnLogin.setOnClickListener(v -> {
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            if (TextUtils.isEmpty(email)) {
                etEmail.setError("Please enter your Email");
                return;
            }
            if (TextUtils.isEmpty(pass)) {
                etPassword.setError("Please enter your Password");
                return;
            }

            Cursor cursor = database.query(DatabaseHelper.TABLE_USERS,
                    null,
                    DatabaseHelper.COL_EMAIL + "=?",
                    new String[]{email},
                    null, null, null);

            if (cursor.moveToFirst()) {
                String storedPass = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PASSWORD));
                String role = cursor.getString(cursor.getColumnIndexOrThrow("role"));

                if (storedPass.equals(pass)) {
                    if ("admin".equals(role)) {
                        Toast.makeText(this, "Welcome Admin Boss!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(login.this, AdminBoss.class));
                    } else {
                        Toast.makeText(this, "Login Successful!", Toast.LENGTH_SHORT).show();
                        startActivity(new Intent(login.this, panel.class));
                    }
                    finish();
                } else {
                    Toast.makeText(this, "Wrong Password!", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "Email not found. Please register.", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(login.this, Register.class);
                intent.putExtra("email", email);
                startActivity(intent);
                finish();
            }
            cursor.close();
        });
    }
}