package com.example.statisticalcharts;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.text.DecimalFormat;
import java.util.ArrayList;

public class ChartView extends View {

    public static final int TYPE_BAR = 0;
    public static final int TYPE_LINE = 1;
    public static final int TYPE_PIE = 2;

    private static final int[] COLORS = {
            0xFF2563EB, 0xFF0F9D8A, 0xFFF59E0B, 0xFF9333EA,
            0xFFEF4444, 0xFF0891B2, 0xFF65A30D, 0xFFDB2777
    };

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final DecimalFormat format = new DecimalFormat("0.##");
    private ArrayList<DataItem> items = new ArrayList<>();
    private int chartType = TYPE_BAR;

    public ChartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        setLayerType(View.LAYER_TYPE_SOFTWARE, null);
    }

    public void setData(ArrayList<DataItem> data) {
        items = new ArrayList<>(data);
        invalidate();
    }

    public void setChartType(int type) {
        chartType = type;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawColor(0xFFFFFFFF);

        if (items == null || items.isEmpty()) return;

        if (chartType == TYPE_BAR) {
            drawBarChart(canvas);
        } else if (chartType == TYPE_LINE) {
            drawLineChart(canvas);
        } else {
            drawPieChart(canvas);
        }
    }

    private void drawBarChart(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float left = dp(48), right = w - dp(16);
        float top = dp(30), bottom = h - dp(88);
        float max = getMaxValue();
        float step = (right - left) / items.size();
        float barWidth = Math.min(dp(42), step * 0.58f);

        drawAxes(canvas, left, top, right, bottom);
        drawYLabels(canvas, left, top, bottom, max);

        for (int i = 0; i < items.size(); i++) {
            DataItem item = items.get(i);
            float centerX = left + step * (i + 0.5f);
            float barHeight = (float) (item.getValue() / max) * (bottom - top);
            float barTop = bottom - barHeight;

            paint.setColor(COLORS[i % COLORS.length]);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawRoundRect(centerX - barWidth / 2, barTop,
                    centerX + barWidth / 2, bottom, dp(5), dp(5), paint);

            drawCenteredText(canvas, format.format(item.getValue()),
                    centerX, Math.max(top + dp(12), barTop - dp(8)), dp(11), 0xFF263238);
            drawCategoryLabel(canvas, item.getTitle(), centerX, bottom + dp(22));
        }
    }

    private void drawLineChart(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float left = dp(48), right = w - dp(18);
        float top = dp(30), bottom = h - dp(88);
        float max = getMaxValue();
        float step = items.size() == 1 ? 0 : (right - left) / (items.size() - 1);

        drawAxes(canvas, left, top, right, bottom);
        drawYLabels(canvas, left, top, bottom, max);

        paint.setColor(0xFF2563EB);
        paint.setStrokeWidth(dp(3));
        paint.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < items.size() - 1; i++) {
            float x1 = left + i * step;
            float y1 = bottom - (float) (items.get(i).getValue() / max) * (bottom - top);
            float x2 = left + (i + 1) * step;
            float y2 = bottom - (float) (items.get(i + 1).getValue() / max) * (bottom - top);
            canvas.drawLine(x1, y1, x2, y2, paint);
        }

        for (int i = 0; i < items.size(); i++) {
            float x = left + i * step;
            float y = bottom - (float) (items.get(i).getValue() / max) * (bottom - top);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(0xFF0F766E);
            canvas.drawCircle(x, y, dp(5), paint);
            drawCenteredText(canvas, format.format(items.get(i).getValue()),
                    x, y - dp(13), dp(11), 0xFF263238);
            drawCategoryLabel(canvas, items.get(i).getTitle(), x, bottom + dp(22));
        }
    }

    private void drawPieChart(Canvas canvas) {
        float w = getWidth();
        float h = getHeight();
        float legendHeight = Math.min(dp(150), items.size() * dp(25));
        float availableHeight = h - legendHeight - dp(25);
        float diameter = Math.min(w - dp(48), availableHeight);
        diameter = Math.max(dp(100), diameter);
        float cx = w / 2f;
        float cy = Math.max(diameter / 2f + dp(12), availableHeight / 2f);
        float radius = diameter / 2f;
        RectF oval = new RectF(cx - radius, cy - radius, cx + radius, cy + radius);

        double total = 0;
        for (DataItem item : items) total += item.getValue();

        float startAngle = -90f;
        for (int i = 0; i < items.size(); i++) {
            float sweep = (float) (items.get(i).getValue() / total * 360.0);
            paint.setColor(COLORS[i % COLORS.length]);
            paint.setStyle(Paint.Style.FILL);
            canvas.drawArc(oval, startAngle, sweep, true, paint);

            float middle = (float) Math.toRadians(startAngle + sweep / 2f);
            float labelRadius = radius * 0.66f;
            float tx = cx + (float) Math.cos(middle) * labelRadius;
            float ty = cy + (float) Math.sin(middle) * labelRadius;
            if (sweep > 12) {
                String percent = format.format(items.get(i).getValue() / total * 100) + "%";
                drawCenteredText(canvas, percent, tx, ty, dp(11), 0xFFFFFFFF);
            }
            startAngle += sweep;
        }

        float legendY = h - legendHeight + dp(5);
        for (int i = 0; i < items.size(); i++) {
            int col = i / 5;
            int row = i % 5;
            float x = dp(18) + col * (w / Math.max(1, (items.size() + 4) / 5));
            float y = legendY + row * dp(25);

            paint.setStyle(Paint.Style.FILL);
            paint.setColor(COLORS[i % COLORS.length]);
            canvas.drawRect(x, y - dp(9), x + dp(11), y + dp(2), paint);

            paint.setColor(0xFF263238);
            paint.setTextSize(dp(10));
            paint.setStyle(Paint.Style.FILL);
            String label = items.get(i).getTitle() + ": " +
                    format.format(items.get(i).getValue());
            canvas.drawText(ellipsize(label, 22), x + dp(16), y, paint);
        }
    }

    private void drawAxes(Canvas canvas, float left, float top, float right, float bottom) {
        paint.setColor(0xFF607D8B);
        paint.setStrokeWidth(dp(1.3f));
        paint.setStyle(Paint.Style.STROKE);
        canvas.drawLine(left, top, left, bottom, paint);
        canvas.drawLine(left, bottom, right, bottom, paint);

        paint.setColor(0xFFE6EAF0);
        paint.setStrokeWidth(dp(1));
        for (int i = 1; i <= 4; i++) {
            float y = bottom - (bottom - top) * i / 4f;
            canvas.drawLine(left, y, right, y, paint);
        }
    }

    private void drawYLabels(Canvas canvas, float left, float top, float bottom, float max) {
        paint.setColor(0xFF546E7A);
        paint.setTextSize(dp(10));
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i <= 4; i++) {
            float value = max * i / 4f;
            float y = bottom - (bottom - top) * i / 4f + dp(4);
            canvas.drawText(format.format(value), dp(5), y, paint);
        }
    }

    private void drawCategoryLabel(Canvas canvas, String label, float centerX, float y) {
        drawCenteredText(canvas, ellipsize(label, 9), centerX, y, dp(10), 0xFF37474F);
    }

    private void drawCenteredText(Canvas canvas, String text, float x, float y,
                                  float size, int color) {
        paint.setColor(color);
        paint.setTextSize(size);
        paint.setTextAlign(Paint.Align.CENTER);
        paint.setStyle(Paint.Style.FILL);
        canvas.drawText(text, x, y, paint);
        paint.setTextAlign(Paint.Align.LEFT);
    }

    private float getMaxValue() {
        double max = 0;
        for (DataItem item : items) max = Math.max(max, item.getValue());
        return max <= 0 ? 1f : (float) max * 1.12f;
    }

    private String ellipsize(String value, int maxLength) {
        if (value.length() <= maxLength) return value;
        return value.substring(0, Math.max(1, maxLength - 1)) + "…";
    }

    private float dp(float value) {
        return value * getResources().getDisplayMetrics().density;
    }
}
