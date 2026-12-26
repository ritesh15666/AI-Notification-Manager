package com.example.safeherai.ui.safetysystem;

import android.Manifest;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import com.example.safeherai.R;
import com.example.safeherai.data.network.ApiClient;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;
import com.google.android.material.button.MaterialButton;

import java.util.HashMap;
import java.util.Map;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class EmergencySosActivity extends AppCompatActivity {
    private TextView tvCountdown, tvStatus;
    private CountDownTimer countDownTimer;
    private FusedLocationProviderClient fusedLocationClient;
    private boolean isCancelled = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency_sos);

        tvCountdown = findViewById(R.id.tvCountdown);
        tvStatus = findViewById(R.id.tvStatus);
        MaterialButton btnCancelSos = findViewById(R.id.btnCancelSos);

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        btnCancelSos.setOnClickListener(v -> {
            isCancelled = true;
            if (countDownTimer != null) countDownTimer.cancel();
            Toast.makeText(this, "Emergency alert cancelled", Toast.LENGTH_SHORT).show();
            finish();
        });

        startSosCountdown();
    }

    private void startSosCountdown() {
        countDownTimer = new CountDownTimer(5000, 1000) {
            @Override
            public void onTick(long millisUntilFinished) {
                tvCountdown.setText(String.valueOf(millisUntilFinished / 1000));
            }

            @Override
            public void onFinish() {
                if (!isCancelled) {
                    tvCountdown.setText("0");
                    tvStatus.setText("Alert sent! Dispatching emergency event...");
                    dispatchEmergencyEvent();
                }
            }
        }.start();
    }

    private void dispatchEmergencyEvent() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            sendEmergencyRequest(null, null);
            return;
        }

        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            Double lat = location != null ? location.getLatitude() : null;
            Double lng = location != null ? location.getLongitude() : null;
            sendEmergencyRequest(lat, lng);
        });
    }

    private void sendEmergencyRequest(Double lat, Double lng) {
        Map<String, Object> body = new HashMap<>();
        body.put("trigger_type", "sos");
        if (lat != null && lng != null) {
            body.put("latitude", lat);
            body.put("longitude", lng);
        }

        ApiClient.getApiService(this).triggerEmergencyEvent(body).enqueue(new Callback<Map<String, Object>>() {
            @Override
            public void onResponse(Call<Map<String, Object>> call, Response<Map<String, Object>> response) {
                if (response.isSuccessful()) {
                    Toast.makeText(EmergencySosActivity.this, "Emergency Alert Dispatched Successfully", Toast.LENGTH_LONG).show();
                } else {
                    Toast.makeText(EmergencySosActivity.this, "Failed to dispatch alert", Toast.LENGTH_SHORT).show();
                }
                finish();
            }

            @Override
            public void onFailure(Call<Map<String, Object>> call, Throwable t) {
                Toast.makeText(EmergencySosActivity.this, "Network error: " + t.getMessage(), Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
    }
}
