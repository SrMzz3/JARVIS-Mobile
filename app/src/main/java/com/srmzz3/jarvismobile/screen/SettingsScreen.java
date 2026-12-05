package com.srmzz3.jarvismobile.screen;

import android.content.pm.PackageManager;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.Toggle;
import com.srmzz3.jarvismobile.ui.Ui;

import org.json.JSONObject;

public final class SettingsScreen extends Screen {
    private final ScrollView page;
    private final Toggle voiceToggle;
    private final TextView connectionValue;
    private final TextView voiceHint;

    public SettingsScreen(Host host) {
        super(host);
        page = new ScrollView(ctx);
        page.setVerticalScrollBarEnabled(false);
        LinearLayout content = Ui.column(ctx);
        int side = Palette.dp(ctx, 20);
        content.setPadding(side, Palette.dp(ctx, 18), side, Palette.dp(ctx, 24));
        page.addView(content);

        content.addView(Ui.text(ctx, "Ajustes", 26, Palette.TEXT, Ui.BOLD));
        TextView sub = Ui.text(ctx, "Voz, conexão e conta.", 14, Palette.MUTED, Ui.REGULAR);
        sub.setPadding(0, Palette.dp(ctx, 4), 0, Palette.dp(ctx, 18));
        content.addView(sub);

        LinearLayout voice = group(content, "Voz");
        voiceToggle = new Toggle(ctx, host.voice().isEnabled());
        voiceHint = Ui.text(ctx, "", 13, Palette.MUTED, Ui.REGULAR);
        voice.addView(rowWith("Resposta falada", voiceHint, voiceToggle));
        voiceToggle.setListener(on -> {
            if (!host.voice().isAvailable()) { host.toast("A voz ainda não está disponível no servidor."); return; }
            host.voice().setEnabled(on);
            voiceToggle.setOn(on);
            refreshVoiceHint();
        });

        LinearLayout link = group(content, "Conexão");
        connectionValue = Ui.text(ctx, "", 13, Palette.MUTED, Ui.REGULAR);
        link.addView(rowWith("Núcleo JARVIS", connectionValue, null));
        TextView check = Ui.button(ctx, "Verificar conexão", false);
        check.setOnClickListener(v -> verify(check));
        link.addView(check, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 48)), 0, Palette.dp(ctx, 12), 0, 0));

        LinearLayout account = group(content, "Conta");
        TextView logout = Ui.button(ctx, "Sair da conta", false);
        logout.setOnClickListener(v -> host.logout());
        account.addView(logout, Ui.lp(Ui.MATCH, Palette.dp(ctx, 48)));

        TextView about = Ui.text(ctx, "JARVIS Mobile " + version() + "\n" + JarvisApi.BASE.replace("https://", ""), 12, Palette.FAINT, Ui.REGULAR);
        about.setPadding(Palette.dp(ctx, 4), Palette.dp(ctx, 20), 0, 0);
        content.addView(about);
        refresh();
    }

    @Override public View view() { return page; }

    @Override public void onShow() { refresh(); }

    @Override public void onConnection(boolean online) { refresh(); }

    private void refresh() {
        voiceToggle.setOn(host.voice().isEnabled());
        refreshVoiceHint();
        boolean online = host.isOnline();
        connectionValue.setText(online ? "Online" : "Sem conexão");
        connectionValue.setTextColor(online ? Palette.OK : Palette.ALERT);
    }

    private void refreshVoiceHint() {
        voiceHint.setText(!host.voice().isAvailable() ? "Indisponível no servidor"
                : host.voice().isEnabled() ? "O JARVIS fala as respostas em voz alta" : "Silenciada");
    }

    private LinearLayout group(LinearLayout parent, String title) {
        TextView label = Ui.text(ctx, title, 13, Palette.MUTED, Ui.BOLD);
        label.setPadding(Palette.dp(ctx, 4), 0, 0, Palette.dp(ctx, 8));
        parent.addView(label);
        LinearLayout box = Ui.column(ctx);
        box.setPadding(Palette.dp(ctx, 16), Palette.dp(ctx, 14), Palette.dp(ctx, 16), Palette.dp(ctx, 14));
        box.setBackground(Ui.shape(ctx, Palette.SURFACE, Palette.LINE, 18));
        parent.addView(box, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, Palette.dp(ctx, 18)));
        return box;
    }

    private View rowWith(String title, TextView detail, View trailing) {
        LinearLayout row = Ui.row(ctx);
        LinearLayout text = Ui.column(ctx);
        text.addView(Ui.text(ctx, title, 15, Palette.TEXT, Ui.MEDIUM));
        text.addView(detail);
        row.addView(text, Ui.lp(0, Ui.WRAP, 1));
        if (trailing != null) row.addView(trailing);
        return row;
    }

    private void verify(TextView button) {
        Ui.setActive(button, false);
        host.api().run(() -> host.api().json("GET", "/api/core/status", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject data) { Ui.setActive(button, true); host.toast("O núcleo respondeu normalmente."); }
            @Override public void fail(Exception error) { Ui.setActive(button, true); host.alert(JarvisApi.describe(error)); }
        });
    }

    private String version() {
        try { return ctx.getPackageManager().getPackageInfo(ctx.getPackageName(), 0).versionName; }
        catch (PackageManager.NameNotFoundException e) { return ""; }
    }
}
