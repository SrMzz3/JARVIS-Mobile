package com.srmzz3.jarvismobile.screen;

import android.view.Gravity;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

public final class ConversationsScreen extends Screen {
    private final LinearLayout root;
    private final LinearLayout list;
    private final TextView state;

    public ConversationsScreen(Host host) {
        super(host);
        root = Ui.column(ctx);
        int side = Palette.dp(ctx, 20);
        root.setPadding(side, Palette.dp(ctx, 18), side, 0);
        root.addView(Ui.text(ctx, "Conversas", 26, Palette.TEXT, Ui.BOLD));
        TextView sub = Ui.text(ctx, "Retome uma conversa anterior ou comece outra.", 14, Palette.MUTED, Ui.REGULAR);
        sub.setPadding(0, Palette.dp(ctx, 4), 0, Palette.dp(ctx, 16));
        root.addView(sub);
        TextView fresh = Ui.button(ctx, "＋  Nova conversa", true);
        fresh.setOnClickListener(v -> host.openConversation(null));
        root.addView(fresh, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 52)), 0, 0, 0, Palette.dp(ctx, 16)));
        ScrollView scroll = new ScrollView(ctx);
        scroll.setVerticalScrollBarEnabled(false);
        list = Ui.column(ctx);
        list.setPadding(0, 0, 0, Palette.dp(ctx, 16));
        scroll.addView(list);
        state = Ui.text(ctx, "", 14, Palette.MUTED, Ui.REGULAR);
        FrameLayout body = new FrameLayout(ctx);
        body.addView(scroll, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        body.addView(state, new FrameLayout.LayoutParams(Ui.WRAP, Ui.WRAP, Gravity.CENTER));
        root.addView(body, Ui.lp(Ui.MATCH, 0, 1));
    }

    @Override public View view() { return root; }

    @Override public void onShow() { load(); }

    private void load() {
        state.setText("Carregando conversas…");
        state.setVisibility(View.VISIBLE);
        host.api().run(() -> host.api().json("GET", "/api/core/sessions?limit=50", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject data) { render(data.optJSONArray("items")); }
            @Override public void fail(Exception error) {
                list.removeAllViews();
                state.setText("Não foi possível carregar as conversas.\nToque para tentar de novo.");
                state.setGravity(Gravity.CENTER);
                state.setOnClickListener(v -> load());
            }
        });
    }

    private void render(JSONArray items) {
        list.removeAllViews();
        state.setOnClickListener(null);
        if (items == null || items.length() == 0) {
            state.setText("Nenhuma conversa ainda.");
            return;
        }
        state.setVisibility(View.GONE);
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            list.addView(card(item.optString("session"), item.optString("preview", "Conversa"), item.optInt("messages")),
                    Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, Palette.dp(ctx, 8)));
        }
    }

    private View card(String id, String preview, int count) {
        boolean active = id.equals(host.activeSession());
        LinearLayout card = Ui.column(ctx);
        card.setPadding(Palette.dp(ctx, 16), Palette.dp(ctx, 14), Palette.dp(ctx, 16), Palette.dp(ctx, 14));
        card.setBackground(Ui.ripple(ctx, active ? Palette.alpha(Palette.ARC, .08f) : Palette.SURFACE,
                active ? Palette.alpha(Palette.ARC, .5f) : Palette.LINE, 16, Palette.alpha(Palette.ARC, .16f)));
        card.setClickable(true);
        card.setFocusable(true);
        Ui.press(card);
        String clean = preview.replaceAll("\\s+", " ").trim();
        if (clean.length() > 80) clean = clean.substring(0, 80) + "…";
        TextView title = Ui.text(ctx, clean, 15, Palette.TEXT, Ui.MEDIUM);
        title.setMaxLines(2);
        card.addView(title);
        TextView meta = Ui.text(ctx, count + (count == 1 ? " mensagem" : " mensagens") + (active ? " · aberta" : ""), 12, active ? Palette.ARC : Palette.FAINT, Ui.REGULAR);
        meta.setPadding(0, Palette.dp(ctx, 4), 0, 0);
        card.addView(meta);
        card.setOnClickListener(v -> host.openConversation(id));
        return card;
    }
}
