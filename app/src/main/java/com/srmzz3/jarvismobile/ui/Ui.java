package com.srmzz3.jarvismobile.ui;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Typeface;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.text.InputType;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Ui {
    private Ui() {}

    public static final int MATCH = -1;
    public static final int WRAP = -2;
    public static final int REGULAR = 0;
    public static final int MEDIUM = 1;
    public static final int BOLD = 2;

    public static Typeface face(int weight) {
        if (weight == BOLD) return Typeface.create("sans-serif-medium", Typeface.BOLD);
        if (weight == MEDIUM) return Typeface.create("sans-serif-medium", Typeface.NORMAL);
        return Typeface.create("sans-serif", Typeface.NORMAL);
    }

    public static GradientDrawable shape(Context c, int fill, int stroke, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(fill);
        d.setCornerRadius(Palette.dp(c, radiusDp));
        if (stroke != 0) d.setStroke(Palette.dp(c, 1), stroke);
        return d;
    }

    public static Drawable ripple(Context c, int fill, int stroke, float radiusDp, int rippleColor) {
        GradientDrawable mask = shape(c, 0xFFFFFFFF, 0, radiusDp);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), shape(c, fill, stroke, radiusDp), mask);
    }

    public static void press(View view) {
        view.setOnTouchListener((v, event) -> {
            int action = event.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                v.animate().scaleX(.97f).scaleY(.97f).setDuration(80).start();
            } else if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                v.animate().scaleX(1f).scaleY(1f).setDuration(150).start();
            }
            return false;
        });
    }

    public static void setActive(View view, boolean active) {
        view.setEnabled(active);
        view.setAlpha(active ? 1f : .45f);
    }

    public static TextView text(Context c, CharSequence value, float sp, int color, int weight) {
        TextView t = new TextView(c);
        t.setText(value);
        t.setTextSize(sp);
        t.setTextColor(color);
        t.setTypeface(face(weight));
        return t;
    }

    public static TextView button(Context c, CharSequence label, boolean primary) {
        TextView b = text(c, label, 15, primary ? Palette.BG : Palette.ARC, BOLD);
        b.setGravity(Gravity.CENTER);
        b.setMinHeight(Palette.dp(c, 50));
        b.setPadding(Palette.dp(c, 18), 0, Palette.dp(c, 18), 0);
        b.setClickable(true);
        b.setFocusable(true);
        b.setBackground(primary
                ? ripple(c, Palette.ARC, 0, 15, 0x33000000)
                : ripple(c, Palette.SURFACE, Palette.LINE_STRONG, 15, Palette.alpha(Palette.ARC, .18f)));
        press(b);
        return b;
    }

    public static TextView chip(Context c, CharSequence label) {
        TextView t = text(c, label, 13, Palette.TEXT, MEDIUM);
        t.setGravity(Gravity.CENTER);
        t.setPadding(Palette.dp(c, 15), 0, Palette.dp(c, 15), 0);
        t.setClickable(true);
        t.setFocusable(true);
        t.setBackground(ripple(c, Palette.SURFACE, Palette.LINE_STRONG, 18, Palette.alpha(Palette.ARC, .2f)));
        press(t);
        return t;
    }

    public static EditText field(Context c, String hint) {
        EditText e = new EditText(c);
        e.setSingleLine(true);
        e.setHint(hint);
        e.setHintTextColor(Palette.FAINT);
        e.setTextColor(Palette.TEXT);
        e.setTextSize(15);
        e.setTypeface(face(REGULAR));
        e.setPadding(Palette.dp(c, 16), Palette.dp(c, 13), Palette.dp(c, 16), Palette.dp(c, 13));
        e.setBackground(shape(c, Palette.SUNKEN, Palette.LINE_STRONG, 14));
        e.setInputType(InputType.TYPE_CLASS_TEXT);
        return e;
    }

    public static ImageView icon(Context c, int resId, int color, float sizeDp) {
        ImageView v = new ImageView(c);
        v.setImageResource(resId);
        v.setColorFilter(color);
        int size = Palette.dp(c, sizeDp);
        v.setLayoutParams(new LinearLayout.LayoutParams(size, size));
        return v;
    }

    public static LinearLayout.LayoutParams lp(int width, int height) {
        return new LinearLayout.LayoutParams(width, height);
    }

    public static LinearLayout.LayoutParams lp(int width, int height, float weight) {
        return new LinearLayout.LayoutParams(width, height, weight);
    }

    public static LinearLayout.LayoutParams margins(LinearLayout.LayoutParams p, int l, int t, int r, int b) {
        p.setMargins(l, t, r, b);
        return p;
    }

    public static LinearLayout column(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }
}
