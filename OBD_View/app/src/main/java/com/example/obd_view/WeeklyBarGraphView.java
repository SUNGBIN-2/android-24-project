package com.example.obd_view;

import android.content.Context;
import android.graphics.*;
import android.util.AttributeSet;
import android.view.View;

public class WeeklyBarGraphView extends View {

    private float[] barValues = {0.5f, 0.45f, 0.35f, 0.5f, 0.55f, 0.58f, 0.9f};
    private final String[] labels = {"월", "화", "수", "목", "금", "토", "일"};

    private final Paint barPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF barRect = new RectF();

    public WeeklyBarGraphView(Context context) { super(context); init(); }
    public WeeklyBarGraphView(Context context, AttributeSet attrs) { super(context, attrs); init(); }
    public WeeklyBarGraphView(Context context, AttributeSet attrs, int defStyle) { super(context, attrs, defStyle); init(); }

    private void init() {
        textPaint.setColor(Color.parseColor("#AEB5C2"));
        textPaint.setTextSize(32f);
        textPaint.setTextAlign(Paint.Align.CENTER);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);

        float width = getWidth();
        float height = getHeight();

        float barWidth = width / 10f;
        float spacing = (width - (barWidth * 7)) / 8f;

        float maxHeight = height * 0.55f;
        float bottom = height * 0.85f;

        for (int i = 0; i < 7; i++) {
            float left = spacing + i * (barWidth + spacing);
            float barHeight = barValues[i] * maxHeight;
            float top = bottom - barHeight;

            // 일요일 강조 색
            if (i == 6) barPaint.setColor(Color.parseColor("#4D79FF"));
            else barPaint.setColor(Color.parseColor("#2A3040"));

            barRect.set(left, top, left + barWidth, bottom);
            canvas.drawRoundRect(barRect, 20f, 20f, barPaint);

            canvas.drawText(labels[i], left + (barWidth / 2f), bottom + 40f, textPaint);
        }
    }

    /** 외부에서 주간 데이터를 넣는 함수 */
    public void setValues(float[] values) {
        if (values.length == 7) {
            this.barValues = values;
            invalidate();
        }
    }
}
