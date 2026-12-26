package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.R;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.switchmaterial.SwitchMaterial;

public class ProtectionConfigActivity extends AppCompatActivity {
    private SwitchMaterial switchWatermark, switchFingerprint, switchMetadata;
    private RadioButton radioHigh;
    private String imageUriString;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_protection_config);

        imageUriString = getIntent().getStringExtra("image_uri");
        if (imageUriString == null) {
            Toast.makeText(this, "Image not found", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        switchWatermark = findViewById(R.id.switchWatermark);
        switchFingerprint = findViewById(R.id.switchFingerprint);
        switchMetadata = findViewById(R.id.switchMetadata);
        radioHigh = findViewById(R.id.radioHigh);
        MaterialButton btnProtect = findViewById(R.id.btnProtect);

        btnBack.setOnClickListener(v -> finish());

        btnProtect.setOnClickListener(v -> {
            boolean watermark = switchWatermark.isChecked();
            boolean fingerprint = switchFingerprint.isChecked();
            boolean removeMeta = switchMetadata.isChecked();
            String strength = radioHigh.isChecked() ? "high" : "standard";

            Intent intent = new Intent(ProtectionConfigActivity.this, ProcessingActivity.class);
            intent.putExtra("image_uri", imageUriString);
            intent.putExtra("watermark", watermark);
            intent.putExtra("fingerprint", fingerprint);
            intent.putExtra("remove_metadata", removeMeta);
            intent.putExtra("strength", strength);
            startActivity(intent);
        });
    }
}
