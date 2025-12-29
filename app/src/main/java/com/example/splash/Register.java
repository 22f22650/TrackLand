package com.example.splash;

import android.content.ContentValues;
import android.content.Intent;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

public class Register extends AppCompatActivity {

    EditText etFullName, etRegEmail, etPhone, etRegPassword, etConfirmPassword;
    Button btnRegister;
    DatabaseHelper dbHelper;
    SQLiteDatabase database;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        dbHelper = new DatabaseHelper(this);
        database = dbHelper.getWritableDatabase();

        etFullName = findViewById(R.id.etFullName);
        etRegEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etPhone);
        etRegPassword = findViewById(R.id.etRegPassword);
        etConfirmPassword = findViewById(R.id.etConfirmPassword);
        btnRegister = findViewById(R.id.btnRegister);

        btnRegister.setOnClickListener(v -> {
            String name = etFullName.getText().toString().trim();
            String email = etRegEmail.getText().toString().trim();
            String phone = etPhone.getText().toString().trim();
            String pass = etRegPassword.getText().toString();
            String confirm = etConfirmPassword.getText().toString();

            if (name.isEmpty() || email.isEmpty() || phone.isEmpty() || pass.isEmpty() || confirm.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            } else if (!pass.equals(confirm)) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show();
            } else {
                ContentValues values = new ContentValues();
                values.put(DatabaseHelper.COL_NAME, name);
                values.put(DatabaseHelper.COL_EMAIL, email);
                values.put(DatabaseHelper.COL_PHONE, phone);
                values.put(DatabaseHelper.COL_PASSWORD, pass);
                values.put("role", "user");

                long result = database.insert(DatabaseHelper.TABLE_USERS, null, values);
                if (result != -1) {
                    Toast.makeText(this, "Account created successfully! Please login.", Toast.LENGTH_LONG).show();
                    Intent intent = new Intent(Register.this, login.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                } else {
                    Toast.makeText(this, "Email already exists. Please login.", Toast.LENGTH_SHORT).show();
                    Intent intent = new Intent(Register.this, login.class);
                    intent.putExtra("email", email);
                    startActivity(intent);
                    finish();
                }
            }
        });
    }
}