package com.example.safeherai.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.safeherai.R;
import com.example.safeherai.data.model.ProtectedImage;

import java.util.ArrayList;
import java.util.List;

public class ProtectedImagesAdapter extends RecyclerView.Adapter<ProtectedImagesAdapter.ViewHolder> {
    private List<ProtectedImage> images = new ArrayList<>();
    private final OnItemClickListener listener;

    public interface OnItemClickListener {
        void onItemClick(ProtectedImage image);
    }

    public ProtectedImagesAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void setImages(List<ProtectedImage> images) {
        this.images = images;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_protected_image, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ProtectedImage image = images.get(position);
        holder.tvImageName.setText(image.getOriginalFilename());
        holder.tvProtectionDate.setText("ID: " + image.getProtectionId().substring(0, 8) + "...");
        holder.tvStatus.setText("Status: " + image.getWatermarkStatus());

        String imageUrl = com.example.safeherai.data.network.ApiClient.BASE_URL.replaceAll("/$", "") + image.getProtectedImageUrl();
        Glide.with(holder.itemView.getContext())
                .load(imageUrl)
                .into(holder.ivThumbnail);

        holder.itemView.setOnClickListener(v -> listener.onItemClick(image));
    }

    @Override
    public int getItemCount() {
        return images.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        ImageView ivThumbnail;
        TextView tvImageName, tvProtectionDate, tvStatus;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            ivThumbnail = itemView.findViewById(R.id.ivThumbnail);
            tvImageName = itemView.findViewById(R.id.tvImageName);
            tvProtectionDate = itemView.findViewById(R.id.tvProtectionDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
        }
    }
}
