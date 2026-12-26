package com.example.safeherai.data.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class ProtectedImage implements Serializable {
    @SerializedName("protection_id")
    private String protectionId;

    @SerializedName("original_filename")
    private String originalFilename;

    @SerializedName("protected_image_url")
    private String protectedImageUrl;

    @SerializedName("sha256_hash")
    private String sha256Hash;

    @SerializedName("perceptual_hash")
    private String perceptualHash;

    @SerializedName("watermark_status")
    private String watermarkStatus;

    @SerializedName("file_size")
    private long fileSize;

    @SerializedName("image_format")
    private String imageFormat;

    @SerializedName("metadata_removed")
    private boolean metadataRemoved;

    @SerializedName("created_at")
    private String createdAt;

    // Getters and Setters
    public String getProtectionId() { return protectionId; }
    public void setProtectionId(String protectionId) { this.protectionId = protectionId; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public String getProtectedImageUrl() { return protectedImageUrl; }
    public void setProtectedImageUrl(String protectedImageUrl) { this.protectedImageUrl = protectedImageUrl; }

    public String getSha256Hash() { return sha256Hash; }
    public void setSha256Hash(String sha256Hash) { this.sha256Hash = sha256Hash; }

    public String getPerceptualHash() { return perceptualHash; }
    public void setPerceptualHash(String perceptualHash) { this.perceptualHash = perceptualHash; }

    public String getWatermarkStatus() { return watermarkStatus; }
    public void setWatermarkStatus(String watermarkStatus) { this.watermarkStatus = watermarkStatus; }

    public long getFileSize() { return fileSize; }
    public void setFileSize(long fileSize) { this.fileSize = fileSize; }

    public String getImageFormat() { return imageFormat; }
    public void setImageFormat(String imageFormat) { this.imageFormat = imageFormat; }

    public boolean isMetadataRemoved() { return metadataRemoved; }
    public void setMetadataRemoved(boolean metadataRemoved) { this.metadataRemoved = metadataRemoved; }

    public String getCreatedAt() { return createdAt; }
    public void setCreatedAt(String createdAt) { this.createdAt = createdAt; }
}
