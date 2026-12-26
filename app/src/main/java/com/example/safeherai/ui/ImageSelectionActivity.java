package com.example.safeherai.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.example.safeherai.R;
import com.google.android.material.button.MaterialButton;

public class ImageSelectionActivity extends AppCompatActivity {
    private ImageView ivPreview;
    private TextView tvFileName, tvFileDetails;
    private Uri selectedImageUri = null;

    private final ActivityResultLauncher<String> pickImageLauncher = registerForActivityResult(
            new ActivityResultContracts.GetContent(),
            uri -> {
                if (uri != null) {
                    selectedImageUri = uri;
                    Glide.with(this).load(uri).into(ivPreview);
                    tvFileName.setText("File: " + uri.getLastPathSegment());
                    tvFileDetails.setText("URI: " + uri.toString());
                }
            }
    );

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_image_selection);

        ivPreview = findViewById(R.id.ivPreview);
        tvFileName = findViewById(R.id.tvFileName);
        tvFileDetails = findViewById(R.id.tvFileDetails);
        ImageButton btnBack = findViewById(R.id.btnBack);
        MaterialButton btnPickImage = findViewById(R.id.btnPickImage);
        MaterialButton btnContinue = findViewById(R.id.btnContinue);

        btnBack.setOnClickListener(v -> finish());
        btnPickImage.setOnClickListener(v -> pickImageLauncher.launch("image/*"));
        
        btnContinue.setOnClickListener(v -> {
            if (selectedImageUri == null) {
                Toast.makeText(this, "Please select an image first", Toast.LENGTH_SHORT).show();
                return;
            }
            Intent intent = new Intent(ImageSelectionActivity.this, ProtectionConfigActivity.class);
            intent.putExtra("image_uri", selectedImageUri.toString());
            startActivity(intent);
        });

        // Launch picker immediately on open
        pickImageLauncher.launch("image/*");
    }
}
