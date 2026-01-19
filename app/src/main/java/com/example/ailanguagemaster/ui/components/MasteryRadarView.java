package com.example.ailanguagemaster.ui.components;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import com.example.ailanguagemaster.data.model.Mastery;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MasteryRadarView extends View {
    private List<Mastery> masteryList = new ArrayList<>();
    private Map<String, String> skillLabels;

    private Paint gridPaint;
    private Paint axisPaint;
    private Paint dataPaint;
    private Paint labelPaint;

    public MasteryRadarView(Context context) {
        super(context);
        init();
    }

    public MasteryRadarView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    private void init() {
        gridPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        gridPaint.setColor(Color.parseColor("#334155"));
        gridPaint.setStyle(Paint.Style.STROKE);
        gridPaint.setStrokeWidth(2f);
        // Add dashing to grid lines
        gridPaint.setPathEffect(new android.graphics.DashPathEffect(new float[]{10, 10}, 0));

        axisPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        axisPaint.setColor(Color.parseColor("#334155"));
        axisPaint.setStrokeWidth(2f);

        dataPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dataPaint.setColor(Color.parseColor("#135BEC")); // Primary color from mockup
        dataPaint.setStyle(Paint.Style.FILL_AND_STROKE);
        dataPaint.setAlpha(100);
        dataPaint.setStrokeWidth(4f);

        labelPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        labelPaint.setColor(Color.parseColor("#94A3B8")); // Secondary text color
        labelPaint.setTextSize(24f);
        labelPaint.setTextAlign(Paint.Align.CENTER);
        labelPaint.setTypeface(android.graphics.Typeface.create("sans-serif", android.graphics.Typeface.BOLD));
    }

    public void setData(List<Mastery> masteryList, Map<String, String> skillLabels) {
        this.masteryList = masteryList;
        this.skillLabels = skillLabels;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (masteryList == null || masteryList.isEmpty()) {
            // Mock data for 5 axes if empty
            masteryList = new ArrayList<>();
            masteryList.add(new Mastery("user", "READING", 0.7, null));
            masteryList.add(new Mastery("user", "VOCAB", 0.8, null));
            masteryList.add(new Mastery("user", "GRAMMAR", 0.6, null));
            masteryList.add(new Mastery("user", "WRITING", 0.5, null));
            masteryList.add(new Mastery("user", "LOGIC", 0.9, null));
        }

        int numSkills = masteryList.size(); // Support any number, but usually 5
        float centerX = getWidth() / 2f;
        float centerY = getHeight() / 2f;
        float radius = Math.min(centerX, centerY) * 0.75f;
        float angleStep = (float) (2 * Math.PI / numSkills);

        // Draw background grid (4 levels as per mockup)
        for (int i = 1; i <= 4; i++) {
            float r = radius * i / 4f;
            canvas.drawCircle(centerX, centerY, r, gridPaint);
        }

        // Draw axes and data
        Path dataPath = new Path();
        for (int i = 0; i < numSkills; i++) {
            float angle = i * angleStep - (float) (Math.PI / 2);
            float xEnd = centerX + radius * (float) Math.cos(angle);
            float yEnd = centerY + radius * (float) Math.sin(angle);
            canvas.drawLine(centerX, centerY, xEnd, yEnd, axisPaint);

            // Labels
            String label = skillLabels != null ? skillLabels.get(masteryList.get(i).getSkillTagId()) : masteryList.get(i).getSkillTagId();
            if (label == null) label = masteryList.get(i).getSkillTagId();
            
            float labelR = radius + 30f;
            float lx = centerX + labelR * (float) Math.cos(angle);
            float ly = centerY + labelR * (float) Math.sin(angle);
            
            // Adjust label Y for bottom labels
            if (ly > centerY) ly += 20f;
            
            canvas.drawText(label.toUpperCase(), lx, ly, labelPaint);

            // Data point
            float valR = radius * (float) masteryList.get(i).getProbability();
            float vx = centerX + valR * (float) Math.cos(angle);
            float vy = centerY + valR * (float) Math.sin(angle);
            if (i == 0) dataPath.moveTo(vx, vy);
            else dataPath.lineTo(vx, vy);
            
            // Draw small circle at each data point
            Paint dotPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
            dotPaint.setColor(Color.parseColor("#135BEC"));
            canvas.drawCircle(vx, vy, 6f, dotPaint);
        }
        dataPath.close();
        
        // Draw the filled polygon for mastery
        canvas.drawPath(dataPath, dataPaint);
    }
}
