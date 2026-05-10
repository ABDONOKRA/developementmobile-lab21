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
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.labdev21.R;
import com.example.labdev21.ui.custom.CustomGraphView;

/**
 * Fragment pour suivre les mouvements complexes (Accéléromètre, Gyroscope).
 * (Anciennement MotionSensorFragment)
 */
public class MotionTrackerFragment extends Fragment implements SensorEventListener {

    private static final String PARAM_TYPE = "sensor_type";
    private static final String PARAM_LABEL = "display_label";

    private SensorManager sensorManager;
    private Sensor movementSensor;

    private TextView detailView;
    private CustomGraphView chart;

    private int typeCode;
    private String header;

    public static MotionTrackerFragment newInstance(int type, String label) {
        MotionTrackerFragment fragment = new MotionTrackerFragment();
        Bundle args = new Bundle();
        args.putInt(PARAM_TYPE, type);
        args.putString(PARAM_LABEL, label);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        if (getArguments() != null) {
            typeCode = getArguments().getInt(PARAM_TYPE);
            header = getArguments().getString(PARAM_LABEL);
        }

        sensorManager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        movementSensor = sensorManager.getDefaultSensor(typeCode);

        LinearLayout root = new LinearLayout(requireContext());
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(35, 35, 35, 35);

        TextView tvTitle = new TextView(requireContext());
        tvTitle.setText(header);
        tvTitle.setTextSize(22);

        detailView = new TextView(requireContext());
        detailView.setTextSize(17);
        detailView.setPadding(0, 25, 0, 25);

        chart = new CustomGraphView(requireContext());
        chart.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 600));

        root.addView(tvTitle);
        root.addView(detailView);
        root.addView(chart);

        return root;
    }

    @Override
    public void onResume() {
        super.onResume();
        if (movementSensor != null) {
            sensorManager.registerListener(this, movementSensor, SensorManager.SENSOR_DELAY_NORMAL);
        } else {
            detailView.setText(R.string.sensor_unavailable);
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

        // Calcul de la norme (magnitude) du vecteur 3D
        float totalMagnitude = (float) Math.sqrt(x * x + y * y + z * z);

        String info = getString(R.string.axis_x, x) + "\n"
                    + getString(R.string.axis_y, y) + "\n"
                    + getString(R.string.axis_z, z) + "\n"
                    + getString(R.string.magnitude, totalMagnitude);

        detailView.setText(info);
        chart.pushData(totalMagnitude);
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}
}