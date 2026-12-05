package com.srmzz3.jarvismobile.ui;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.os.SystemClock;
import android.view.View;
import android.view.animation.LinearInterpolator;

import java.util.ArrayList;
import java.util.Iterator;

public final class CoreView extends View {
    public enum State { IDLE, LISTENING, PROCESSING, RESPONDING, OFFLINE }

    private static final class Preset {
        final float spin, glow, open, breath, scan, ripple, dir, white;
        Preset(float spin, float glow, float open, float breath, float scan, float ripple, float dir, float white) {
            this.spin = spin; this.glow = glow; this.open = open; this.breath = breath;
            this.scan = scan; this.ripple = ripple; this.dir = dir; this.white = white;
        }
    }

    private static final Preset[] PRESETS = {
            new Preset(0.05f, 0.50f, 0.30f, 0.030f, 0, 0f, 1, 0.1f),
            new Preset(0.12f, 0.78f, 0.60f, 0.040f, 0, 1.6f, -1, 0.2f),
            new Preset(1.00f, 0.85f, 0.12f, 0.070f, 1, 0f, 1, 0.3f),
            new Preset(0.28f, 1.00f, 1.00f, 0.060f, 0, 0.8f, 1, 0.6f),
            new Preset(0.02f, 0.16f, 0.08f, 0.015f, 0, 0f, 1, 0f)
    };

    private static final class Ripple {
        final long start;
        final int dir;
        Ripple(long start, int dir) { this.start = start; this.dir = dir; }
    }

    private static final float TAU = (float) (Math.PI * 2);

    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private final Path petal = new Path();
    private final ArrayList<Ripple> ripples = new ArrayList<>();
    private State state = State.IDLE;
    private float spin = .05f, glow = .5f, open = .3f, breath = .03f, scan, white = .1f, dir = 1;
    private float angle, scanAngle;
    private long lastTick, lastRipple;
    private ValueAnimator clock;

    public CoreView(Context context) {
        super(context);
        paint.setStrokeCap(Paint.Cap.ROUND);
    }

    public State getState() { return state; }

    public void setState(State next) {
        if (next == state) return;
        state = next;
        if (next == State.OFFLINE) ripples.clear();
        invalidate();
    }

    @Override protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        startClock();
    }

    @Override protected void onDetachedFromWindow() {
        stopClock();
        super.onDetachedFromWindow();
    }

    @Override protected void onWindowVisibilityChanged(int visibility) {
        super.onWindowVisibilityChanged(visibility);
        if (visibility == VISIBLE) startClock(); else stopClock();
    }

    private void startClock() {
        if (clock != null || !isAttachedToWindow()) return;
        lastTick = SystemClock.uptimeMillis();
        clock = ValueAnimator.ofFloat(0f, 1f);
        clock.setDuration(1000);
        clock.setRepeatCount(ValueAnimator.INFINITE);
        clock.setInterpolator(new LinearInterpolator());
        clock.addUpdateListener(a -> tick());
        clock.start();
    }

    private void stopClock() {
        if (clock == null) return;
        clock.cancel();
        clock = null;
    }

    private void tick() {
        long now = SystemClock.uptimeMillis();
        float dt = Math.min(.05f, (now - lastTick) / 1000f);
        lastTick = now;
        Preset target = PRESETS[state.ordinal()];
        float k = 1f - (float) Math.exp(-dt * 4.5f);
        spin += (target.spin - spin) * k;
        glow += (target.glow - glow) * k;
        open += (target.open - open) * k;
        breath += (target.breath - breath) * k;
        scan += (target.scan - scan) * k;
        dir += (target.dir - dir) * k;
        white += (target.white - white) * k;
        angle += dt * spin;
        scanAngle += dt * 5.5f * scan;
        if (target.ripple > 0 && now - lastRipple > target.ripple * 1000) {
            lastRipple = now;
            ripples.add(new Ripple(now, state == State.RESPONDING ? 1 : -1));
        }
        invalidate();
    }

    private void arc(Canvas canvas, float radius, float startRad, float sweepRad, float width, int color) {
        oval.set(-radius, -radius, radius, radius);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(width);
        paint.setColor(color);
        canvas.drawArc(oval, (float) Math.toDegrees(startRad), (float) Math.toDegrees(sweepRad), false, paint);
    }

    private static int mixWhite(int color, float t) {
        int r = (color >> 16) & 0xFF, g = (color >> 8) & 0xFF, b = color & 0xFF;
        r += (255 - r) * t; g += (255 - g) * t; b += (255 - b) * t;
        return 0xFF000000 | ((int) r << 16) | ((int) g << 8) | (int) b;
    }

    @Override protected void onDraw(Canvas canvas) {
        float size = Math.min(getWidth(), getHeight());
        if (size <= 0) return;
        float R = size / 2f;
        long now = SystemClock.uptimeMillis();
        float t = now / 1000f;
        float pulse = (float) Math.sin(t * (state == State.PROCESSING ? 5 : 1.25f)) * breath;
        int arc = Palette.ARC, blue = Palette.BLUE;

        canvas.save();
        canvas.translate(getWidth() / 2f, getHeight() / 2f);

        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(0, 0, R, new int[]{
                Palette.alpha(arc, .30f * glow), Palette.alpha(blue, .10f * glow), Palette.alpha(blue, 0)},
                new float[]{.1f, .5f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, R, paint);
        paint.setShader(null);

        canvas.save();
        canvas.rotate((float) Math.toDegrees(angle * .25f));
        for (int i = 0; i < 96; i++) {
            boolean major = i % 6 == 0;
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(major ? R * .012f : R * .007f);
            paint.setColor(Palette.alpha(arc, (major ? .5f : .22f) * (.5f + glow * .5f)));
            canvas.drawLine(0, -R * .965f, 0, -R * (major ? .90f : .935f), paint);
            canvas.rotate(360f / 96f);
        }
        canvas.restore();

        arc(canvas, R * .84f, 0, TAU, Math.max(1f, R * .007f), Palette.alpha(arc, .16f));

        for (Iterator<Ripple> it = ripples.iterator(); it.hasNext(); ) {
            Ripple rp = it.next();
            float k = (now - rp.start) / 2200f;
            if (k >= 1f) { it.remove(); continue; }
            float e = 1f - (float) Math.pow(1f - k, 2.2f);
            float r = rp.dir > 0 ? R * (.3f + .55f * e) : R * (.85f - .55f * e);
            arc(canvas, r, 0, TAU, Math.max(1.2f, R * .01f), Palette.alpha(arc, (1f - k) * .5f));
        }

        canvas.save();
        canvas.rotate((float) Math.toDegrees(angle * dir));
        for (int i = 0; i < 3; i++) arc(canvas, R * .76f, i * TAU / 3f, TAU / 3f - .9f, R * .034f, Palette.alpha(arc, .85f));
        canvas.restore();

        canvas.save();
        canvas.rotate((float) Math.toDegrees(-angle * 1.6f));
        paint.setPathEffect(new DashPathEffect(new float[]{R * .05f, R * .045f}, 0));
        arc(canvas, R * .64f, 0, TAU, R * .016f, Palette.alpha(blue, .8f));
        paint.setPathEffect(null);
        canvas.restore();

        canvas.save();
        canvas.rotate((float) Math.toDegrees(angle * .7f));
        arc(canvas, R * .53f, .3f, 1.5f, R * .012f, Palette.alpha(mixWhite(arc, .4f), .7f));
        arc(canvas, R * .53f, 3.6f, 1.1f, R * .012f, Palette.alpha(mixWhite(arc, .4f), .5f));
        canvas.restore();

        if (scan > .02f) {
            canvas.save();
            canvas.rotate((float) Math.toDegrees(scanAngle));
            for (int i = 0; i < 24; i++) {
                float k = i / 24f;
                arc(canvas, R * .7f, -k * 1.5f, .08f, R * .03f, Palette.alpha(mixWhite(arc, .5f), (1f - k) * .8f * scan));
            }
            canvas.restore();
        }

        if (state == State.OFFLINE) {
            float beat = .5f + .5f * (float) Math.sin(t * 2f);
            arc(canvas, R * .76f, -.5f, 1f, R * .04f, Palette.alpha(Palette.ALERT, .45f + beat * .45f));
        }

        canvas.save();
        canvas.rotate((float) Math.toDegrees(-angle * .9f));
        float inner = R * (.10f + open * .10f), outer = R * .4f;
        for (int i = 0; i < 6; i++) {
            petal.reset();
            petal.moveTo(inner, 0);
            petal.quadTo(outer * .8f, -outer * .42f, outer, -outer * .05f);
            petal.quadTo(outer * .55f, outer * .08f, inner, 0);
            paint.setStyle(Paint.Style.FILL);
            paint.setColor(Palette.alpha(blue, .22f + .2f * glow));
            canvas.drawPath(petal, paint);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1f, R * .008f));
            paint.setColor(Palette.alpha(arc, .55f));
            canvas.drawPath(petal, paint);
            canvas.rotate(60f);
        }
        canvas.restore();

        float coreR = R * (.17f + pulse + open * .03f);
        paint.setStyle(Paint.Style.FILL);
        paint.setShader(new RadialGradient(0, 0, coreR * 2.4f, new int[]{
                0xF2FFFFFF, Palette.alpha(mixWhite(arc, .35f + white * .6f), .95f),
                Palette.alpha(arc, .5f * glow + .2f), Palette.alpha(arc, 0)},
                new float[]{0f, .28f, .55f, 1f}, Shader.TileMode.CLAMP));
        canvas.drawCircle(0, 0, coreR * 2.4f, paint);
        paint.setShader(null);
        canvas.restore();
    }
}
