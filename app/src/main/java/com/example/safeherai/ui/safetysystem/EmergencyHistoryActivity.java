package com.example.safeherai.ui.safetysystem;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.R;
import com.example.safeherai.data.network.ApiClient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmergencyHistoryActivity extends AppCompatActivity {
    private HistoryAdapter adapter;
    private List<Map<String, Object>> eventList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_history);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerViewHistory);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new HistoryAdapter(this, eventList);
        recyclerView.setAdapter(adapter);

        fetchEvents();
    }

    private void fetchEvents() {
        ApiClient.getApiService(this).getEmergencyEvents().enqueue(new Callback<List<Map<String, Object>>>() {
            @Override
            public void onResponse(Call<List<Map<String, Object>>> call, Response<List<Map<String, Object>>> response) {
                if (response.isSuccessful() && response.body() != null) {
                    eventList = response.body();
                    adapter.setEvents(eventList);
                }
            }

            @Override
            public void onFailure(Call<List<Map<String, Object>>> call, Throwable t) {
                Toast.makeText(EmergencyHistoryActivity.this, "Failed to load history", Toast.LENGTH_SHORT).show();
            }
        });
    }

    static class HistoryAdapter extends RecyclerView.Adapter<HistoryAdapter.ViewHolder> {
        private final android.content.Context context;
        private List<Map<String, Object>> events;

        HistoryAdapter(android.content.Context context, List<Map<String, Object>> events) {
            this.context = context;
            this.events = events;
        }

        void setEvents(List<Map<String, Object>> events) {
            this.events = events;
            notifyDataSetChanged();
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(context).inflate(R.layout.item_emergency_event, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Map<String, Object> event = events.get(position);
            String trigger = (String) event.get("trigger_type");
            String status = (String) event.get("status");
            String time = (String) event.get("created_at");
            String mapLink = (String) event.get("map_link");

            holder.tvTrigger.setText("Trigger: " + (trigger != null ? trigger.toUpperCase() : "SOS"));
            holder.tvStatus.setText(status != null ? status.toUpperCase() : "ACTIVE");
            holder.tvTime.setText("Time: " + time);
            holder.tvLocation.setText("Location Link: " + (mapLink != null ? mapLink : "GPS Location not attached"));
        }

        @Override
        public int getItemCount() {
            return events.size();
        }

        static class ViewHolder extends RecyclerView.ViewHolder {
            TextView tvTrigger, tvStatus, tvTime, tvLocation;

            ViewHolder(@NonNull View itemView) {
                super(itemView);
                tvTrigger = itemView.findViewById(R.id.tvTriggerType);
                tvStatus = itemView.findViewById(R.id.tvEventStatus);
                tvTime = itemView.findViewById(R.id.tvEventTime);
                tvLocation = itemView.findViewById(R.id.tvEventLocation);
            }
        }
    }
}
