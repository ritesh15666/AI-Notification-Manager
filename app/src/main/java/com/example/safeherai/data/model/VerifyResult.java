package com.example.safeherai.data.model;

import com.google.gson.annotations.SerializedName;
import java.io.Serializable;

public class VerifyResult implements Serializable {
    @SerializedName("protection_id")
    private String protectionId;

    @SerializedName("valid")
    private boolean valid;

    @SerializedName("watermark_detected")
    private boolean watermarkDetected;

    @SerializedName("fingerprint_match")
    private boolean fingerprintMatch;

    @SerializedName("message")
    private String message;

    @SerializedName("confidence")
    private double confidence;

    // Getters
    public String getProtectionId() { return protectionId; }
    public boolean isValid() { return valid; }
    public boolean isWatermarkDetected() { return watermarkDetected; }
    public boolean isFingerprintMatch() { return fingerprintMatch; }
    public String getMessage() { return message; }
    public double getConfidence() { return confidence; }
}
