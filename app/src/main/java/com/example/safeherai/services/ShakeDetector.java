package com.example.safeherai.services;

import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;

public class ShakeDetector implements SensorEventListener {
    private static final float DEFAULT_SHAKE_THRESHOLD_GRAVITY = 2.7f;
    private static final int SHAKE_SLOP_TIME_MS = 500;
    private static final int SHAKE_COUNT_RESET_TIME_MS = 3000;
    private static final long COOLDOWN_TIME_MS = 5000;

    private OnShakeListener listener;
    private long lastShakeTimestamp = 0;
    private long shakeTimestamp = 0;
    private int shakeCount = 0;
    private float shakeThreshold = DEFAULT_SHAKE_THRESHOLD_GRAVITY;

    public interface OnShakeListener {
        void onShake(int count);
    }

    public void setOnShakeListener(OnShakeListener listener) {
        this.listener = listener;
    }

    public void setSensitivity(float threshold) {
        this.shakeThreshold = threshold;
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // Not used
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (listener == null) return;

        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            float x = event.values[0];
            float y = event.values[1];
            float z = event.values[2];

            float gX = x / SensorManager.GRAVITY_EARTH;
            float gY = y / SensorManager.GRAVITY_EARTH;
            float gZ = z / SensorManager.GRAVITY_EARTH;

            // gForce will be close to 1 when there is no movement.
            float gForce = (float) Math.sqrt(gX * gX + gY * gY + gZ * gZ);

            if (gForce > shakeThreshold) {
                long now = System.currentTimeMillis();

                // Ignore shake events too close to each other (slop time)
                if (shakeTimestamp + SHAKE_SLOP_TIME_MS > now) {
                    return;
                }

                // Check cooldown
                if (lastShakeTimestamp + COOLDOWN_TIME_MS > now) {
                    return;
                }

                if (shakeTimestamp + SHAKE_COUNT_RESET_TIME_MS < now) {
                    shakeCount = 0;
                }

                shakeTimestamp = now;
                shakeCount++;

                if (shakeCount >= 3) {
                    lastShakeTimestamp = now;
                    shakeCount = 0;
                    listener.onShake(shakeCount);
                }
            }
        }
    }
}
