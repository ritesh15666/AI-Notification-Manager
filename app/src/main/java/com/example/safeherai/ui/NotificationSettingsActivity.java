package com.example.safeherai.ui;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SwitchCompat;

import com.example.safeherai.R;

public class NotificationSettingsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_notification_settings);

        ImageButton btnBack = findViewById(R.id.btnBack);
        SwitchCompat switchPush = findViewById(R.id.switchPush);

        btnBack.setOnClickListener(v -> finish());

        switchPush.setOnCheckedChangeListener((buttonView, isChecked) -> {
            if (isChecked) {
                Toast.makeText(this, "FCM Notifications enabled.", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(this, "FCM Notifications disabled.", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
