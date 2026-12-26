package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.example.safeherai.data.model.ProtectedImage;
import com.google.android.material.button.MaterialButton;

public class ProtectionSuccessActivity extends AppCompatActivity {
    private ProtectedImage protectedImage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_protection_success);

        protectedImage = (ProtectedImage) getIntent().getSerializableExtra("protected_image");
        if (protectedImage == null) {
            finish();
            return;
        }

        ImageView ivProtectedPreview = findViewById(R.id.ivProtectedPreview);
        TextView tvProtectionId = findViewById(R.id.tvProtectionId);
        TextView tvWatermarkStatus = findViewById(R.id.tvWatermarkStatus);
        TextView tvFingerprintStatus = findViewById(R.id.tvFingerprintStatus);
        MaterialButton btnViewDetails = findViewById(R.id.btnViewDetails);
        MaterialButton btnProtectAnother = findViewById(R.id.btnProtectAnother);

        String imageUrl = com.example.safeherai.data.network.ApiClient.BASE_URL.replaceAll("/$", "") + protectedImage.getProtectedImageUrl();
        Glide.with(this).load(imageUrl).into(ivProtectedPreview);

        tvProtectionId.setText("Protection ID: " + protectedImage.getProtectionId());
        tvWatermarkStatus.setText("Watermark Status: " + protectedImage.getWatermarkStatus());
        tvFingerprintStatus.setText("SHA-256: " + protectedImage.getSha256Hash().substring(0, 16) + "...");

        btnViewDetails.setOnClickListener(v -> {
            Intent intent = new Intent(ProtectionSuccessActivity.this, ImageDetailsActivity.class);
            intent.putExtra("protection_id", protectedImage.getProtectionId());
            startActivity(intent);
        });

        btnProtectAnother.setOnClickListener(v -> {
            Intent intent = new Intent(ProtectionSuccessActivity.this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
            startActivity(intent);
            finish();
        });
    }
}
