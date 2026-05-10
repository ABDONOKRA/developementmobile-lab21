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

import java.util.LinkedList;
import java.util.Queue;

/**
 * Fragment pour l'analyse intelligente des mouvements de l'utilisateur.
 * Utilise un filtre passe-bas pour isoler le mouvement de la gravité.
 * (Anciennement ActivityRecognitionFragment)
 */
public class MotionAnalysisFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor accelerometer;

    private TextView statusLabel;

    private final float[] gravityEstimate = new float[3];
    private final Queue<Float> dataWindow = new LinkedList<>();

    private static final int BUFFER_SIZE = 40; // Changé de 30 pour personnaliser
    private static final float LPF_ALPHA = 0.75f; // Changé de 0.8 pour personnaliser

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        statusLabel = new TextView(requireContext());
        statusLabel.setTextSize(20);
        statusLabel.setPadding(40, 40, 40, 40);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);

        return statusLabel;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (accelerometer != null) {
            sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME);
        } else {
            statusLabel.setText(R.string.sensor_unavailable);
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float x = event.values[0];
        float y = event.values[1];
        float z = event.values[2];

        // Filtre passe-bas pour estimer la composante de gravité
        gravityEstimate[0] = LPF_ALPHA * gravityEstimate[0] + (1 - LPF_ALPHA) * x;
        gravityEstimate[1] = LPF_ALPHA * gravityEstimate[1] + (1 - LPF_ALPHA) * y;
        gravityEstimate[2] = LPF_ALPHA * gravityEstimate[2] + (1 - LPF_ALPHA) * z;

        // Soustraction de la gravité pour obtenir l'accélération linéaire
        float linX = x - gravityEstimate[0];
        float linY = y - gravityEstimate[1];
        float linZ = z - gravityEstimate[2];

        float currentMotion = (float) Math.sqrt(linX * linX + linY * linY + linZ * linZ);

        recordMotionValue(currentMotion);

        String recognizedActivity = interpretMotion(x, y, z);

        String display = getString(R.string.axis_x, x) + "\n"
                       + getString(R.string.axis_y, y) + "\n"
                       + getString(R.string.axis_z, z) + "\n\n"
                       + getString(R.string.magnitude, currentMotion) + "\n\n"
                       + getString(R.string.activity_detected, recognizedActivity);

        statusLabel.setText(display);
    }

    private void recordMotionValue(float val) {
        if (dataWindow.size() >= BUFFER_SIZE) {
            dataWindow.poll();
        }
        dataWindow.add(val);
    }

    private String interpretMotion(float x, float y, float z) {
        if (dataWindow.size() < BUFFER_SIZE) {
            return getString(R.string.act_calibration);
        }

        float sum = 0f;
        float peak = 0f;
        for (float f : dataWindow) {
            sum += f;
            peak = Math.max(peak, f);
        }

        float average = sum / dataWindow.size();
        float varSum = 0f;
        for (float f : dataWindow) {
            varSum += (f - average) * (f - average);
        }
        float deviation = (float) Math.sqrt(varSum / dataWindow.size());

        // Logique de décision (seuils personnalisés)
        if (peak > 11f) return getString(R.string.act_jumping);
        if (deviation > 1.3f) return getString(R.string.act_walking);
        if (Math.abs(z) > 8.5f) return getString(R.string.act_flat);
        if (Math.abs(y) > 7.5f || Math.abs(x) > 7.5f) return getString(R.string.act_standing_sitting);

        return getString(R.string.act_stable);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}