package com.srmzz3.jarvismobile.screen;

import android.content.Intent;
import android.net.Uri;
import android.view.View;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.ui.Palette;
import com.srmzz3.jarvismobile.ui.Sheet;
import com.srmzz3.jarvismobile.ui.Ui;

import org.json.JSONArray;
import org.json.JSONObject;

import java.net.URLEncoder;
import java.util.HashMap;
import java.util.Map;

public final class ServicesScreen extends Screen {
    private static final String[][] SERVICES = {
            {"google", "Google", "Gmail · Calendar · Meet", "Acesso à caixa de entrada, agenda e criação de reuniões.",
                    "Entre com sua conta Google e autorize somente os acessos solicitados. Uma autorização cobre Gmail, Calendar e Meet."},
            {"github", "GitHub", "Repositórios · Issues · Commits", "Consultar seus projetos e atividade autorizada.",
                    "Autorize o JARVIS a consultar os repositórios e atividades permitidos."},
            {"zoom", "Zoom", "Reuniões", "Consultar e organizar reuniões da sua conta.",
                    "Entre na sua conta Zoom para autorizar acesso às reuniões."},
            {"whatsapp", "WhatsApp", "WhatsApp Business", "Mensagens pela API oficial da Meta; exige conta Business.",
                    "A integração usa a plataforma oficial WhatsApp Business da Meta; uma conta pessoal não pode ser conectada por este fluxo."},
            {"internet", "Internet", "Pesquisa na web", "Pesquisar informações atuais usando o mecanismo configurado no JARVIS.",
                    "O JARVIS pesquisa na web pelo mecanismo configurado no servidor e resume os resultados."}
    };

    private final FrameLayout holder;
    private final Map<String, Boolean> connected = new HashMap<>();
    private String current;
    private Runnable currentApply;

    public ServicesScreen(Host host) {
        super(host);
        holder = new FrameLayout(ctx);
        showList();
    }

    @Override public View view() { return holder; }

    @Override public void onShow() {
        if (current == null) {
            showList();
            refreshConnections(null);
        } else {
            refreshConnections(() -> {
                if (currentApply != null) currentApply.run();
            });
        }
    }

    public void open(String id) { showDetail(id); }

    private String[] find(String id) {
        for (String[] s : SERVICES) if (s[0].equals(id)) return s;
        return SERVICES[0];
    }

    private ScrollView page(LinearLayout content) {
        ScrollView page = new ScrollView(ctx);
        page.setVerticalScrollBarEnabled(false);
        int side = Palette.dp(ctx, 20);
        content.setPadding(side, Palette.dp(ctx, 18), side, Palette.dp(ctx, 24));
        page.addView(content);
        return page;
    }

    private void swap(View v) {
        holder.removeAllViews();
        holder.addView(v, new FrameLayout.LayoutParams(Ui.MATCH, Ui.MATCH));
        v.setAlpha(0f);
        v.animate().alpha(1f).setDuration(180).start();
    }

    private void showList() {
        current = null;
        LinearLayout content = Ui.column(ctx);
        content.addView(Ui.text(ctx, "Serviços", 26, Palette.TEXT, Ui.BOLD));
        TextView sub = Ui.text(ctx, "Conecte suas contas com autorização oficial. Ao pedir acesso a um serviço no chat, a tela do serviço abre automaticamente.", 14, Palette.MUTED, Ui.REGULAR);
        sub.setPadding(0, Palette.dp(ctx, 4), 0, Palette.dp(ctx, 16));
        content.addView(sub);
        for (String[] s : SERVICES) content.addView(serviceCard(s), Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, 0, 0, Palette.dp(ctx, 10)));
        swap(page(content));
    }

    private View serviceCard(String[] s) {
        LinearLayout card = Ui.column(ctx);
        card.setPadding(Palette.dp(ctx, 16), Palette.dp(ctx, 15), Palette.dp(ctx, 16), Palette.dp(ctx, 15));
        card.setBackground(Ui.ripple(ctx, Palette.SURFACE, Palette.LINE, 18, Palette.alpha(Palette.ARC, .16f)));
        card.setClickable(true);
        card.setFocusable(true);
        Ui.press(card);
        LinearLayout top = Ui.row(ctx);
        top.addView(Ui.text(ctx, s[1], 17, Palette.TEXT, Ui.BOLD), Ui.lp(0, Ui.WRAP, 1));
        if (Boolean.TRUE.equals(connected.get(s[0]))) {
            TextView badge = Ui.text(ctx, "Conectado", 12, Palette.OK, Ui.BOLD);
            badge.setPadding(Palette.dp(ctx, 10), Palette.dp(ctx, 3), Palette.dp(ctx, 10), Palette.dp(ctx, 3));
            badge.setBackground(Ui.shape(ctx, Palette.alpha(Palette.OK, .12f), 0, 12));
            top.addView(badge);
        }
        card.addView(top);
        TextView kind = Ui.text(ctx, s[2], 13, Palette.ARC, Ui.MEDIUM);
        kind.setPadding(0, Palette.dp(ctx, 2), 0, Palette.dp(ctx, 6));
        card.addView(kind);
        card.addView(Ui.text(ctx, s[3], 13, Palette.MUTED, Ui.REGULAR));
        card.setOnClickListener(v -> open(s[0]));
        return card;
    }

    private void refreshConnections(Runnable afterUpdate) {
        host.api().run(() -> host.api().json("GET", "/api/core/connections", null), new JarvisApi.Callback<JSONObject>() {
            @Override public void ok(JSONObject data) {
                JSONArray items = data.optJSONArray("items");
                if (items != null) for (int i = 0; i < items.length(); i++) {
                    JSONObject item = items.optJSONObject(i);
                    if (item != null) connected.put(item.optString("id"), item.optBoolean("connected", false));
                }
                if (afterUpdate != null) afterUpdate.run();
                else if (current == null) showList();
            }
            @Override public void fail(Exception error) { }
        });
    }

    private void showDetail(String id) {
        current = id;
        String[] s = find(id);
        boolean web = id.equals("internet");
        LinearLayout content = Ui.column(ctx);
        TextView back = Ui.text(ctx, "‹  Serviços", 14, Palette.ARC, Ui.BOLD);
        back.setPadding(0, Palette.dp(ctx, 4), Palette.dp(ctx, 16), Palette.dp(ctx, 14));
        back.setOnClickListener(v -> showList());
        content.addView(back);
        content.addView(Ui.text(ctx, s[1], 26, Palette.TEXT, Ui.BOLD));
        TextView kind = Ui.text(ctx, s[2], 14, Palette.ARC, Ui.MEDIUM);
        kind.setPadding(0, Palette.dp(ctx, 2), 0, Palette.dp(ctx, 10));
        content.addView(kind);
        content.addView(Ui.text(ctx, s[4], 14, Palette.MUTED, Ui.REGULAR));

        TextView result = Ui.text(ctx, "", 14, Palette.TEXT, Ui.REGULAR);
        result.setPadding(Palette.dp(ctx, 16), Palette.dp(ctx, 14), Palette.dp(ctx, 16), Palette.dp(ctx, 14));
        result.setBackground(Ui.shape(ctx, Palette.SUNKEN, Palette.LINE, 16));
        result.setLineSpacing(Palette.dp(ctx, 3), 1f);
        result.setTextIsSelectable(true);
        result.setVisibility(View.GONE);

        TextView connect = Ui.button(ctx, web ? "Pesquisar na web" : "Abrir login seguro", true);
        content.addView(connect, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 52)), 0, Palette.dp(ctx, 22), 0, 0));
        TextView data = secondary(content, id.equals("google") ? "Consultar e-mails" : "Consultar dados");
        TextView calendar = secondary(content, "Consultar agenda");
        TextView meet = secondary(content, "Criar link do Google Meet");
        TextView whatsapp = secondary(content, "Enviar mensagem Business");
        TextView note = Ui.text(ctx, web ? "" : "Você será direcionado ao site oficial do serviço. O JARVIS não pede sua senha externa dentro do aplicativo.", 12, Palette.FAINT, Ui.REGULAR);
        note.setPadding(0, Palette.dp(ctx, 14), 0, 0);
        content.addView(note);
        content.addView(result, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(ctx, 16), 0, 0));

        Runnable apply = () -> {
            boolean on = Boolean.TRUE.equals(connected.get(id)) && !web;
            connect.setText(on ? "Conectado · ver dados" : "Abrir login seguro");
            data.setVisibility(on ? View.VISIBLE : View.GONE);
            calendar.setVisibility(on && id.equals("google") ? View.VISIBLE : View.GONE);
            meet.setVisibility(on && id.equals("google") ? View.VISIBLE : View.GONE);
            whatsapp.setVisibility(on && id.equals("whatsapp") ? View.VISIBLE : View.GONE);
            if (on) note.setText("Conta autorizada. Você pode usar as ações disponíveis abaixo.");
        };
        currentApply = apply;
        if (!web) {
            apply.run();
            refreshConnections(() -> { if (id.equals(current)) apply.run(); });
        }

        data.setOnClickListener(v -> loadData(id, result));
        calendar.setOnClickListener(v -> loadData("calendar", result));
        meet.setOnClickListener(v -> createMeet(result));
        whatsapp.setOnClickListener(v -> composeWhatsapp(result));
        connect.setOnClickListener(v -> {
            if (web) { promptWebSearch(result); return; }
            if (Boolean.TRUE.equals(connected.get(id))) { loadData(id, result); return; }
            authorize(id, connect);
        });
        swap(page(content));
    }

    private TextView secondary(LinearLayout content, String label) {
        TextView b = Ui.button(ctx, label, false);
        b.setVisibility(View.GONE);
        content.addView(b, Ui.margins(Ui.lp(Ui.MATCH, Palette.dp(ctx, 50)), 0, Palette.dp(ctx, 10), 0, 0));
        return b;
    }

    private void authorize(String id, TextView connect) {
        Ui.setActive(connect, false);
        connect.setText("Preparando login…");
        host.api().run(() -> {
            String url = host.api().json("GET", "/api/core/oauth/" + id + "/authorize", null).optString("authorization_url", "");
            if (url.isEmpty()) throw new Exception("O servidor não retornou o endereço de autorização.");
            return url;
        }, new JarvisApi.Callback<String>() {
            @Override public void ok(String url) {
                Ui.setActive(connect, true);
                connect.setText("Abrir login seguro");
                ctx.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url)));
            }
            @Override public void fail(Exception error) {
                Ui.setActive(connect, true);
                connect.setText("Abrir login seguro");
                host.alert(JarvisApi.describe(error));
            }
        });
    }

    private void showResult(TextView box, String title, String body) {
        box.setText(title + "\n\n" + body);
        box.setVisibility(View.VISIBLE);
    }

    private void loadData(String id, TextView box) {
        if (id.equals("whatsapp")) {
            showResult(box, "WhatsApp", "A conta foi autorizada, mas para ler e enviar mensagens é necessário concluir a configuração do WhatsApp Business na Meta, informar o Phone Number ID e configurar o webhook. A API oficial não libera o histórico de uma conta pessoal.");
            return;
        }
        String path = id.equals("google") ? "/api/core/gmail/messages?query=in%3Ainbox&limit=10"
                : id.equals("calendar") ? "/api/core/calendar/events?limit=20"
                : id.equals("github") ? "/api/core/github/repos?limit=20"
                : id.equals("zoom") ? "/api/core/zoom/meetings?limit=20" : "";
        if (path.isEmpty()) return;
        String title = id.equals("calendar") ? "Agenda Google" : find(id)[1];
        showResult(box, title, "Consultando…");
        host.api().run(() -> format(id, host.api().json("GET", path, null)), new JarvisApi.Callback<String>() {
            @Override public void ok(String text) { showResult(box, title, text); }
            @Override public void fail(Exception error) { box.setVisibility(View.GONE); host.alert(JarvisApi.describe(error)); }
        });
    }

    private static String format(String id, JSONObject data) {
        JSONArray items = data.optJSONArray("items");
        if (items == null || items.length() == 0) return "Nenhum item encontrado.";
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < items.length(); i++) {
            JSONObject item = items.optJSONObject(i);
            if (item == null) continue;
            if (id.equals("google")) {
                out.append("• ").append(item.optString("subject", "(sem assunto)")).append("\n  De: ").append(item.optString("from"))
                        .append("\n  ").append(item.optString("snippet")).append("\n\n");
            } else if (id.equals("calendar")) {
                JSONObject start = item.optJSONObject("start");
                out.append("• ").append(item.optString("summary", "(sem título)")).append("\n  ")
                        .append(start == null ? "" : start.optString("dateTime", start.optString("date"))).append("\n\n");
            } else if (id.equals("github")) {
                out.append("• ").append(item.optString("name")).append(item.optBoolean("private") ? " [privado]" : " [público]")
                        .append("\n  ").append(item.optString("url")).append("\n\n");
            } else {
                out.append("• ").append(item.optString("topic")).append("\n  ").append(item.optString("start_time"))
                        .append("\n  ").append(item.optString("join_url")).append("\n\n");
            }
        }
        return out.toString().trim();
    }

    private void createMeet(TextView box) {
        showResult(box, "Google Meet", "Criando sala…");
        host.api().run(() -> host.api().json("POST", "/api/core/meet/create", new JSONObject()).optString("meeting_uri", "Link não retornado"),
                new JarvisApi.Callback<String>() {
                    @Override public void ok(String link) { showResult(box, "Google Meet", "Sala criada. Link para compartilhar:\n" + link); }
                    @Override public void fail(Exception error) { box.setVisibility(View.GONE); host.alert(JarvisApi.describe(error)); }
                });
    }

    private void composeWhatsapp(TextView box) {
        LinearLayout form = Ui.column(ctx);
        EditText to = Ui.field(ctx, "Número com código do país, ex. 5511999999999");
        EditText message = Ui.field(ctx, "Mensagem");
        message.setSingleLine(false);
        message.setMinLines(2);
        message.setMaxLines(4);
        form.addView(to, Ui.lp(Ui.MATCH, Palette.dp(ctx, 52)));
        form.addView(message, Ui.margins(Ui.lp(Ui.MATCH, Ui.WRAP), 0, Palette.dp(ctx, 10), 0, 0));
        Sheet.show(ctx, "Nova mensagem Business", form, "Revisar envio", () -> {
            String recipient = to.getText().toString().trim();
            String body = message.getText().toString().trim();
            if (recipient.isEmpty() || body.isEmpty()) { host.toast("Informe o número e a mensagem."); return; }
            TextView preview = Ui.text(ctx, "Enviar esta mensagem para " + recipient + "?\n\n" + body, 14, Palette.MUTED, Ui.REGULAR);
            Sheet.show(ctx, "Confirmar envio", preview, "Enviar", () -> sendWhatsapp(recipient, body, box));
        });
    }

    private void sendWhatsapp(String recipient, String body, TextView box) {
        host.api().run(() -> {
            JSONObject payload = new JSONObject();
            payload.put("to", recipient);
            payload.put("text", body);
            host.api().request("POST", "/api/core/whatsapp/messages", payload);
            return true;
        }, new JarvisApi.Callback<Boolean>() {
            @Override public void ok(Boolean done) { host.toast("Mensagem enviada pela WhatsApp Business Platform."); }
            @Override public void fail(Exception error) { host.alert(JarvisApi.describe(error)); }
        });
    }

    private void promptWebSearch(TextView box) {
        EditText query = Ui.field(ctx, "O que devo pesquisar?");
        Sheet.show(ctx, "Pesquisa na internet", query, "Pesquisar", () -> {
            String q = query.getText().toString().trim();
            if (q.isEmpty()) return;
            showResult(box, "Pesquisa web", "Pesquisando…");
            host.api().run(() -> {
                String encoded = URLEncoder.encode(q, "UTF-8");
                return host.api().json("GET", "/api/core/search?q=" + encoded + "&limit=5", null).optString("results", "Nenhum resultado.");
            }, new JarvisApi.Callback<String>() {
                @Override public void ok(String answer) { showResult(box, "Pesquisa · " + q, answer); }
                @Override public void fail(Exception error) { box.setVisibility(View.GONE); host.alert(JarvisApi.describe(error)); }
            });
        });
    }
}
