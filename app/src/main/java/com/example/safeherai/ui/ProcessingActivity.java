package com.example.safeherai.ui;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.safeherai.R;
import com.example.safeherai.ui.viewmodel.ProtectionViewModel;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;

public class ProcessingActivity extends AppCompatActivity {
    private ProtectionViewModel viewModel;
    private TextView tvStatusMessage;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_processing);

        tvStatusMessage = findViewById(R.id.tvStatusMessage);
        viewModel = new ViewModelProvider(this).get(ProtectionViewModel.class);

        String uriString = getIntent().getStringExtra("image_uri");
        boolean watermark = getIntent().getBooleanExtra("watermark", true);
        boolean fingerprint = getIntent().getBooleanExtra("fingerprint", true);
        boolean removeMeta = getIntent().getBooleanExtra("remove_metadata", false);
        String strength = getIntent().getStringExtra("strength");
        if (strength == null) strength = "standard";

        if (uriString == null) {
            Toast.makeText(this, "Image missing", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        Uri uri = Uri.parse(uriString);

        viewModel.currentProtectedImage.observe(this, protectedImage -> {
            if (protectedImage != null) {
                Intent intent = new Intent(ProcessingActivity.this, ProtectionSuccessActivity.class);
                intent.putExtra("protected_image", protectedImage);
                startActivity(intent);
                finish();
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
                finish();
            }
        });

        try {
            File imageFile = getFileFromUri(this, uri);
            tvStatusMessage.setText("Uploading image & generating ownership fingerprint...");
            viewModel.protectImage(imageFile, watermark, fingerprint, removeMeta, strength);
        } catch (Exception e) {
            Toast.makeText(this, "Failed to read image: " + e.getMessage(), Toast.LENGTH_LONG).show();
            finish();
        }
    }

    private File getFileFromUri(Context context, Uri uri) throws Exception {
        InputStream inputStream = context.getContentResolver().openInputStream(uri);
        File tempFile = File.createTempFile("upload_", ".jpg", context.getCacheDir());
        FileOutputStream outputStream = new FileOutputStream(tempFile);
        byte[] buffer = new byte[4096];
        int read;
        while ((read = inputStream.read(buffer)) != -1) {
            outputStream.write(buffer, 0, read);
        }
        outputStream.close();
        inputStream.close();
        return tempFile;
    }
}
