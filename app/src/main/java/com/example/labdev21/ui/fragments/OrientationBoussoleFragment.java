package com.example.labdev21.ui.fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.labdev21.R;

/**
 * Fragment calculant l'orientation de l'appareil (Boussole).
 * Combine l'accéléromètre et le magnétomètre.
 */
public class OrientationBoussoleFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accel;
    private Sensor magnet;

    private TextView directionLabel;

    private final float[] gravityData = new float[3];
    private final float[] magneticData = new float[3];

    private boolean gravityReady = false;
    private boolean magneticReady = false;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        directionLabel = new TextView(requireContext());
        directionLabel.setTextSize(24);
        directionLabel.setPadding(45, 45, 45, 45);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accel = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
        magnet = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD);

        return directionLabel;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accel != null) sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_UI);
        if (magnet != null) sensorManager.registerListener(this, magnet, SensorManager.SENSOR_DELAY_UI);

        if (accel == null || magnet == null) {
            directionLabel.setText(R.string.sensor_unavailable);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, gravityData, 0, 3);
            gravityReady = true;
        } else if (event.sensor.getType() == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, magneticData, 0, 3);
            magneticReady = true;
        }

        if (gravityReady && magneticReady) {
            updateCompass();
        }
    }

    private void updateCompass() {
        float[] rotationMat = new float[9];
        float[] orientationAngles = new float[3];

        if (SensorManager.getRotationMatrix(rotationMat, null, gravityData, magneticData)) {
            SensorManager.getOrientation(rotationMat, orientationAngles);

            float azimuthDeg = (float) Math.toDegrees(orientationAngles[0]);
            if (azimuthDeg < 0) azimuthDeg += 360f;

            String output = getString(R.string.compass_direction, azimuthDeg) + "\n" + getPointCardinal(azimuthDeg);
            directionLabel.setText(output);
        }
    }

    private String getPointCardinal(float angle) {
        if (angle >= 337.5 || angle < 22.5) return getString(R.string.dir_north);
        if (angle < 67.5) return getString(R.string.dir_north_east);
        if (angle < 112.5) return getString(R.string.dir_east);
        if (angle < 157.5) return getString(R.string.dir_south_east);
        if (angle < 202.5) return getString(R.string.dir_south);
        if (angle < 247.5) return getString(R.string.dir_south_west);
        if (angle < 292.5) return getString(R.string.dir_west);
        return getString(R.string.dir_north_west);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}