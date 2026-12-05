package com.srmzz3.jarvismobile.screen;

import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.ui.CoreView;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.Ui;

public final class LoginScreen extends Screen {
    private final FrameLayout holder;
    private boolean registering;
    private boolean busy;
    private CoreView core;
    private EditText username, password, confirm;
    private TextView submit;

    public LoginScreen(Host host) {
        super(host);
        holder = new FrameLayout(ctx);
        render();
    }

    @Override public View view() { return holder; }

    private void render() {
        holder.removeAllViews();
        ScrollView page = new ScrollView(ctx);
        page.setFillViewport(true);
        page.setVerticalScrollBarEnabled(false);
        LinearLayout form = Ui.column(ctx);
        form.setGravity(Gravity.CENTER_HORIZONTAL);
        int side = Palette.dp(ctx, 24);
        form.setPadding(side, Palette.dp(ctx, 36), side, side);
        page.addView(form, new ScrollView.LayoutParams(Ui.MATCH, Ui.WRAP));

        core = new CoreView(ctx);
        form.addView(core, Ui.margins(Ui.lp(Palette.dp(ctx, 150), Palette.dp(ctx, 150)), 0, 0, 0, Palette.dp(ctx, 6)));

        TextView heading = Ui.text(ctx, registering ? "Crie sua conta." : "Bem-vindo de volta.", 26, Palette.TEXT, Ui.BOLD);
        heading.setGravity(Gravity.CENTER);
        form.addView(heading);
        TextView hint = Ui.text(ctx, registering ? "Seu espaço e seus dados serão individuais." : "Entre para conectar ao núcleo.", 14, Palette.MUTED, Ui.REGULAR);
        hint.setGravity(Gravity.CENTER);
        hint.setPadding(0, Palette.dp(ctx, 6), 0, Palette.dp(ctx, 26));
        form.addView(hint);

        username = Ui.field(ctx, "Seu nome de usuário");
        username.setImeOptions(EditorInfo.IME_ACTION_NEXT);
        addLabeled(form, "Usuário", username, page, 0);
        password = Ui.field(ctx, "Sua senha");
        password.setInputType(129);
        password.setImeOptions(registering ? EditorInfo.IME_ACTION_NEXT : EditorInfo.IME_ACTION_DONE);
        addLabeled(form, "Senha", password, page, 14);
        if (registering) {
            confirm = Ui.field(ctx, "Digite a senha novamente");
            confirm.setInputType(129);
            confirm.setImeOptions(EditorInfo.IME_ACTION_DONE);
            addLabeled(form, "Confirmar senha", confirm, page, 14);
        }

        submit = Ui.button(ctx, registering ? "Criar minha conta" : "Entrar", true);
        form.addView(submit, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 54)), 0, Palette.dp(ctx, 24), 0, 0));
        TextView toggle = Ui.button(ctx, registering ? "Já tenho conta · Entrar" : "Criar uma conta nova", false);
        toggle.setBackground(null);
        form.addView(toggle, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 48)), 0, Palette.dp(ctx, 8), 0, 0));
        TextView foot = Ui.text(ctx, "Sessão privada · conexão criptografada", 12, Palette.FAINT, Ui.REGULAR);
        foot.setGravity(Gravity.CENTER);
        form.addView(foot, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(ctx, 18), 0, 0));

        submit.setOnClickListener(v -> submit());
        toggle.setOnClickListener(v -> { registering = !registering; render(); });
        EditText last = registering ? confirm : password;
        last.setOnEditorActionListener((v, action, event) -> {
            if (action != EditorInfo.IME_ACTION_DONE) return false;
            submit();
            return true;
        });
        holder.addView(page, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
    }

    private void addLabeled(LinearLayout form, String label, EditText field, ScrollView page, int topDp) {
        TextView l = Ui.text(ctx, label, 13, Palette.MUTED, Ui.MEDIUM);
        l.setPadding(Palette.dp(ctx, 2), 0, 0, Palette.dp(ctx, 7));
        form.addView(l, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(ctx, topDp), 0, 0));
        form.addView(field, Ui.lp(Ui.MATCH, Palette.dp(ctx, 54)));
        field.setOnFocusChangeListener((v, focused) -> {
            if (focused) page.post(() -> page.smoothScrollTo(0, Math.max(0, field.getTop() - Palette.dp(ctx, 90))));
        });
    }

    private void setBusy(boolean value) {
        busy = value;
        core.setState(value ? CoreView.State.PROCESSING : CoreView.State.IDLE);
        Ui.setActive(submit, !value);
        submit.setText(value ? (registering ? "Criando conta…" : "Autenticando…") : (registering ? "Criar minha conta" : "Entrar"));
    }

    private void submit() {
        if (busy) return;
        String user = username.getText().toString().trim();
        String pass = password.getText().toString();
        if (user.isEmpty() || pass.isEmpty()) { host.alert("Preencha usuário e senha."); return; }
        if (registering) {
            if (!pass.equals(confirm.getText().toString())) { host.alert("As senhas não coincidem."); return; }
            if (pass.length() < 8) { host.alert("A senha precisa ter pelo menos 8 caracteres."); return; }
        }
        setBusy(true);
        String route = registering ? "/auth/register" : "/auth/login";
        host.api().run(() -> { host.api().authenticate(user, pass, route); return true; }, new JarvisApi.Callback<Boolean>() {
            @Override public void ok(Boolean value) { host.onAuthenticated(); }
            @Override public void fail(Exception error) { setBusy(false); host.alert(JarvisApi.describe(error)); }
        });
    }
}
