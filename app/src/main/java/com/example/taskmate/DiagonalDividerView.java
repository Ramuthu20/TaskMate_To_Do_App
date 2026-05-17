package com.example.taskmate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class DiagonalDividerView extends View {

    private Paint dividerPaint;

    public DiagonalDividerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        dividerPaint.setColor(ContextCompat.getColor(context, R.color.todays_task_divider));
        dividerPaint.setStrokeWidth(3f); // Slightly thicker than the simple vertical line
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // Draws from bottom-left corner to top-right corner
        canvas.drawLine(0, getHeight(), getWidth(), 0, dividerPaint);
    }
}