package com.srmzz3.jarvismobile;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.data.VoicePlayer;
import com.srmzz3.jarvismobile.screen.ChatScreen;
import com.srmzz3.jarvismobile.screen.ConversationsScreen;
import com.srmzz3.jarvismobile.screen.Host;
import com.srmzz3.jarvismobile.screen.LoginScreen;
import com.srmzz3.jarvismobile.screen.Screen;
import com.srmzz3.jarvismobile.screen.ServicesScreen;
import com.srmzz3.jarvismobile.screen.SettingsScreen;
import com.srmzz3.jarvismobile.screen.Tab;
import com.srmzz3.jarvismobile.ui.Backdrop;
import com.srmzz3.jarvismobile.ui.BottomBar;
import com.srmzz3.jarvismobile.ui.ConnectionBanner;
import com.srmzz3.jarvismobile.ui.CoreView;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.Toaster;
import com.srmzz3.jarvismobile.ui.Ui;

import org.json.JSONObject;

public class MainActivity extends Activity implements Host {
    private static final Tab[] TABS = {Tab.CHAT, Tab.CONVERSATIONS, Tab.SERVICES, Tab.SETTINGS};

    private JarvisApi api;
    private VoicePlayer voice;
    private Toaster toaster;
    private FrameLayout stage;
    private FrameLayout stack;
    private BottomBar bar;
    private ConnectionBanner banner;
    private ChatScreen chat;
    private ServicesScreen services;
    private Screen[] screens;
    private Tab tab = Tab.CHAT;
    private String activeSession = "main";
    private boolean online = true;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(Palette.BG);
        getWindow().setNavigationBarColor(Palette.SURFACE);
        getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);

        FrameLayout root = new FrameLayout(this);
        root.addView(new Backdrop(this), new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        stage = new FrameLayout(this);
        root.addView(stage, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        FrameLayout overlay = new FrameLayout(this);
        root.addView(overlay, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        toaster = new Toaster(this, overlay);
        setContentView(root);

        api = new JarvisApi(this);
        api.setConnectionListener(this::onConnection);
        voice = new VoicePlayer(this, api, new VoicePlayer.Listener() {
            @Override public void onSpeaking(boolean speaking) { if (chat != null) chat.setSpeaking(speaking); }
            @Override public void onError(String message) {
                if (chat != null) chat.setSpeaking(false);
                alert(message);
            }
        });

        if (api.hasSession()) validateSession(); else showLogin();
    }

    @Override public Context context() { return this; }
    @Override public JarvisApi api() { return api; }
    @Override public VoicePlayer voice() { return voice; }
    @Override public boolean isOnline() { return online; }
    @Override public String activeSession() { return activeSession; }
    @Override public void toast(String message) { toaster.show(message, false); }
    @Override public void alert(String message) { toaster.show(message, true); }

    @Override public void onAuthenticated() { showShell(); }

    @Override public void openConversation(String sessionId) {
        if (sessionId == null) {
            activeSession = "chat_" + java.util.UUID.randomUUID().toString().replace("-", "").substring(0, 16);
            chat.reset();
        } else {
            activeSession = sessionId;
            chat.loadHistory();
        }
        select(Tab.CHAT);
    }

    @Override public void openService(String id) {
        services.open(id);
        select(Tab.SERVICES);
    }

    @Override public void logout() {
        api.run(() -> { api.logout(); return true; }, new JarvisApi.Callback<Boolean>() {
            @Override public void ok(Boolean value) { endSession(); }
            @Override public void fail(Exception error) { endSession(); }
        });
    }

    private void endSession() {
        voice.stop();
        api.clearSession();
        activeSession = "main";
        online = true;
        showLogin();
    }

    private void onConnection(boolean value) {
        if (online == value) return;
        online = value;
        if (banner != null) banner.setOnline(value);
        if (screens != null) for (Screen s : screens) s.onConnection(value);
    }

    private void show(View view) {
        stage.removeAllViews();
        stage.addView(view, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        view.setAlpha(0f);
        view.animate().alpha(1f).setDuration(220).start();
    }

    private void showLogin() {
        screens = null;
        chat = null;
        banner = null;
        show(new LoginScreen(this).view());
    }

    private void validateSession() {
        LinearLayout splash = Ui.column(this);
        splash.setGravity(Gravity.CENTER);
        CoreView core = new CoreView(this);
        core.setState(CoreView.State.PROCESSING);
        splash.addView(core, Ui.lp(Palette.dp(this, 170), Palette.dp(this, 170)));
        TextView label = Ui.text(this, "Conectando ao núcleo…", 15, Palette.ARC, Ui.BOLD);
        label.setPadding(0, Palette.dp(this, 6), 0, 0);
        splash.addView(label);
        TextView retry = Ui.button(this, "Tentar novamente", false);
        retry.setVisibility(View.GONE);
        splash.addView(retry, Ui.margins(Ui.lp(Palette.dp(this, 220), Palette.dp(this, 48)), 0, Palette.dp(this, 18), 0, 0));
        TextView other = Ui.button(this, "Entrar com outra conta", false);
        other.setBackground(null);
        other.setVisibility(View.GONE);
        splash.addView(other, Ui.lp(Palette.dp(this, 220), Palette.dp(this, 44)));
        show(splash);

        retry.setOnClickListener(v -> {
            core.setState(CoreView.State.PROCESSING);
            label.setText("Conectando ao núcleo…");
            label.setTextColor(Palette.ARC);
            retry.setVisibility(View.GONE);
            other.setVisibility(View.GONE);
            checkSession(core, label, retry, other);
        });
        other.setOnClickListener(v -> endSession());
        checkSession(core, label, retry, other);
    }

    private void checkSession(CoreView core, TextView label, TextView retry, TextView other) {
        api.run(() -> api.json("GET", "/api/core/status", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject value) { showShell(); }
            @Override public void fail(Exception error) {
                if (!JarvisApi.isNetwork(error)) { endSession(); return; }
                core.setState(CoreView.State.OFFLINE);
                label.setText("Sem conexão com o núcleo");
                label.setTextColor(Palette.ALERT);
                retry.setVisibility(View.VISIBLE);
                other.setVisibility(View.VISIBLE);
            }
        });
    }

    private void showShell() {
        chat = new ChatScreen(this);
        services = new ServicesScreen(this);
        screens = new Screen[]{chat, new ConversationsScreen(this), services, new SettingsScreen(this)};

        LinearLayout shell = Ui.column(this);
        banner = new ConnectionBanner(this, () -> api.run(() -> api.json("GET", "/api/core/status", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject value) { toast("Conexão restabelecida."); }
            @Override public void fail(Exception error) { alert(JarvisApi.describe(error)); }
        }));
        shell.addView(banner, Ui.lp(Ui.MATCH, Ui.WRAP));
        stack = new FrameLayout(this);
        shell.addView(stack, Ui.lp(Ui.MATCH, 0, 1));
        bar = new BottomBar(this,
                new String[]{"Conversa", "Histórico", "Serviços", "Ajustes"},
                new int[]{R.drawable.ic_chat, R.drawable.ic_history, R.drawable.ic_services, R.drawable.ic_settings});
        bar.setListener(index -> select(TABS[index]));
        shell.addView(bar, Ui.lp(Ui.MATCH, Ui.WRAP));
        show(shell);

        tab = Tab.CHAT;
        bar.select(0);
        stack.addView(chat.view(), new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        chat.onShow();
        chat.loadIntegrations();
        chat.loadHistory();
    }

    @Override public void select(Tab next) {
        if (screens == null) return;
        bar.select(next.ordinal());
        if (next == tab && stack.getChildCount() > 0) return;
        tab = next;
        Screen screen = screens[next.ordinal()];
        View view = screen.view();
        stack.removeAllViews();
        if (view.getParent() instanceof FrameLayout) ((FrameLayout) view.getParent()).removeView(view);
        stack.addView(view, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        view.setAlpha(0f);
        view.animate().alpha(1f).setDuration(160).start();
        screen.onShow();
    }

    @Override protected void onResume() {
        super.onResume();
        // OAuth opens in the external browser. Refresh the service state when
        // the operator returns to the app so the newly connected account appears.
        if (services != null && tab == Tab.SERVICES) services.onShow();
    }

    @Override public void onBackPressed() {
        if (screens != null && tab != Tab.CHAT) { select(Tab.CHAT); return; }
        super.onBackPressed();
    }

    @Override protected void onDestroy() {
        if (voice != null) voice.release();
        if (api != null) api.shutdown();
        super.onDestroy();
    }
}
