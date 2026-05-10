package com.example.labdev21.logic;

import android.content.Context;
import android.hardware.Sensor;
import com.example.labdev21.R;

/**
 * Classe utilitaire pour transformer les données techniques d'un capteur en texte.
 * (Anciennement SensorFormatter)
 */
public class SensorDataConverter {

    /**
     * Génère un rapport textuel complet sur les caractéristiques d'un capteur.
     */
    public static String getFullSensorReport(Context ctx, Sensor s) {
        StringBuilder report = new StringBuilder();

        report.append(ctx.getString(R.string.sensor_id, String.valueOf(s.getId()))).append("\n");
        report.append(ctx.getString(R.string.sensor_name, s.getName())).append("\n");
        report.append(ctx.getString(R.string.sensor_vendor, s.getVendor())).append("\n");
        report.append(ctx.getString(R.string.sensor_version, String.valueOf(s.getVersion()))).append("\n");
        report.append(ctx.getString(R.string.sensor_type_string, s.getStringType())).append("\n");
        report.append(ctx.getString(R.string.sensor_type_int, s.getType())).append("\n");
        report.append(ctx.getString(R.string.sensor_resolution, s.getResolution())).append("\n");
        report.append(ctx.getString(R.string.sensor_power, s.getPower())).append("\n");
        report.append(ctx.getString(R.string.sensor_range, s.getMaximumRange())).append("\n");
        report.append(ctx.getString(R.string.sensor_delay, s.getMinDelay())).append("\n");

        return report.toString();
    }
}