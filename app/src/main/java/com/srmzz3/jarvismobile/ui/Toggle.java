package com.srmzz3.jarvismobile.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.view.HapticFeedbackConstants;
import android.view.View;

public final class Toggle extends View {
    public interface Listener { void onChanged(boolean on); }

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF track = new RectF();
    private boolean on;
    private float progress;
    private Listener listener;

    public Toggle(Context context, boolean initial) {
        super(context);
        on = initial;
        progress = initial ? 1f : 0f;
        setClickable(true);
        setFocusable(true);
        setOnClickListener(v -> {
            performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
            if (listener != null) listener.onChanged(!on);
        });
    }

    public void setListener(Listener l) { listener = l; }
    public boolean isOn() { return on; }

    public void setOn(boolean value) {
        if (value == on) return;
        on = value;
        ValueAnimator a = ValueAnimator.ofFloat(progress, on ? 1f : 0f);
        a.setDuration(180);
        a.addUpdateListener(x -> { progress = (float) x.getAnimatedValue(); invalidate(); });
        a.start();
    }

    @Override protected void onMeasure(int w, int h) {
        setMeasuredDimension(Palette.dp(getContext(), 50), Palette.dp(getContext(), 30));
    }

    @Override protected void onDraw(Canvas canvas) {
        float w = getWidth(), h = getHeight();
        track.set(0, 0, w, h);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(blend(Palette.RAISED, Palette.alpha(Palette.ARC, .85f), progress));
        canvas.drawRoundRect(track, h / 2, h / 2, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Palette.dp(getContext(), 1));
        paint.setColor(Palette.LINE_STRONG);
        canvas.drawRoundRect(track, h / 2, h / 2, paint);
        float pad = Palette.dp(getContext(), 4), r = h / 2 - pad;
        float x = pad + r + progress * (w - 2 * pad - 2 * r);
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(progress > .5f ? Palette.BG : Palette.MUTED);
        canvas.drawCircle(x, h / 2, r, paint);
    }

    private static int blend(int a, int b, float t) {
        int aa = (a >>> 24), ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255;
        int ba = (b >>> 24), br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255;
        return ((int) (aa + (ba - aa) * t) << 24) | ((int) (ar + (br - ar) * t) << 16)
                | ((int) (ag + (bg - ag) * t) << 8) | (int) (ab + (bb - ab) * t);
    }
}
