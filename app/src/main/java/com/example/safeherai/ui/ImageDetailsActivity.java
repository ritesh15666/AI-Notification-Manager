package com.example.safeherai.ui;

import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bumptech.glide.Glide;
import com.example.safeherai.R;
import com.example.safeherai.data.model.ProtectedImage;
import com.example.safeherai.ui.viewmodel.ProtectionViewModel;
import com.google.android.material.button.MaterialButton;

public class ImageDetailsActivity extends AppCompatActivity {
    private ProtectionViewModel viewModel;
    private ImageView ivDetailPreview;
    private TextView tvDetailFilename, tvDetailId, tvDetailDate, tvDetailWatermark, tvDetailSha, tvDetailPhash;
    private String protectionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_details);

        protectionId = getIntent().getStringExtra("protection_id");
        if (protectionId == null) {
            finish();
            return;
        }

        ImageButton btnBack = findViewById(R.id.btnBack);
        ivDetailPreview = findViewById(R.id.ivDetailPreview);
        tvDetailFilename = findViewById(R.id.tvDetailFilename);
        tvDetailId = findViewById(R.id.tvDetailId);
        tvDetailDate = findViewById(R.id.tvDetailDate);
        tvDetailWatermark = findViewById(R.id.tvDetailWatermark);
        tvDetailSha = findViewById(R.id.tvDetailSha);
        tvDetailPhash = findViewById(R.id.tvDetailPhash);
        MaterialButton btnVerifyWatermark = findViewById(R.id.btnVerifyWatermark);
        MaterialButton btnDeleteImage = findViewById(R.id.btnDeleteImage);

        btnBack.setOnClickListener(v -> finish());

        viewModel = new ViewModelProvider(this).get(ProtectionViewModel.class);

        viewModel.currentProtectedImage.observe(this, this::bindData);

        viewModel.verifyResult.observe(this, result -> {
            if (result != null) {
                if (result.isValid()) {
                    Toast.makeText(this, "Verification Successful: " + result.getMessage(), Toast.LENGTH_LONG).show();
                    tvDetailWatermark.setText("Watermark Status: Verified (Confidence: " + (result.getConfidence() * 100) + "%)");
                } else {
                    Toast.makeText(this, "Verification Failed: " + result.getMessage(), Toast.LENGTH_LONG).show();
                    tvDetailWatermark.setText("Watermark Status: Tampered / Weak");
                }
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_SHORT).show();
            }
        });

        btnVerifyWatermark.setOnClickListener(v -> {
            Toast.makeText(this, "Verifying watermark & fingerprint...", Toast.LENGTH_SHORT).show();
            viewModel.verifyImage(protectionId);
        });

        btnDeleteImage.setOnClickListener(v -> {
            viewModel.deleteImage(protectionId);
            Toast.makeText(this, "Protection record deleted", Toast.LENGTH_SHORT).show();
            finish();
        });

        viewModel.fetchImageDetails(protectionId);
    }

    private void bindData(ProtectedImage img) {
        if (img == null) return;
        tvDetailFilename.setText("File: " + img.getOriginalFilename());
        String displayId = img.getImageId() != null ? img.getImageId() : "SH-XXXX-XXXX";
        tvDetailId.setText("Unique Image ID: " + displayId + "\nProtection UUID: " + img.getProtectionId());
        tvDetailDate.setText("Protected On: " + img.getCreatedAt() + " | Status: " + img.getProtectionStatus());
        tvDetailWatermark.setText("Watermark Status: " + img.getWatermarkStatus() + " (Version: " + img.getWatermarkVersion() + ")");
        
        String origSha = img.getOriginalSha256() != null ? img.getOriginalSha256() : "N/A";
        tvDetailSha.setText("Original SHA-256: " + origSha + "\nProtected SHA-256: " + img.getSha256Hash());
        
        String origPhash = img.getOriginalPhash() != null ? img.getOriginalPhash() : "N/A";
        tvDetailPhash.setText("Original pHash: " + origPhash + "\nProtected pHash: " + img.getPerceptualHash());

        String imageUrl = com.example.safeherai.data.network.ApiClient.BASE_URL.replaceAll("/$", "") + img.getProtectedImageUrl();
        Glide.with(this).load(imageUrl).into(ivDetailPreview);
    }
}
