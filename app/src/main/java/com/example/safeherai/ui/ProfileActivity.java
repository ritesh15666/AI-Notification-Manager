package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.example.safeherai.R;
import com.example.safeherai.security.TokenManager;
import com.example.safeherai.ui.auth.LoginActivity;
import com.google.android.material.button.MaterialButton;

public class ProfileActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        TokenManager tokenManager = new TokenManager(this);
        TextView tvProfileName = findViewById(R.id.tvProfileName);
        TextView tvProfileEmail = findViewById(R.id.tvProfileEmail);
        MaterialButton btnLogout = findViewById(R.id.btnLogout);

        tvProfileName.setText(tokenManager.getName());
        tvProfileEmail.setText(tokenManager.getEmail());

        btnLogout.setOnClickListener(v -> {
            tokenManager.clear();
            Intent intent = new Intent(ProfileActivity.this, LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
            finish();
        });
    }
}
