package com.example.splash;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;


public class panel extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_panel); // Link activity with XML layout

        // UI elements
        EditText etTitle = findViewById(R.id.etTitle);
        Spinner spinnerGov = findViewById(R.id.spinner_governorates);
        Button btnSave = findViewById(R.id.btnSave);
        Button btnApiLink = findViewById(R.id.btnApiLink);

// Button to open API
        btnApiLink.setOnClickListener(v -> {
            String url = "https://api-docs.hellotracks.com/introduction";
            Intent intent = new Intent(Intent.ACTION_VIEW);
            intent.setData(Uri.parse(url));
            startActivity(intent);
        });

        // All 11 governorates of Oman (hardcoded since R.array may not be available)
        String[] governorates = {
                "Muscat",
                "Dhofar",
                "Musandam",
                "Al Buraimi",
                "Ad Dakhiliyah",
                "North Al Batinah",
                "South Al Batinah",
                "North Ash Sharqiyah",
                "South Ash Sharqiyah",
                "Ad Dhahirah",
                "Al Wusta"
        };

        // Setup spinner with the 11 governorates
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, governorates);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinnerGov.setAdapter(adapter);

        // Save button click listener
        btnSave.setOnClickListener(v -> {
            String title = etTitle.getText().toString().trim(); // Property title
            String governorate = spinnerGov.getSelectedItem().toString(); // Selected governorate

            // Validate title input
            if (title.isEmpty()) {
                etTitle.setError("Please enter property title");
                etTitle.requestFocus();
                return;
            }

            Toast.makeText(this, "Property '" + title + "' in " + governorate + " selected!", Toast.LENGTH_SHORT).show();

            // Pass property title and governorate to cities activity
            Intent intent = new Intent(panel.this, cities.class);
            intent.putExtra("title", title);      // For marker title
            intent.putExtra("gov", governorate);  // For moving the map to the selected governorate
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);

            finish(); // Close this activity
        });
    }
}