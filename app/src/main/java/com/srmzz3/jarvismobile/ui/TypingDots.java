package com.srmzz3.jarvismobile.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.view.View;
import android.view.animation.LinearInterpolator;

public final class TypingDots extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int dot;
    private float phase;
    private ValueAnimator animator;

    public TypingDots(Context context) {
        super(context);
        dot = Palette.dp(context, 3);
        paint.setColor(Palette.ARC);
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(Palette.dp(getContext(), 44), Palette.dp(getContext(), 20));
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        animator = ValueAnimator.ofFloat(0f, 1f);
        animator.setDuration(1100);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(a -> { phase = (float) a.getAnimatedValue(); invalidate(); });
        animator.start();
    }

    @Override protected void onDetachedFromWindow() {
        if (animator != null) animator.cancel();
        super.onDetachedFromWindow();
    }

    @Override protected void onDraw(Canvas canvas) {
        float cy = getHeight() / 2f;
        for (int i = 0; i < 3; i++) {
            float p = (phase + (2 - i) * .14f) % 1f;
            float wave = (float) Math.sin(p * Math.PI * 2);
            paint.setAlpha((int) (110 + 145 * Math.max(0, wave)));
            canvas.drawCircle(dot * 2 + i * dot * 4.2f, cy - dot * Math.max(0, wave), dot, paint);
        }
    }
}
