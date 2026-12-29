package com.example.safeherai.ui;

import android.app.DownloadManager;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.os.Environment;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.example.safeherai.data.model.ProtectedImage;
import com.example.safeherai.data.network.ApiClient;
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
        MaterialButton btnDownloadProtected = findViewById(R.id.btnDownloadProtected);
        MaterialButton btnViewDetails = findViewById(R.id.btnViewDetails);
        MaterialButton btnProtectAnother = findViewById(R.id.btnProtectAnother);

        String imageUrl = ApiClient.BASE_URL.replaceAll("/$", "") + protectedImage.getProtectedImageUrl();
        Glide.with(this).load(imageUrl).into(ivProtectedPreview);

        String displayId = protectedImage.getImageId() != null ? protectedImage.getImageId() : "SH-XXXX-XXXX";
        tvProtectionId.setText("Unique Image ID: " + displayId);
        tvWatermarkStatus.setText("Watermark Status: " + protectedImage.getWatermarkStatus() + " (Visible & Invisible)");
        tvFingerprintStatus.setText("Protected SHA-256: " + protectedImage.getSha256Hash().substring(0, 16) + "...\npHash: " + protectedImage.getPerceptualHash());

        btnDownloadProtected.setOnClickListener(v -> {
            try {
                String downloadUrl = ApiClient.BASE_URL.replaceAll("/$", "") + protectedImage.getProtectedImageUrl();
                DownloadManager.Request request = new DownloadManager.Request(Uri.parse(downloadUrl));
                request.setTitle("Protected Image (" + displayId + ")");
                request.setDescription("Downloading SafeHer AI Protected Image...");
                request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
                request.setDestinationInExternalPublicDir(Environment.DIRECTORY_DOWNLOADS, "SafeHer_" + displayId + ".jpg");

                DownloadManager downloadManager = (DownloadManager) getSystemService(DOWNLOAD_SERVICE);
                if (downloadManager != null) {
                    downloadManager.enqueue(request);
                    Toast.makeText(this, "Download started...", Toast.LENGTH_SHORT).show();
                }
            } catch (Exception e) {
                Toast.makeText(this, "Download failed: " + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        });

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
