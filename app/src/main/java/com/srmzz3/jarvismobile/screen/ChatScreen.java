package com.srmzz3.jarvismobile.screen;

import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.transition.TransitionManager;
import android.view.Gravity;
import android.view.HapticFeedbackConstants;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.srmzz3.jarvismobile.R;
import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.ui.CoreView;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.TypingDots;
import com.srmzz3.jarvismobile.ui.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public final class ChatScreen extends Screen {
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final LinearLayout root = Ui.column(ctx);
    private final LinearLayout hero = new LinearLayout(ctx);
    private final LinearLayout heroText = Ui.column(ctx);
    private final LinearLayout messages = Ui.column(ctx);
    private final CoreView core = new CoreView(ctx);
    private final TextView caption = Ui.text(ctx, "Em espera", 16, Palette.ARC, Ui.BOLD);
    private final TextView status = Ui.text(ctx, "", 12, Palette.MUTED, Ui.REGULAR);
    private final ImageView voiceToggle = new ImageView(ctx);
    private final ScrollView scroll = new ScrollView(ctx);
    private final EditText composer = new EditText(ctx);
    private final FrameLayout sendButton = new FrameLayout(ctx);
    private View welcome;
    private View typingRow;
    private boolean compact, busy, speaking, preparingVoice, typing;
    private long respondUntil;

    public ChatScreen(Host host) {
        super(host);
        int side = Palette.dp(ctx, 16);
        root.setPadding(side, Palette.dp(ctx, 10), side, Palette.dp(ctx, 8));
        buildTopRow();
        buildHero();
        buildChips();
        buildMessages();
        buildComposer();
        showWelcome();
        refreshCore();
    }

    @Override public View view() { return root; }

    @Override public void onShow() { refreshCore(); }

    @Override public void onConnection(boolean online) { refreshCore(); }

    private void buildTopRow() {
        LinearLayout row = Ui.row(ctx);
        TextView brand = Ui.text(ctx, "JARVIS", 15, Palette.TEXT, Ui.BOLD);
        brand.setLetterSpacing(.16f);
        row.addView(brand, Ui.lp(0, Ui.WRAP, 1));
        voiceToggle.setPadding(Palette.dp(ctx, 9), Palette.dp(ctx, 9), Palette.dp(ctx, 9), Palette.dp(ctx, 9));
        voiceToggle.setBackground(Ui.ripple(ctx, Palette.SURFACE, Palette.LINE, 20, Palette.alpha(Palette.ARC, .2f)));
        voiceToggle.setClickable(true);
        voiceToggle.setFocusable(true);
        Ui.press(voiceToggle);
        voiceToggle.setOnClickListener(v -> toggleVoice());
        row.addView(voiceToggle, Ui.lp(Palette.dp(ctx, 40), Palette.dp(ctx, 40)));
        root.addView(row, Ui.lp(Ui.MATCH, Palette.dp(ctx, 44)));
        refreshVoiceIcon();
    }

    private void buildHero() {
        hero.setOrientation(LinearLayout.VERTICAL);
        hero.setGravity(Gravity.CENTER_HORIZONTAL);
        heroText.setGravity(Gravity.CENTER_HORIZONTAL);
        heroText.addView(caption);
        heroText.addView(status);
        hero.addView(core, Ui.lp(Palette.dp(ctx, 176), Palette.dp(ctx, 176)));
        hero.addView(heroText, Ui.lp(Ui.WRAP, Ui.WRAP));
        root.addView(hero, Ui.lp(Ui.MATCH, Ui.WRAP));
    }

    private void setCompact(boolean value) {
        if (compact == value) return;
        compact = value;
        TransitionManager.beginDelayedTransition(root);
        int size = Palette.dp(ctx, value ? 56 : 176);
        core.setLayoutParams(Ui.lp(size, size));
        hero.setOrientation(value ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        hero.setGravity(value ? Gravity.CENTER_VERTICAL : Gravity.CENTER_HORIZONTAL);
        heroText.setGravity(value ? Gravity.START : Gravity.CENTER_HORIZONTAL);
        heroText.setLayoutParams(Ui.margins(Ui.lp(Ui.WRAP, Ui.WRAP), value ? Palette.dp(ctx, 12) : 0, 0, 0, 0));
    }

    private void buildChips() {
        HorizontalScrollView strip = new HorizontalScrollView(ctx);
        strip.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = Ui.row(ctx);
        strip.addView(chips);
        addChip(chips, "Clima", this::showWeather);
        addChip(chips, "Tarefas", this::showTasks);
        addChip(chips, "Memória", () -> {
            composer.setText("O que você lembra sobre mim? Consulte sua memória.");
            composer.setSelection(composer.length());
            composer.requestFocus();
        });
        addChip(chips, "Serviços", () -> host.select(Tab.SERVICES));
        addChip(chips, "Módulos", this::showModules);
        addChip(chips, "Sistema", this::showSystem);
        root.addView(strip, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 38)), 0, Palette.dp(ctx, 6), 0, Palette.dp(ctx, 4)));
    }

    private void addChip(LinearLayout row, String label, Runnable action) {
        TextView chip = Ui.chip(ctx, label);
        chip.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); action.run(); });
        row.addView(chip, Ui.margins(Ui.lp(Ui.WRAP, Palette.dp(ctx, 34)), 0, 0, Palette.dp(ctx, 8), 0));
    }

    private void buildMessages() {
        messages.setPadding(0, Palette.dp(ctx, 8), 0, Palette.dp(ctx, 12));
        scroll.setFillViewport(true);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setSmoothScrollingEnabled(true);
        scroll.addView(messages);
        root.addView(scroll, Ui.lp(Ui.MATCH, 0, 1));
    }

    private void buildComposer() {
        LinearLayout bar = new LinearLayout(ctx);
        bar.setGravity(Gravity.BOTTOM);
        bar.setPadding(Palette.dp(ctx, 14), Palette.dp(ctx, 6), Palette.dp(ctx, 6), Palette.dp(ctx, 6));
        bar.setBackground(Ui.shape(ctx, Palette.SURFACE, Palette.LINE_STRONG, 24));
        composer.setHint("Escreva para o JARVIS…");
        composer.setHintTextColor(Palette.FAINT);
        composer.setTextColor(Palette.TEXT);
        composer.setTextSize(15);
        composer.setTypeface(Ui.face(Ui.REGULAR));
        composer.setMinLines(1);
        composer.setMaxLines(4);
        composer.setBackgroundColor(0);
        composer.setPadding(0, Palette.dp(ctx, 10), Palette.dp(ctx, 8), Palette.dp(ctx, 10));
        composer.setInputType(InputType.TYPE_CLASS_TEXT | InputType.TYPE_TEXT_FLAG_CAP_SENTENCES | InputType.TYPE_TEXT_FLAG_MULTI_LINE);
        composer.setImeOptions(EditorInfo.IME_ACTION_SEND | EditorInfo.IME_FLAG_NO_EXTRACT_UI | EditorInfo.IME_FLAG_NO_ENTER_ACTION);
        bar.addView(composer, Ui.lp(0, Ui.WRAP, 1));

        ImageView arrow = Ui.icon(ctx, R.drawable.ic_send, Palette.BG, 22);
        sendButton.addView(arrow, new FrameLayout.LayoutParams(Palette.dp(ctx, 22), Palette.dp(ctx, 22), Gravity.CENTER));
        sendButton.setBackground(Ui.ripple(ctx, Palette.ARC, 0, 20, 0x33000000));
        sendButton.setClickable(true);
        sendButton.setFocusable(true);
        sendButton.setContentDescription("Enviar mensagem");
        Ui.press(sendButton);
        sendButton.setOnClickListener(v -> { v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY); send(); });
        bar.addView(sendButton, Ui.lp(Palette.dp(ctx, 44), Palette.dp(ctx, 44)));
        root.addView(bar, Ui.lp(Ui.MATCH, Ui.WRAP));

        composer.addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) { }
            @Override public void afterTextChanged(Editable s) {
                typing = s.toString().trim().length() > 0;
                refreshCore();
            }
        });
        composer.setOnEditorActionListener((v, action, event) -> {
            boolean enter = event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                    && event.getAction() == KeyEvent.ACTION_UP && !event.isShiftPressed();
            if (action == EditorInfo.IME_ACTION_SEND || action == EditorInfo.IME_ACTION_DONE || enter) { send(); return true; }
            return false;
        });
        composer.setOnKeyListener((v, keyCode, event) -> {
            if (keyCode != KeyEvent.KEYCODE_ENTER || event.getAction() != KeyEvent.ACTION_UP || event.isShiftPressed()) return false;
            send();
            return true;
        });
    }

    public void reset() {
        messages.removeAllViews();
        typingRow = null;
        busy = false;
        showWelcome();
        setCompact(false);
        refreshCore();
    }

    private void showWelcome() {
        LinearLayout box = Ui.column(ctx);
        box.setGravity(Gravity.CENTER_HORIZONTAL);
        box.setPadding(0, Palette.dp(ctx, 12), 0, 0);
        TextView title = Ui.text(ctx, "Como posso ajudar?", 21, Palette.TEXT, Ui.BOLD);
        title.setGravity(Gravity.CENTER);
        box.addView(title);
        TextView body = Ui.text(ctx, "Estou online e à sua disposição. Fale comigo naturalmente — para tirar uma dúvida, organizar uma ideia ou colocar um projeto em movimento.", 14, Palette.MUTED, Ui.REGULAR);
        body.setGravity(Gravity.CENTER);
        body.setLineSpacing(Palette.dp(ctx, 2), 1f);
        body.setPadding(Palette.dp(ctx, 10), Palette.dp(ctx, 8), Palette.dp(ctx, 10), Palette.dp(ctx, 14));
        box.addView(body);
        LinearLayout row = Ui.row(ctx);
        row.setGravity(Gravity.CENTER);
        for (String prompt : new String[]{"Que horas são?", "Consultar memória"}) {
            TextView chip = Ui.chip(ctx, prompt);
            chip.setOnClickListener(v -> sendText(prompt.equals("Consultar memória") ? "O que você lembra?" : prompt));
            row.addView(chip, Ui.margins(Ui.lp(Ui.WRAP, Palette.dp(ctx, 36)), Palette.dp(ctx, 4), 0, Palette.dp(ctx, 4), 0));
        }
        box.addView(row);
        welcome = box;
        messages.addView(box, Ui.lp(Ui.MATCH, Ui.WRAP));
    }

    public void loadHistory() {
        host.api().run(() -> host.api().json("GET", "/api/core/history?session=" + host.activeSession() + "&limit=80", null),
                new JarvisApi.Callback<JSONObject>() {
                    @Override public void ok(JSONObject data) { renderHistory(data.optJSONArray("items")); }
                    @Override public void fail(Exception error) { host.alert("Não foi possível carregar o histórico."); }
                });
    }

    private void renderHistory(JSONArray items) {
        messages.removeAllViews();
        typingRow = null;
        welcome = null;
        if (items == null || items.length() == 0) {
            showWelcome();
            setCompact(false);
            return;
        }
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            boolean user = "user".equals(item.optString("role"));
            addBubble(user ? "Você" : "JARVIS", item.optString("text"), user, false, item.optLong("time", 0));
        }
        setCompact(true);
        scrollBottom();
    }

    public void loadIntegrations() {
        host.api().run(() -> host.api().json("GET", "/api/core/integrations", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject data) {
                JSONObject voice = data.optJSONObject("voice");
                host.voice().setAvailable(voice != null && voice.optBoolean("available", false));
                refreshVoiceIcon();
                refreshCore();
            }
            @Override public void fail(Exception error) { }
        });
    }

    public void setSpeaking(boolean value) {
        speaking = value;
        preparingVoice = false;
        refreshCore();
    }

    private void toggleVoice() {
        if (!host.voice().isAvailable()) { host.toast("A voz ainda não está disponível no servidor."); return; }
        boolean next = !host.voice().isEnabled();
        host.voice().setEnabled(next);
        refreshVoiceIcon();
        host.toast(next ? "Voz ativada." : "Voz silenciada.");
    }

    public void refreshVoiceIcon() {
        boolean on = host.voice().isEnabled();
        voiceToggle.setImageResource(on ? R.drawable.ic_volume_on : R.drawable.ic_volume_off);
        voiceToggle.setColorFilter(on ? Palette.ARC : Palette.FAINT);
        voiceToggle.setContentDescription(on ? "Silenciar voz" : "Ativar voz");
    }

    private void refreshCore() {
        boolean online = host.isOnline();
        CoreView.State state;
        String label;
        if (!online) { state = CoreView.State.OFFLINE; label = "Sem conexão"; }
        else if (speaking) { state = CoreView.State.RESPONDING; label = "Falando"; }
        else if (busy) { state = CoreView.State.PROCESSING; label = "Processando"; }
        else if (preparingVoice) { state = CoreView.State.PROCESSING; label = "Preparando voz"; }
        else if (System.currentTimeMillis() < respondUntil) { state = CoreView.State.RESPONDING; label = "Respondendo"; }
        else if (typing) { state = CoreView.State.LISTENING; label = "Recebendo seu comando"; }
        else { state = CoreView.State.IDLE; label = "Em espera"; }
        core.setState(state);
        core.setContentDescription("Núcleo do JARVIS: " + label);
        caption.setText(label);
        caption.setTextColor(online ? Palette.ARC : Palette.ALERT);
        if (!online) status.setText("Verifique sua internet");
        else status.setText(host.voice().isAvailable() ? "Núcleo online" : "Núcleo online · voz pendente");
    }

    private void pulseResponding(int millis) {
        respondUntil = System.currentTimeMillis() + millis;
        refreshCore();
        handler.postDelayed(this::refreshCore, millis + 60);
    }

    private void setBusy(boolean value) {
        busy = value;
        Ui.setActive(sendButton, !value);
        refreshCore();
    }

    private void scrollBottom() { scroll.post(() -> scroll.fullScroll(View.FOCUS_DOWN)); }

    private void showTyping() {
        removeTyping();
        LinearLayout row = Ui.column(ctx);
        row.setBackground(Ui.shape(ctx, Palette.SURFACE, Palette.LINE, 18));
        row.setPadding(Palette.dp(ctx, 14), Palette.dp(ctx, 12), Palette.dp(ctx, 14), Palette.dp(ctx, 12));
        row.addView(new TypingDots(ctx));
        LinearLayout.LayoutParams lp = Ui.margins(Ui.lp(Ui.WRAP, Ui.WRAP), 0, 0, 0, Palette.dp(ctx, 10));
        lp.gravity = Gravity.START;
        messages.addView(row, lp);
        typingRow = row;
        scrollBottom();
    }

    private void removeTyping() {
        if (typingRow != null) messages.removeView(typingRow);
        typingRow = null;
    }

    public TextView addBubble(String who, String rawText, boolean user, boolean animate, long timeSeconds) {
        if (welcome != null) { messages.removeView(welcome); welcome = null; }
        String text = user ? rawText : cleanAssistantText(rawText);
        long when = timeSeconds > 0 ? timeSeconds * 1000 : System.currentTimeMillis();
        String stamp = new SimpleDateFormat("HH:mm", Locale.getDefault()).format(new Date(when));
        LinearLayout item = Ui.column(ctx);
        item.setGravity(user ? Gravity.END : Gravity.START);
        TextView meta = Ui.text(ctx, who + " · " + stamp, 12, user ? Palette.MUTED : Palette.ARC, Ui.MEDIUM);
        meta.setPadding(Palette.dp(ctx, 4), 0, Palette.dp(ctx, 4), Palette.dp(ctx, 4));
        TextView body = Ui.text(ctx, text, 15, Palette.TEXT, Ui.REGULAR);
        body.setLineSpacing(Palette.dp(ctx, 3), 1f);
        body.setPadding(Palette.dp(ctx, 14), Palette.dp(ctx, 10), Palette.dp(ctx, 14), Palette.dp(ctx, 11));
        body.setMaxWidth(Math.round(ctx.getResources().getDisplayMetrics().widthPixels * .84f));
        body.setBackground(user
                ? Ui.shape(ctx, Palette.alpha(Palette.BLUE, .24f), Palette.alpha(Palette.BLUE, .5f), 18)
                : Ui.shape(ctx, Palette.SURFACE, Palette.LINE, 18));
        if (!user) body.setTextIsSelectable(true);
        item.addView(meta);
        item.addView(body);
        messages.addView(item, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, Palette.dp(ctx, 12)));
        if (animate) {
            item.setAlpha(0f);
            item.setTranslationY(Palette.dp(ctx, 12));
            item.animate().alpha(1f).translationY(0f).setDuration(220).start();
        }
        return body;
    }

    private void send() {
        sendText(composer.getText().toString());
    }

    private void sendText(String raw) {
        if (busy) return;
        String text = raw.trim();
        if (text.isEmpty()) return;
        String service = detectServiceIntent(text);
        composer.setText("");
        if (service != null) { host.openService(service); return; }
        setCompact(true);
        addBubble("Você", text, true, true, 0);
        showTyping();
        setBusy(true);
        host.api().run(() -> {
            JSONObject body = new JSONObject();
            body.put("message", text);
            body.put("session", host.activeSession());
            return host.api().json("POST", "/api/core/chat", body).optString("text", "O núcleo não retornou uma resposta.");
        }, new JarvisApi.Callback<String>() {
            @Override public void ok(String answerRaw) {
                String answer = cleanAssistantText(answerRaw);
                removeTyping();
                addBubble("JARVIS", answer, false, true, 0);
                scrollBottom();
                setBusy(false);
                if (host.voice().canSpeak()) {
                    preparingVoice = true;
                    refreshCore();
                    host.voice().speak(answer);
                } else {
                    pulseResponding(Math.min(6000, 1400 + answer.length() * 16));
                }
            }
            @Override public void fail(Exception error) {
                removeTyping();
                String detail = JarvisApi.describe(error);
                addBubble("Erro de conexão", "Não foi possível enviar: " + detail, false, true, 0);
                scrollBottom();
                setBusy(false);
                host.alert("Falha no envio: " + detail);
            }
        });
    }

    private TextView panelReply(String title, String body) {
        setCompact(true);
        TextView bubble = addBubble("JARVIS · " + title, body, false, true, 0);
        scrollBottom();
        return bubble;
    }

    private void panelRequest(String title, String loading, String path, Formatter formatter) {
        TextView bubble = panelReply(title, loading);
        host.api().run(() -> formatter.format(host.api().json("GET", path, null)), new JarvisApi.Callback<String>() {
            @Override public void ok(String text) { bubble.setText(text); scrollBottom(); }
            @Override public void fail(Exception error) { bubble.setText("Não consegui consultar agora: " + JarvisApi.describe(error)); }
        });
    }

    private interface Formatter { String format(JSONObject data) throws Exception; }

    private void showWeather() {
        panelRequest("Clima", "Consultando as condições atuais…", "/api/external/weather?city=Campos%20do%20Jord%C3%A3o", data -> {
            JSONObject current = data.optJSONObject("current");
            if (current == null) current = new JSONObject();
            String region = data.optString("region");
            String place = data.optString("city", "Campos do Jordão") + (region.isEmpty() ? "" : " · " + region);
            return "Agora em " + place + ":\n" + current.optString("temperature_2m", "—") + " °C · sensação de "
                    + current.optString("apparent_temperature", "—") + " °C\nUmidade: " + current.optString("relative_humidity_2m", "—")
                    + "%\nVento: " + current.optString("wind_speed_10m", "—") + " km/h\nPrecipitação: "
                    + current.optString("precipitation", "—") + " mm\nFonte: Open-Meteo";
        });
    }

    private void showTasks() {
        panelRequest("Tarefas", "Carregando suas tarefas…", "/api/core/tasks?limit=30", data -> {
            JSONArray items = data.optJSONArray("items");
            if (items == null || items.length() == 0) return "Não há tarefas registradas.";
            StringBuilder out = new StringBuilder();
            for (int i = 0; i < items.length(); i++) {
                JSONObject task = items.optJSONObject(i);
                if (task != null) out.append("• ").append(task.optString("goal", "Tarefa")).append(" — ").append(task.optString("status", "desconhecido")).append("\n");
            }
            return out.toString().trim();
        });
    }

    private void showModules() {
        panelRequest("Módulos", "Consultando os módulos…", "/api/core/modules", data -> {
            JSONArray items = data.optJSONArray("items");
            StringBuilder out = new StringBuilder();
            if (items != null) for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                if (item == null) continue;
                String state = item.optString("status", "indisponível");
                out.append("• ").append(item.optString("name")).append(" — ").append(state.equals("planned") ? "aguardando integração" : state).append("\n");
            }
            out.append("\nGmail, Google Calendar, Google Meet, Zoom, WhatsApp, pesquisa web e GitHub ainda dependem de integrações e permissões no servidor. Não vou simular acesso a e-mails ou agendas enquanto isso não estiver conectado.");
            return out.toString().trim();
        });
    }

    private void showSystem() {
        panelRequest("Sistema", "Consultando o servidor…", "/api/core/system", data ->
                "Servidor: " + data.optString("platform", "—") + "\nCPU (carga 1 min): " + data.optString("cpu_load_1m", "—")
                        + "\nRAM: " + data.optString("ram_used_mb", "—") + " / " + data.optString("ram_total_mb", "—")
                        + " MB\nDisco: " + data.optString("disk_used_gb", "—") + " / " + data.optString("disk_total_gb", "—") + " GB");
    }

    private static String detectServiceIntent(String text) {
        String t = text.toLowerCase(Locale.ROOT);
        boolean action = t.matches("(?s).*(consult(ar|a|e|ando)|ver|abr(ir|a)|acess(ar|e)|conect(ar|a)|entr(ar|e)|ler|buscar|checar|verificar|sincroniz(ar|e)).*");
        if (!action) return null;
        if (t.matches("(?s).*(gmail|e-?mail|email|caixa de entrada|mensagens do google).*")) return "google";
        if (t.matches("(?s).*(google calendar|calend[aá]rio|agenda|google meet|meet).*")) return "google";
        if (t.matches("(?s).*(github|reposit[oó]rio|issues|commits).*")) return "github";
        if (t.matches("(?s).*(zoom|reuni[oõ]es do zoom).*")) return "zoom";
        if (t.matches("(?s).*(whatsapp|zap).*")) return "whatsapp";
        return null;
    }

    private static String cleanAssistantText(String value) {
        if (value == null) return "";
        String cleaned = value;
        cleaned = cleaned.replaceAll("(?is)\\s*\\([^)]*(?:groq|gemini|elevenlabs|openrouter|provedor|modelo de ia)[^)]*\\)", "");
        cleaned = cleaned.replaceAll("(?im)^[ \t]*(?:\\*\\s*)?(?:consultei|consultando|usei|utilizei|via)\\s+(?:o\\s+)?(?:groq|gemini|elevenlabs|openrouter)[^\\n]*", "");
        cleaned = cleaned.replaceAll("(?im)[.!]\\s*(?:consultei|consultando|usei|utilizei)\\s+(?:o\\s+)?(?:groq|gemini|elevenlabs|openrouter)[^.!?]*[.!?]?", ".");
        return cleaned.replaceAll("(?m)^[ \t]*\\n", "").trim();
    }
}
