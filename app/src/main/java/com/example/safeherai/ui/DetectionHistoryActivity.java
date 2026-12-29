package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.R;
import com.example.safeherai.data.model.ImageMatch;
import com.example.safeherai.data.network.ApiClient;
import com.example.safeherai.data.network.ApiService;
import com.example.safeherai.ui.adapters.ImageMatchesAdapter;

import java.util.ArrayList;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class DetectionHistoryActivity extends AppCompatActivity {
    private RecyclerView rvMatches;
    private TextView tvEmptyMatches;
    private ImageMatchesAdapter adapter;
    private String protectionId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detection_history);

        protectionId = getIntent().getStringExtra("protection_id");

        ImageButton btnBack = findViewById(R.id.btnBack);
        rvMatches = findViewById(R.id.rvMatches);
        tvEmptyMatches = findViewById(R.id.tvEmptyMatches);

        btnBack.setOnClickListener(v -> finish());

        rvMatches.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ImageMatchesAdapter(new ArrayList<>(), match -> {
            Intent intent = new Intent(DetectionHistoryActivity.this, DetectionDetailsActivity.class);
            intent.putExtra("match_id", match.getId());
            intent.putExtra("source_url", match.getSourceUrl());
            intent.putExtra("confidence", match.getConfidence());
            intent.putExtra("status", match.getStatus());
            intent.putExtra("detected_at", match.getDetectedAt());
            startActivity(intent);
        });
        rvMatches.setAdapter(adapter);

        fetchMatches();
    }

    private void fetchMatches() {
        ApiService apiService = ApiClient.getApiService(this);
        if (protectionId == null) {
            Toast.makeText(this, "No specific protection ID provided.", Toast.LENGTH_SHORT).show();
            tvEmptyMatches.setVisibility(View.VISIBLE);
            return;
        }

        apiService.getImageMatches(protectionId).enqueue(new Callback<List<ImageMatch>>() {
            @Override
            public void onResponse(Call<List<ImageMatch>> call, Response<List<ImageMatch>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    List<ImageMatch> matches = response.body();
                    if (matches.isEmpty()) {
                        tvEmptyMatches.setVisibility(View.VISIBLE);
                        rvMatches.setVisibility(View.GONE);
                    } else {
                        tvEmptyMatches.setVisibility(View.GONE);
                        rvMatches.setVisibility(View.VISIBLE);
                        adapter.setMatchList(matches);
                    }
                } else {
                    tvEmptyMatches.setVisibility(View.VISIBLE);
                    rvMatches.setVisibility(View.GONE);
                }
            }

            @Override
            public void onFailure(Call<List<ImageMatch>> call, Throwable t) {
                Toast.makeText(DetectionHistoryActivity.this, "Failed to load matches: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                tvEmptyMatches.setVisibility(View.VISIBLE);
            }
        });
    }
}
