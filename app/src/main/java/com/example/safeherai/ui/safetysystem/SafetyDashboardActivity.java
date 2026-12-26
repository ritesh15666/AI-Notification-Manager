package com.example.safeherai.ui.safetysystem;

import android.content.Intent;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.example.safeherai.ui.ImageSelectionActivity;
import com.example.safeherai.ui.MyImagesActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class SafetyDashboardActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_safety_dashboard);

        MaterialButton btnTriggerSos = findViewById(R.id.btnTriggerSos);
        MaterialButton btnManageContacts = findViewById(R.id.btnManageContacts);
        MaterialButton btnViewHistory = findViewById(R.id.btnViewHistory);

        btnTriggerSos.setOnClickListener(v -> {
            startActivity(new Intent(SafetyDashboardActivity.this, EmergencySosActivity.class));
        });

        btnManageContacts.setOnClickListener(v -> {
            startActivity(new Intent(SafetyDashboardActivity.this, EmergencyContactsActivity.class));
        });

        btnViewHistory.setOnClickListener(v -> {
            startActivity(new Intent(SafetyDashboardActivity.this, EmergencyHistoryActivity.class));
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_safety);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_protect) {
                startActivity(new Intent(this, ImageSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_images) {
                startActivity(new Intent(this, MyImagesActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_safety) {
                return true;
            } else if (id == R.id.nav_profile) {
                // Profile tab or activity
                return true;
            }
            return false;
        });
    }
}
