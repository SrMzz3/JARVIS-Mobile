package com.srmzz3.jarvismobile.ui;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class Sheet {
    private Sheet() {}

    public static void show(Context c, String title, View body, String positive, Runnable onPositive) {
        Dialog dialog = new Dialog(c);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout panel = Ui.column(c);
        int pad = Palette.dp(c, 20);
        panel.setPadding(pad, pad, pad, pad);
        float r = Palette.dp(c, 26);
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Palette.SURFACE);
        bg.setCornerRadii(new float[]{r, r, r, r, 0, 0, 0, 0});
        bg.setStroke(Palette.dp(c, 1), Palette.LINE_STRONG);
        panel.setBackground(bg);
        panel.addView(Ui.text(c, title, 18, Palette.TEXT, Ui.BOLD));
        if (body != null) panel.addView(body, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(c, 14), 0, 0));
        LinearLayout actions = Ui.row(c);
        actions.setGravity(Gravity.END);
        TextView cancel = Ui.button(c, "Cancelar", false);
        TextView confirm = Ui.button(c, positive, true);
        actions.addView(cancel, Ui.margins(Ui.lp(0, Ui.WRAP, 1), 0, 0, Palette.dp(c, 8), 0));
        actions.addView(confirm, Ui.lp(0, Ui.WRAP, 1));
        panel.addView(actions, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(c, 18), 0, 0));
        cancel.setOnClickListener(v -> dialog.dismiss());
        confirm.setOnClickListener(v -> { dialog.dismiss(); onPositive.run(); });
        dialog.setContentView(panel);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setLayout(Ui.MATCH, Ui.WRAP);
            window.setGravity(Gravity.BOTTOM);
            window.setDimAmount(.6f);
            window.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
            window.setWindowAnimations(android.R.style.Animation_InputMethod);
        }
        dialog.show();
    }
}
