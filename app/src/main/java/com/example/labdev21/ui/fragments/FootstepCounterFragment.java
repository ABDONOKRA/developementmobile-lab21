package com.example.labdev21.ui.fragments;

import android.Manifest;
import android.content.Context;
import android.content.pm.PackageManager;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Build;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.labdev21.R;

/**
 * Fragment gérant le comptage des pas avec gestion des permissions.
 * (Anciennement StepCounterFragment)
 */
public class FootstepCounterFragment extends Fragment implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor stepSensor;
    private TextView stepDisplay;

    private float startSteps = -1;

    // Gestionnaire de demande de permission moderne
    private final ActivityResultLauncher<String> requestPermissionLauncher =
            registerForActivityResult(new ActivityResultContracts.RequestPermission(), isGranted -> {
                if (isGranted) {
                    activateStepSensor();
                } else {
                    stepDisplay.setText(R.string.permission_denied);
                }
            });

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        stepDisplay = new TextView(requireContext());
        stepDisplay.setTextSize(21);
        stepDisplay.setPadding(40, 40, 40, 40);

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        stepSensor = sensorManager.getDefaultSensor(Sensor.TYPE_STEP_COUNTER);

        return stepDisplay;
    }

    @Override
    public void onResume() {
        super.onResume();

        if (stepSensor == null) {
            stepDisplay.setText(R.string.sensor_unavailable);
            return;
        }

        // Vérification de la permission pour Android 10+
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACTIVITY_RECOGNITION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissionLauncher.launch(Manifest.permission.ACTIVITY_RECOGNITION);
        } else {
            activateStepSensor();
        }
    }

    private void activateStepSensor() {
        sensorManager.registerListener(this, stepSensor, SensorManager.SENSOR_DELAY_NORMAL);
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this); // Important pour la batterie
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float currentTotal = event.values[0];

        if (startSteps < 0) {
            startSteps = currentTotal;
        }

        int sessionSteps = (int) (currentTotal - startSteps);

        String text = getString(R.string.steps_since_boot, (int) currentTotal) + "\n\n"
                    + getString(R.string.steps_session, sessionSteps);
        
        stepDisplay.setText(text);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}