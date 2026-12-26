package com.example.safeherai.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.ImageButton;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.R;
import com.example.safeherai.ui.adapters.ProtectedImagesAdapter;
import com.example.safeherai.ui.viewmodel.ProtectionViewModel;

public class MyImagesActivity extends AppCompatActivity {
    private ProtectionViewModel viewModel;
    private ProtectedImagesAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_my_images);

        ImageButton btnBack = findViewById(R.id.btnBack);
        btnBack.setOnClickListener(v -> finish());

        RecyclerView recyclerView = findViewById(R.id.recyclerViewImages);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        adapter = new ProtectedImagesAdapter(image -> {
            Intent intent = new Intent(MyImagesActivity.this, ImageDetailsActivity.class);
            intent.putExtra("protection_id", image.getProtectionId());
            startActivity(intent);
        });
        recyclerView.setAdapter(adapter);

        viewModel = new ViewModelProvider(this).get(ProtectionViewModel.class);
        viewModel.imageList.observe(this, images -> {
            if (images != null) {
                adapter.setImages(images);
            }
        });

        viewModel.fetchImages();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (viewModel != null) {
            viewModel.fetchImages();
        }
    }
}
