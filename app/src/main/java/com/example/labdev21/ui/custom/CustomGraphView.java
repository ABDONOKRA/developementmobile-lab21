package com.example.labdev21.ui.custom;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.View;
import com.example.labdev21.R;

import java.util.ArrayList;
import java.util.List;

/**
 * Composant graphique personnalisé pour afficher l'évolution des capteurs.
 * (Anciennement LineChartView)
 */
public class CustomGraphView extends View {

    private final List<Float> dataPoints = new ArrayList<>();
    private static final int HISTORY_LIMIT = 100;

    private final Paint paintAxes = new Paint();
    private final Paint paintCurve = new Paint();
    private final Paint paintLabels = new Paint();

    public CustomGraphView(Context context) {
        super(context);
        initDesign();
    }

    private void initDesign() {
        // Couleur des axes : Gris foncé
        paintAxes.setColor(Color.parseColor("#424242"));
        paintAxes.setStrokeWidth(4);

        // Couleur de la courbe : Indigo/Violet pour changer du bleu
        paintCurve.setColor(Color.parseColor("#7E57C2"));
        paintCurve.setStrokeWidth(6);
        paintCurve.setStyle(Paint.Style.STROKE);
        paintCurve.setAntiAlias(true);

        // Couleur du texte
        paintLabels.setColor(Color.BLACK);
        paintLabels.setTextSize(35);
    }

    public void pushData(float newVal) {
        if (dataPoints.size() >= HISTORY_LIMIT) {
            dataPoints.remove(0);
        }
        dataPoints.add(newVal);
        invalidate(); // Redessine la vue
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        int w = getWidth();
        int h = getHeight();
        float padding = 60f;

        // Dessin des axes X et Y
        canvas.drawLine(padding, h - padding, w - 30, h - padding, paintAxes);
        canvas.drawLine(padding, 30, padding, h - padding, paintAxes);

        if (dataPoints.size() < 2) {
            canvas.drawText(getContext().getString(R.string.waiting_data), padding + 20, h / 2, paintLabels);
            return;
        }

        float minVal = Float.MAX_VALUE;
        float maxVal = -Float.MAX_VALUE;

        for (float f : dataPoints) {
            minVal = Math.min(minVal, f);
            maxVal = Math.max(maxVal, f);
        }

        if (maxVal == minVal) maxVal = minVal + 1;

        Path graphPath = new Path();
        float drawingWidth = w - padding - 40;
        float drawingHeight = h - padding - 60;

        for (int i = 0; i < dataPoints.size(); i++) {
            float posX = padding + i * (drawingWidth / (HISTORY_LIMIT - 1));
            float normalized = (dataPoints.get(i) - minVal) / (maxVal - minVal);
            float posY = h - padding - (normalized * drawingHeight);

            if (i == 0) {
                graphPath.moveTo(posX, posY);
            } else {
                graphPath.lineTo(posX, posY);
            }
        }

        canvas.drawPath(graphPath, paintCurve);
        
        // Affichage des bornes
        String rangeInfo = "Min: " + String.format("%.2f", minVal) + " | Max: " + String.format("%.2f", maxVal);
        canvas.drawText(rangeInfo, padding + 10, 50, paintLabels);
    }
}