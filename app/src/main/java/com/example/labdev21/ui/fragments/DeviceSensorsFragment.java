package com.example.labdev21.ui.fragments;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorManager;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.labdev21.logic.SensorDataConverter;

import java.util.List;

/**
 * Fragment listant tous les composants de détection disponibles sur l'appareil.
 * (Anciennement SensorsListFragment)
 */
public class DeviceSensorsFragment extends Fragment {

    private SensorManager manager;
    private LinearLayout mainContainer;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        ScrollView scrollWrapper = new ScrollView(requireContext());
        
        mainContainer = new LinearLayout(requireContext());
        mainContainer.setOrientation(LinearLayout.VERTICAL);
        mainContainer.setPadding(30, 30, 30, 30);
        
        scrollWrapper.addView(mainContainer);

        manager = (SensorManager) requireActivity().getSystemService(Context.SENSOR_SERVICE);
        populateSensorList();

        return scrollWrapper;
    }

    private void populateSensorList() {
        List<Sensor> allSensors = manager.getSensorList(Sensor.TYPE_ALL);

        for (Sensor s : allSensors) {
            TextView infoText = new TextView(requireContext());
            infoText.setText(SensorDataConverter.getFullSensorReport(requireContext(), s));
            infoText.setTextSize(15);
            infoText.setPadding(20, 25, 20, 25);
            mainContainer.addView(infoText);

            // Petit séparateur visuel (Couleur personnalisée : Indigo clair)
            View divider = new View(requireContext());
            divider.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 3));
            divider.setBackgroundColor(0xFFD1C4E9); 
            mainContainer.addView(divider);
        }
    }
}