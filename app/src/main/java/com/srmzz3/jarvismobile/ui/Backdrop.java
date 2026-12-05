package com.srmzz3.jarvismobile.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.view.View;

public final class Backdrop extends View {
    private final Paint base = new Paint();
    private final Paint light = new Paint();

    public Backdrop(Context context) {
        super(context);
        setClickable(false);
    }

    @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        base.setShader(new LinearGradient(0, 0, 0, h, new int[]{0xFF08111C, Palette.BG, 0xFF05080E}, null, Shader.TileMode.CLAMP));
        light.setShader(new RadialGradient(w * .5f, h * .16f, Math.max(w, h) * .7f,
                new int[]{Palette.alpha(Palette.ARC, .10f), Palette.alpha(Palette.BLUE, .04f), 0}, new float[]{0f, .5f, 1f}, Shader.TileMode.CLAMP));
    }

    @Override protected void onDraw(Canvas canvas) {
        canvas.drawRect(0, 0, getWidth(), getHeight(), base);
        canvas.drawRect(0, 0, getWidth(), getHeight(), light);
    }
}
