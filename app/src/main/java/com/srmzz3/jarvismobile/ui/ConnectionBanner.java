package com.srmzz3.jarvismobile.ui;

import android.content.Context;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class ConnectionBanner extends LinearLayout {
    private final TextView retry;

    public ConnectionBanner(Context context, Runnable onRetry) {
        super(context);
        setOrientation(HORIZONTAL);
        setGravity(Gravity.CENTER_VERTICAL);
        setBackgroundColor(Palette.alpha(Palette.ALERT, .14f));
        setPadding(Palette.dp(context, 16), Palette.dp(context, 8), Palette.dp(context, 8), Palette.dp(context, 8));
        TextView message = Ui.text(context, "Sem conexão com o núcleo", 13, 0xFFFFC2C4, Ui.MEDIUM);
        addView(message, Ui.lp(0, Ui.WRAP, 1));
        retry = Ui.text(context, "Tentar de novo", 13, Palette.TEXT, Ui.BOLD);
        retry.setPadding(Palette.dp(context, 12), Palette.dp(context, 8), Palette.dp(context, 12), Palette.dp(context, 8));
        retry.setClickable(true);
        retry.setBackground(Ui.ripple(context, 0, 0, 10, Palette.alpha(Palette.ALERT, .3f)));
        retry.setOnClickListener(v -> onRetry.run());
        addView(retry);
        setVisibility(GONE);
    }

    public void setOnline(boolean online) {
        int target = online ? GONE : VISIBLE;
        if (getVisibility() == target) return;
        if (getParent() instanceof ViewGroup) TransitionManager.beginDelayedTransition((ViewGroup) getParent());
        setVisibility(target);
    }
}
