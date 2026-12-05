package com.srmzz3.jarvismobile.ui;

import android.content.Context;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

public final class BottomBar extends LinearLayout {
    public interface Listener { void onSelected(int index); }

    private final ImageView[] icons;
    private final TextView[] labels;
    private final View[] pills;
    private Listener listener;
    private int selected = -1;

    public BottomBar(Context context, String[] names, int[] drawables) {
        super(context);
        setOrientation(HORIZONTAL);
        setBackgroundColor(Palette.alpha(Palette.SURFACE, .96f));
        setPadding(Palette.dp(context, 6), Palette.dp(context, 6), Palette.dp(context, 6), Palette.dp(context, 6));
        icons = new ImageView[names.length];
        labels = new TextView[names.length];
        pills = new View[names.length];
        for (int i = 0; i < names.length; i++) {
            final int index = i;
            LinearLayout item = new LinearLayout(context);
            item.setOrientation(VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setClickable(true);
            item.setFocusable(true);
            item.setContentDescription(names[i]);
            item.setBackground(Ui.ripple(context, 0, 0, 14, Palette.alpha(Palette.ARC, .16f)));
            FrameLayout slot = new FrameLayout(context);
            View pill = new View(context);
            pill.setBackground(Ui.shape(context, Palette.alpha(Palette.ARC, .14f), 0, 14));
            pill.setAlpha(0f);
            slot.addView(pill, new FrameLayout.LayoutParams(Palette.dp(context, 52), Palette.dp(context, 30), Gravity.CENTER));
            ImageView icon = Ui.icon(context, drawables[i], Palette.FAINT, 22);
            slot.addView(icon, new FrameLayout.LayoutParams(Palette.dp(context, 22), Palette.dp(context, 22), Gravity.CENTER));
            TextView label = Ui.text(context, names[i], 11, Palette.FAINT, Ui.MEDIUM);
            label.setPadding(0, Palette.dp(context, 2), 0, 0);
            item.addView(slot, Ui.lp(Palette.dp(context, 52), Palette.dp(context, 30)));
            item.addView(label, Ui.lp(Ui.WRAP, Ui.WRAP));
            item.setOnClickListener(v -> {
                if (index == selected) return;
                performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                select(index);
                if (listener != null) listener.onSelected(index);
            });
            Ui.press(item);
            icons[i] = icon;
            labels[i] = label;
            pills[i] = pill;
            addView(item, Ui.lp(0, Palette.dp(context, 58), 1));
        }
    }

    public void setListener(Listener l) { listener = l; }

    public void select(int index) {
        selected = index;
        for (int i = 0; i < icons.length; i++) {
            boolean on = i == index;
            int color = on ? Palette.ARC : Palette.FAINT;
            icons[i].setColorFilter(color);
            labels[i].setTextColor(color);
            pills[i].animate().alpha(on ? 1f : 0f).setDuration(180).start();
        }
    }
}
