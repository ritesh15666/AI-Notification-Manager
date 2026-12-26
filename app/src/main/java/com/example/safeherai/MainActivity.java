package com.example.safeherai;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.safeherai.security.TokenManager;
import com.example.safeherai.ui.ImageSelectionActivity;
import com.example.safeherai.ui.MyImagesActivity;
import com.example.safeherai.ui.ProfileActivity;
import com.example.safeherai.ui.VerifyImageActivity;
import com.example.safeherai.ui.safetysystem.SafetyDashboardActivity;
import com.example.safeherai.ui.viewmodel.ProtectionViewModel;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

public class MainActivity extends AppCompatActivity {
    private ProtectionViewModel viewModel;
    private TextView tvProtectedCount;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        viewModel = new ViewModelProvider(this).get(ProtectionViewModel.class);
        tvProtectedCount = findViewById(R.id.tvProtectedCount);

        MaterialButton btnChooseImage = findViewById(R.id.btnChooseImage);
        btnChooseImage.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ImageSelectionActivity.class);
            startActivity(intent);
        });

        MaterialButton btnViewMyImages = findViewById(R.id.btnViewMyImages);
        btnViewMyImages.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, MyImagesActivity.class);
            startActivity(intent);
        });

        MaterialButton btnVerifyImageDashboard = findViewById(R.id.btnVerifyImageDashboard);
        btnVerifyImageDashboard.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, VerifyImageActivity.class);
            startActivity(intent);
        });

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_home);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_protect) {
                startActivity(new Intent(MainActivity.this, ImageSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_images) {
                startActivity(new Intent(MainActivity.this, MyImagesActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_safety) {
                startActivity(new Intent(MainActivity.this, SafetyDashboardActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_home) {
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(MainActivity.this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });

        viewModel.imageList.observe(this, images -> {
            if (images != null) {
                tvProtectedCount.setText(String.valueOf(images.size()));
            }
        });

        viewModel.fetchImages();
    }
}
