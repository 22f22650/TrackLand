package com.example.splash;

import android.content.Intent;
import android.database.Cursor;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.List;

public class AdminBoss extends AppCompatActivity {

    private static class Property {
        long id;
        String title, description, price, location, governorate;

        Property(long id, String title, String description, String price, String location, String governorate) {
            this.id = id;
            this.title = title;
            this.description = description;
            this.price = price;
            this.location = location;
            this.governorate = governorate;
        }
    }

    private final List<Property> propertyList = new ArrayList<>();

    private RecyclerView recyclerProperties;
    private EditText etTitle, etDescription, etPrice, etLocation;
    private Spinner spinnerGovernorate;
    private Button btnAddProperty, btnLogout;
    private long editId = -1;

    private DatabaseHelper dbHelper;
    private PropertyAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_boss);

        etTitle = findViewById(R.id.etTitle);
        etDescription = findViewById(R.id.etDescription);
        etPrice = findViewById(R.id.etPrice);
        etLocation = findViewById(R.id.etLocation);
        spinnerGovernorate = findViewById(R.id.spinnerType);
        btnAddProperty = findViewById(R.id.btnAddProperty);
        btnLogout = findViewById(R.id.btnLogout);
        recyclerProperties = findViewById(R.id.recyclerProperties);

        dbHelper = new DatabaseHelper(this);

        String[] governorates = {
                "Muscat", "Dhofar", "Musandam", "Al Buraimi", "Ad Dakhiliyah",
                "North Al Batinah", "South Al Batinah", "North Ash Sharqiyah",
                "South Ash Sharqiyah", "Ad Dhahirah", "Al Wusta"
        };

        spinnerGovernorate.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, governorates));

        recyclerProperties.setLayoutManager(new LinearLayoutManager(this));
        adapter = new PropertyAdapter();
        recyclerProperties.setAdapter(adapter);

        loadPropertiesFromDatabase();

        btnAddProperty.setOnClickListener(v -> addOrUpdateProperty());

        btnLogout.setOnClickListener(v -> {
            Toast.makeText(this, "Logged out successfully", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(AdminBoss.this, login.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }

    private void loadPropertiesFromDatabase() {
        propertyList.clear();
        Cursor cursor = dbHelper.getAllProperties();
        if (cursor.moveToFirst()) {
            do {
                long id = cursor.getLong(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PROP_ID));
                String title = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_TITLE));
                String desc = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_DESCRIPTION));
                String price = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_PRICE));
                String location = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_LOCATION));
                String gov = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COL_GOVERNORATE));
                propertyList.add(new Property(id, title, desc, price, location, gov));
            } while (cursor.moveToNext());
        }
        cursor.close();
        adapter.notifyDataSetChanged();
    }

    private void addOrUpdateProperty() {
        String title = etTitle.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        String price = etPrice.getText().toString().trim();
        String location = etLocation.getText().toString().trim();
        String governorate = spinnerGovernorate.getSelectedItem().toString();

        if (title.isEmpty() || description.isEmpty() || price.isEmpty() || location.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            return;
        }

        if (editId == -1) {
            // Add new
            long newId = dbHelper.addProperty(title, description, price, location, governorate);
            if (newId != -1) {
                Toast.makeText(this, "Property Added Successfully!", Toast.LENGTH_LONG).show();
                loadPropertiesFromDatabase();
                clearFields();
            }
        } else {
            // Update
            if (dbHelper.updateProperty(editId, title, description, price, location, governorate)) {
                Toast.makeText(this, "Property Updated Successfully!", Toast.LENGTH_LONG).show();
                loadPropertiesFromDatabase();
                clearFields();
            }
        }
    }

    private void clearFields() {
        etTitle.setText("");
        etDescription.setText("");
        etPrice.setText("");
        etLocation.setText("");
        spinnerGovernorate.setSelection(0);
        editId = -1;
        btnAddProperty.setText("Add Property");
    }

    private class PropertyAdapter extends RecyclerView.Adapter<PropertyAdapter.ViewHolder> {

        @Override
        public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
            LinearLayout item = new LinearLayout(parent.getContext());
            item.setOrientation(LinearLayout.VERTICAL);
            item.setPadding(40, 40, 40, 40);
            item.setBackgroundColor(0xFFFFFFFF);
            item.setLayoutParams(new ViewGroup.LayoutParams(-1, -2));

            TextView tvTitle = new TextView(parent.getContext());
            tvTitle.setTextSize(18);
            tvTitle.setTypeface(null, android.graphics.Typeface.BOLD);

            TextView tvDetails = new TextView(parent.getContext());
            tvDetails.setTextSize(14);

            LinearLayout buttons = new LinearLayout(parent.getContext());
            buttons.setOrientation(LinearLayout.HORIZONTAL);

            Button btnEdit = new Button(parent.getContext());
            btnEdit.setText("Edit");

            Button btnDelete = new Button(parent.getContext());
            btnDelete.setText("Delete");

            buttons.addView(btnEdit);
            buttons.addView(btnDelete);

            item.addView(tvTitle);
            item.addView(tvDetails);
            item.addView(buttons);

            return new ViewHolder(item, tvTitle, tvDetails, btnEdit, btnDelete);
        }

        @Override
        public void onBindViewHolder(ViewHolder holder, int position) {
            Property p = propertyList.get(position);
            holder.tvTitle.setText(p.title);
            holder.tvDetails.setText(p.governorate + " | " + p.location + " | Price: " + p.price + " | " + p.description);

            holder.btnEdit.setOnClickListener(v -> {
                etTitle.setText(p.title);
                etDescription.setText(p.description);
                etPrice.setText(p.price);
                etLocation.setText(p.location);

                for (int i = 0; i < spinnerGovernorate.getAdapter().getCount(); i++) {
                    if (spinnerGovernorate.getItemAtPosition(i).toString().equals(p.governorate)) {
                        spinnerGovernorate.setSelection(i);
                        break;
                    }
                }

                editId = p.id;
                btnAddProperty.setText("Update Property");
            });

            holder.btnDelete.setOnClickListener(v -> {
                int pos = holder.getAdapterPosition();
                if (pos != RecyclerView.NO_POSITION) {
                    Property deleted = propertyList.get(pos);
                    if (dbHelper.deleteProperty(deleted.id)) {
                        propertyList.remove(pos);
                        notifyItemRemoved(pos);
                        notifyItemRangeChanged(pos, propertyList.size());
                        Toast.makeText(AdminBoss.this, "Property Deleted!", Toast.LENGTH_SHORT).show();

                    }
                }
            });
        }

        @Override
        public int getItemCount() {
            return propertyList.size();
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTitle, tvDetails;
            Button btnEdit, btnDelete;

            ViewHolder(View itemView, TextView title, TextView details, Button edit, Button delete) {
                super(itemView);
                tvTitle = title;
                tvDetails = details;
                btnEdit = edit;
                btnDelete = delete;
            }
        }
    }
}