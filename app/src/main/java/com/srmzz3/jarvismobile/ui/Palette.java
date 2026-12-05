package com.srmzz3.jarvismobile.ui;

import android.content.Context;

public final class Palette {
    private Palette() {}

    public static final int BG = 0xFF060A11;
    public static final int SURFACE = 0xFF0D1521;
    public static final int RAISED = 0xFF14212F;
    public static final int SUNKEN = 0xFF080D15;
    public static final int LINE = 0x248CBEEB;
    public static final int LINE_STRONG = 0x478CC8F5;
    public static final int ARC = 0xFF5CE1FF;
    public static final int BLUE = 0xFF3B82FF;
    public static final int TEXT = 0xFFE8F2FB;
    public static final int MUTED = 0xFF8AA0B6;
    public static final int FAINT = 0xFF5F758A;
    public static final int OK = 0xFF5FE0B0;
    public static final int ALERT = 0xFFFF5D63;

    public static int dp(Context context, float value) {
        return Math.round(value * context.getResources().getDisplayMetrics().density);
    }

    public static int alpha(int color, float alpha) {
        return (Math.round(255 * alpha) << 24) | (color & 0xFFFFFF);
    }
}
