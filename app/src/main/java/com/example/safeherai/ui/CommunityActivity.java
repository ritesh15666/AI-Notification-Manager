package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.MainActivity;
import com.example.safeherai.R;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;

public class CommunityActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_community);

        BottomNavigationView bottomNav = findViewById(R.id.bottomNav);
        bottomNav.setSelectedItemId(R.id.nav_community);
        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_home) {
                startActivity(new Intent(CommunityActivity.this, MainActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_community) {
                return true;
            } else if (id == R.id.nav_protect) {
                startActivity(new Intent(CommunityActivity.this, ImageSelectionActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_activity) {
                startActivity(new Intent(CommunityActivity.this, ActivityNotificationsActivity.class));
                finish();
                return true;
            } else if (id == R.id.nav_profile) {
                startActivity(new Intent(CommunityActivity.this, ProfileActivity.class));
                finish();
                return true;
            }
            return false;
        });

        MaterialButton btnNewPost = findViewById(R.id.btnNewPost);
        btnNewPost.setOnClickListener(v -> Toast.makeText(this, "Create Community Post feature opening...", Toast.LENGTH_SHORT).show());
    }
}
