package com.example.safeherai.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.safeherai.R;
import com.example.safeherai.data.model.ImageMatch;

import java.util.List;

public class ImageMatchesAdapter extends RecyclerView.Adapter<ImageMatchesAdapter.MatchViewHolder> {
    private List<ImageMatch> matchList;
    private final OnMatchClickListener listener;

    public interface OnMatchClickListener {
        void onMatchClick(ImageMatch match);
    }

    public ImageMatchesAdapter(List<ImageMatch> matchList, OnMatchClickListener listener) {
        this.matchList = matchList;
        this.listener = listener;
    }

    public void setMatchList(List<ImageMatch> matchList) {
        this.matchList = matchList;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public MatchViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_image_match, parent, false);
        return new MatchViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull MatchViewHolder holder, int position) {
        ImageMatch match = matchList.get(position);
        holder.tvPlatform.setText(match.getSourceUrl() != null && match.getSourceUrl().contains("instagram") ? "Instagram Match" : "Social Media / Web Match");
        holder.tvSourceUrl.setText(match.getSourceUrl());
        holder.tvConfidence.setText("Confidence: " + (int)(match.getConfidence() * 100) + "%");
        holder.tvStatusBadge.setText(match.getStatus() != null && match.getStatus().contains("verified") ? "Verified" : "Potential Reuse");
        holder.tvDetectedAt.setText(match.getDetectedAt() != null ? match.getDetectedAt() : "Detected");

        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onMatchClick(match);
            }
        });
    }

    @Override
    public int getItemCount() {
        return matchList == null ? 0 : matchList.size();
    }

    static class MatchViewHolder extends RecyclerView.ViewHolder {
        TextView tvPlatform, tvStatusBadge, tvSourceUrl, tvConfidence, tvDetectedAt;

        public MatchViewHolder(@NonNull View itemView) {
            super(itemView);
            tvPlatform = itemView.findViewById(R.id.tvPlatform);
            tvStatusBadge = itemView.findViewById(R.id.tvStatusBadge);
            tvSourceUrl = itemView.findViewById(R.id.tvSourceUrl);
            tvConfidence = itemView.findViewById(R.id.tvConfidence);
            tvDetectedAt = itemView.findViewById(R.id.tvDetectedAt);
        }
    }
}
