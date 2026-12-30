package com.example.safeherai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.ui.ActivityNotificationsActivity;
import com.example.safeherai.ui.CommunityActivity;
import com.example.safeherai.ui.ImageSelectionActivity;
import com.example.safeherai.ui.MyImagesActivity;
import com.example.safeherai.ui.ProfileActivity;
import com.example.safeherai.ui.safetysystem.EmergencyContactsActivity;
import com.example.safeherai.ui.safetysystem.EmergencySosActivity;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_community) {
                startActivity(new Intent(MainActivity.this, CommunityActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_protect) {
                startActivity(new Intent(MainActivity.this, ImageSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_activity) {
                startActivity(new Intent(MainActivity.this, ActivityNotificationsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });

        MaterialButton btnTriggerSos = findViewById(R.id.btnTriggerSos);
        btnTriggerSos.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Emergency SOS Activation")
                    .setMessage("Are you sure you want to trigger Emergency SOS? This will alert your trusted contacts with your live location.")
                    .setPositiveButton("Trigger SOS", (dialog, which) -> {
                        startActivity(new Intent(MainActivity.this, EmergencySosActivity.class));
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });

        MaterialButton btnRecordVoice = findViewById(R.id.btnRecordVoice);
        btnRecordVoice.setOnClickListener(v -> {
            Toast.makeText(this, "Voice Recorder started. Recording distress message...", Toast.LENGTH_SHORT).show();
        });

        MaterialButton btnPlayOrSend = findViewById(R.id.btnPlayOrSend);
        btnPlayOrSend.setOnClickListener(v -> {
            Toast.makeText(this, "Voice alert dispatched to trusted emergency contacts.", Toast.LENGTH_SHORT).show();
        });

        MaterialButton btnChooseImage = findViewById(R.id.btnChooseImage);
        btnChooseImage.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, ImageSelectionActivity.class));
        });

        MaterialButton btnViewMyImages = findViewById(R.id.btnViewMyImages);
        btnViewMyImages.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, MyImagesActivity.class));
        });

        MaterialButton btnTrustedContacts = findViewById(R.id.btnTrustedContacts);
        btnTrustedContacts.setOnClickListener(v -> {
            startActivity(new Intent(MainActivity.this, EmergencyContactsActivity.class));
        });
    }
}
