package com.example.labdev21.ui.fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.labdev21.R;
import com.example.labdev21.ui.custom.CustomGraphView;

/**
 * Fragment générique pour visualiser les données d'un capteur simple.
 * (Anciennement SensorGraphFragment)
 */
public class LiveMonitorFragment extends Fragment implements SensorEventListener {

    private static final String KEY_TYPE = "sensor_type";
    private static final String KEY_TITLE = "label_title";
    private static final String KEY_MODE = "calc_mode";

    private SensorManager sensorManager;
    private Sensor activeSensor;

    private TextView displayValue;
    private CustomGraphView graphicView;

    private int typeId;
    private String headerText;
    private String calculationMode;

    private final Handler simHandler = new Handler(Looper.getMainLooper());
    private float timeIndex = 0f;

    public static LiveMonitorFragment createInstance(int type, String title, String mode) {
        LiveMonitorFragment frag = new LiveMonitorFragment();
        Bundle data = new Bundle();
        data.putInt(KEY_TYPE, type);
        data.putString(KEY_TITLE, title);
        data.putString(KEY_MODE, mode);
        frag.setArguments(data);
        return frag;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) {
            typeId = getArguments().getInt(KEY_TYPE);
            headerText = getArguments().getString(KEY_TITLE);
            calculationMode = getArguments().getString(KEY_MODE);
        }

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        activeSensor = sensorManager.getDefaultSensor(typeId);

        LinearLayout mainLayout = new LinearLayout(requireContext());
        mainLayout.setOrientation(LinearLayout.VERTICAL);
        mainLayout.setPadding(40, 40, 40, 40);

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(headerText);
        tvTitle.setTextSize(24);
        tvTitle.setPadding(0, 0, 0, 30);

        displayValue = new TextView(requireContext());
        displayValue.setTextSize(18);
        displayValue.setPadding(0, 0, 0, 30);

        graphicView = new CustomGraphView(requireContext());
        graphicView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 650));

        mainLayout.addView(tvTitle);
        mainLayout.addView(displayValue);
        mainLayout.addView(graphicView);

        return mainLayout;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (activeSensor != null) {
            sensorManager.registerListener(this, activeSensor, SensorManager.SENSOR_DELAY_UI);
        } else {
            displayValue.setText(R.string.simulation_active);
            beginSimulation();
        }
    }

    @Override
    public void onPause() {
        super.onPause();
        sensorManager.unregisterListener(this);
        simHandler.removeCallbacksAndMessages(null);
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        float val = processValues(event.values);
        refreshDisplay(val);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    private float processValues(float[] rawData) {
        if ("MAGNITUDE".equals(calculationMode)) {
            return (float) Math.sqrt(rawData[0] * rawData[0] + rawData[1] * rawData[1] + rawData[2] * rawData[2]);
        }
        return rawData[0];
    }

    private void refreshDisplay(float value) {
        displayValue.setText(getString(R.string.detected_value, String.valueOf(value)));
        graphicView.pushData(value);
    }

    private void beginSimulation() {
        simHandler.postDelayed(new Runnable() {
            @Override
            public void run() {
                timeIndex++;
                float simVal;
                // Logique de simulation personnalisée
                switch (typeId) {
                    case Sensor.TYPE_AMBIENT_TEMPERATURE:
                        simVal = 22f + (float) Math.sin(timeIndex / 4f) * 2f;
                        break;
                    case Sensor.TYPE_RELATIVE_HUMIDITY:
                        simVal = 50f + (float) Math.cos(timeIndex / 6f) * 10f;
                        break;
                    default:
                        simVal = (float) Math.random() * 10;
                }
                refreshDisplay(simVal);
                simHandler.postDelayed(this, 1200);
            }
        }, 1200);
    }
}