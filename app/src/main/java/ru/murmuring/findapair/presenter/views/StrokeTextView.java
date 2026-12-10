package ru.murmuring.findapair.presenter.views;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.widget.AppCompatTextView;

public class StrokeTextView extends AppCompatTextView {

    private int strokeColor = Color.parseColor("#3D5A73");
    private float strokeWidthPx = 4f;

    public StrokeTextView(@NonNull Context context) {
        super(context);
    }

    public StrokeTextView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
    }

    public StrokeTextView(@NonNull Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
    }

    public void setStrokeColor(int strokeColor) {
        this.strokeColor = strokeColor;
        invalidate();
    }

    public void setStrokeWidthPx(float strokeWidthPx) {
        this.strokeWidthPx = strokeWidthPx;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        int textColor = getCurrentTextColor();
        float dynamicStrokeWidth = getTextSize() * 0.03f;

        // проход 1: обводка
        getPaint().setStyle(Paint.Style.STROKE);
        getPaint().setStrokeWidth(dynamicStrokeWidth);
        setTextColor(strokeColor);
        super.onDraw(canvas);

        // проход 2: заливка
        getPaint().setStyle(Paint.Style.FILL);
        setTextColor(textColor);
        super.onDraw(canvas);
    }
}
