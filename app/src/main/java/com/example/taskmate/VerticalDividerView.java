package com.example.taskmate;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

public class VerticalDividerView extends View {

    private Paint dividerPaint;

    public VerticalDividerView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init(context);
    }

    private void init(Context context) {
        dividerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        // Use the divider color from your colors.xml
        dividerPaint.setColor(ContextCompat.getColor(context, R.color.todays_task_divider));
        // You specified a 0.3px stroke elsewhere, which translates to a thin line.
        // Adjusting stroke width as desired. Let's make it about 2dp wide.
        dividerPaint.setStrokeWidth(2f);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        // Draws a basic vertical line from top to bottom through the view's center
        canvas.drawLine(getWidth() / 2f, 0, getWidth() / 2f, getHeight(), dividerPaint);
    }
}