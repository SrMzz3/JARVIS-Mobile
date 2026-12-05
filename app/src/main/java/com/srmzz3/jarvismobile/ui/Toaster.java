package com.srmzz3.jarvismobile.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

public final class Toaster {
    private final Context context;
    private final FrameLayout overlay;
    private TextView active;

    public Toaster(Context context, FrameLayout overlay) {
        this.context = context;
        this.overlay = overlay;
    }

    public void show(String message, boolean alert) {
        if (active != null) overlay.removeView(active);
        TextView notice = Ui.text(context, message, 14, Palette.TEXT, Ui.MEDIUM);
        notice.setMaxLines(3);
        notice.setPadding(Palette.dp(context, 18), Palette.dp(context, 14), Palette.dp(context, 18), Palette.dp(context, 14));
        notice.setBackground(Ui.shape(context, Palette.RAISED, alert ? Palette.ALERT : Palette.LINE_STRONG, 14));
        notice.setElevation(Palette.dp(context, 12));
        FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(Ui.MATCH, Ui.WRAP, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        params.setMargins(Palette.dp(context, 16), Palette.dp(context, 14), Palette.dp(context, 16), 0);
        overlay.addView(notice, params);
        active = notice;
        notice.setAlpha(0f);
        notice.setTranslationY(-Palette.dp(context, 16));
        notice.animate().alpha(1f).translationY(0f).setDuration(220).start();
        notice.postDelayed(() -> dismiss(notice), 3200);
    }

    private void dismiss(View notice) {
        if (active != notice) return;
        notice.animate().alpha(0f).translationY(-Palette.dp(context, 10)).setDuration(180).withEndAction(() -> {
            overlay.removeView(notice);
            if (active == notice) active = null;
        }).start();
    }
}
