package com.example.safeherai.data.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ImageMatch implements Serializable {
    @SerializedName("id")
    private String id;

    @SerializedName("protection_id")
    private String protectionId;

    @SerializedName("source_url")
    private String sourceUrl;

    @SerializedName("similarity_score")
    private double similarityScore;

    @SerializedName("confidence")
    private double confidence;

    @SerializedName("status")
    private String status;

    @SerializedName("detected_at")
    private String detectedAt;

    public String getId() { return id; }
    public String getProtectionId() { return protectionId; }
    public String getSourceUrl() { return sourceUrl; }
    public double getSimilarityScore() { return similarityScore; }
    public double getConfidence() { return confidence; }
    public String getStatus() { return status; }
    public String getDetectedAt() { return detectedAt; }
}
