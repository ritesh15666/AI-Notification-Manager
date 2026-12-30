package com.example.safeherai.ui;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.R;
import com.google.android.material.button.MaterialButton;

public class DetectionDetailsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detection_details);

        String matchId = getIntent().getStringExtra("match_id");
        String sourceUrl = getIntent().getStringExtra("source_url");
        double confidence = getIntent().getDoubleExtra("confidence", 0.0);
        String status = getIntent().getStringExtra("status");
        if (status == null) status = "potential_reuse";
        String detectedAt = getIntent().getStringExtra("detected_at");

        ImageButton btnBack = findViewById(R.id.btnBack);
        TextView tvMatchStatus = findViewById(R.id.tvMatchStatus);
        TextView tvMatchSourceUrl = findViewById(R.id.tvMatchSourceUrl);
        TextView tvMatchConfidence = findViewById(R.id.tvMatchConfidence);
        TextView tvMatchTimestamp = findViewById(R.id.tvMatchTimestamp);
        MaterialButton btnOpenSource = findViewById(R.id.btnOpenSource);
        MaterialButton btnMarkReviewed = findViewById(R.id.btnMarkReviewed);

        btnBack.setOnClickListener(v -> finish());

        tvMatchStatus.setText("Status: " + status.toUpperCase());
        tvMatchSourceUrl.setText("Source URL: " + (sourceUrl != null ? sourceUrl : "N/A"));
        tvMatchConfidence.setText("Confidence Score: " + (int)(confidence * 100) + "% (Protection ID: SH-001-2026)");
        tvMatchTimestamp.setText("Detected At: " + (detectedAt != null ? detectedAt : "Just now"));

        btnOpenSource.setOnClickListener(v -> {
            if (sourceUrl != null && !sourceUrl.isEmpty()) {
                try {
                    Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(sourceUrl));
                    startActivity(browserIntent);
                } catch (Exception e) {
                    Toast.makeText(this, "Unable to open link.", Toast.LENGTH_SHORT).show();
                }
            } else {
                Toast.makeText(this, "No valid source URL available.", Toast.LENGTH_SHORT).show();
            }
        });

        btnMarkReviewed.setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Review Detection")
                    .setMessage("Choose action for this detection record:")
                    .setPositiveButton("Mark Reviewed", (d, w) -> {
                        Toast.makeText(this, "Detection marked as reviewed.", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNeutralButton("False Positive", (d, w) -> {
                        Toast.makeText(this, "Marked as false positive.", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .setNegativeButton("Report", (d, w) -> {
                        Toast.makeText(this, "Detection reported to platform moderation.", Toast.LENGTH_SHORT).show();
                        finish();
                    })
                    .show();
        });
    }
}
