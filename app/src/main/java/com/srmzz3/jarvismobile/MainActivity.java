package com.srmzz3.jarvismobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.RectF;
import android.graphics.Path;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.app.AlertDialog;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.media.MediaPlayer;
import java.io.File;
import java.io.FileOutputStream;
import org.json.JSONArray;
import org.json.JSONObject;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {
    private static final String API = "https://jarvis-command-center-htlc.onrender.com";
    private int BG = Color.rgb(5,12,25), PANEL = Color.rgb(12,25,43), CYAN = Color.rgb(111,224,248), MUTED = Color.rgb(145,169,189), WHITE = Color.rgb(232,246,255), VIOLET = Color.rgb(151,126,255);
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String sessionToken = "";
    private LinearLayout root, content, messages, appHeader;
    private FrameLayout overlayRoot;
    private TextView activeNotice;
    private ScrollView messageScroll;
    private TextView status;
    private EditText username, password, composer;
    private Button send;
    private boolean busy = false;
    private boolean voiceEnabled = true;
    private MediaPlayer mediaPlayer;
    private Button voiceButton;
    private TextView integrationDetail;
    private boolean voiceAvailable = false;
    private boolean registrationMode = false;
    private String activeSession = "main";
    private String activeTheme = "orbital";
    private EditText confirmPassword;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        getWindow().setSoftInputMode(android.view.WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE | android.view.WindowManager.LayoutParams.SOFT_INPUT_STATE_ALWAYS_HIDDEN);
        if (android.os.Build.VERSION.SDK_INT >= 30) {
            getWindow().setDecorFitsSystemWindows(true);
            getWindow().getDecorView().setSystemUiVisibility(0);
        }
        prefs = getSharedPreferences("jarvis_private_session", MODE_PRIVATE);
        sessionToken = prefs.getString("session", "");
        voiceEnabled = prefs.getBoolean("voice_enabled", true);
        if (sessionToken.isEmpty()) showLogin(); else validateSession();
    }

    private void base(String title, String subtitle) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL);
        root.setBackgroundColor(Color.TRANSPARENT);
        root.setFocusableInTouchMode(true);
        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(dp(20),dp(12),dp(18),dp(12)); header.setBackground(new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{0xE90A1B30,0xD90B172B,0xE908192B}));
        View mark = orbView(40);
        mark.setOnClickListener(v -> { if (!sessionToken.isEmpty()) showCommandMenu(); });
        LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(dp(40),dp(40)); mp.rightMargin=dp(12); header.addView(mark,mp);
        LinearLayout identity = new LinearLayout(this); identity.setOrientation(LinearLayout.VERTICAL);
        TextView brand = new TextView(this); brand.setText(title); brand.setTextColor(CYAN); brand.setTextSize(16); brand.setLetterSpacing(.08f); brand.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        TextView sub = new TextView(this); sub.setText(subtitle); sub.setTextColor(MUTED); sub.setTextSize(9); sub.setLetterSpacing(.22f);
        identity.addView(brand); identity.addView(sub); header.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        identity.setOnClickListener(v -> { if (!sessionToken.isEmpty()) showCommandMenu(); });
        status = new TextView(this); status.setText("● INICIANDO"); status.setTextColor(MUTED); status.setTextSize(9); status.setLetterSpacing(.2f); status.setPadding(dp(9),dp(7),dp(9),dp(7)); status.setBackground(round(Color.rgb(10,31,48),Color.rgb(37,78,101),dp(18))); header.addView(status);
        appHeader = header;
        root.addView(header); View line = new View(this); line.setBackgroundColor(Color.rgb(28,68,91)); root.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(16),dp(14),dp(16),dp(12)); root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        overlayRoot = new FrameLayout(this);
        overlayRoot.setBackgroundColor(BG);
        overlayRoot.addView(new HudBackdropView(), new FrameLayout.LayoutParams(-1, -1));
        overlayRoot.addView(root, new FrameLayout.LayoutParams(-1, -1));
        setContentView(overlayRoot);
    }

    private void showLogin() {
        base("JARVIS", "ACESSO AO NÚCLEO");
        status.setText("● LOGIN SEGURO"); status.setTextColor(CYAN);
        content.setPadding(0,0,0,0);
        ScrollView page = new ScrollView(this); page.setFillViewport(true); page.setClipToPadding(false);
        LinearLayout form = new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setGravity(Gravity.CENTER_HORIZONTAL);
        form.setPadding(dp(24),dp(24),dp(24),dp(28)); page.addView(form,new ScrollView.LayoutParams(-1,-2));
        content.addView(page,new LinearLayout.LayoutParams(-1,-1));
        page.setVerticalScrollBarEnabled(false);
        page.setFocusable(false);
        View orb = orbView(112); LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(dp(112),dp(112)); op.bottomMargin=dp(18); form.addView(orb,op);
        TextView eyebrow = new TextView(this); eyebrow.setText("INTELIGÊNCIA PESSOAL  /  ONLINE"); eyebrow.setTextColor(CYAN); eyebrow.setTextSize(9); eyebrow.setLetterSpacing(.7f); form.addView(eyebrow);
        TextView heading = new TextView(this); heading.setText(registrationMode ? "Vamos nos conhecer." : "Que bom ter você de volta."); heading.setTextColor(WHITE); heading.setTextSize(25); heading.setTypeface(Typeface.create("sans-serif",Typeface.BOLD)); heading.setGravity(Gravity.CENTER); LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(-1,-2);hp.topMargin=dp(8);form.addView(heading,hp);
        TextView hint = new TextView(this); hint.setText(registrationMode ? "Crie seu acesso. Estarei por aqui sempre que precisar." : "O núcleo está à sua espera. Entre e vamos começar."); hint.setTextColor(MUTED); hint.setTextSize(13); hint.setGravity(Gravity.CENTER); hint.setPadding(0,dp(7),0,dp(22)); form.addView(hint);
        TextView userLabel=sectionLabel("USUÁRIO"); form.addView(userLabel); username = field("Seu nome de usuário"); username.setImeOptions(EditorInfo.IME_ACTION_NEXT); form.addView(username,fieldParams());
        keepFieldVisible(username, page);
        TextView passLabel=sectionLabel("SENHA"); LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-1,-2);lp.topMargin=dp(14);form.addView(passLabel,lp);
        password = field("Sua senha"); password.setInputType(129); password.setImeOptions(registrationMode?EditorInfo.IME_ACTION_NEXT:EditorInfo.IME_ACTION_DONE); LinearLayout.LayoutParams pp=fieldParams(); form.addView(password,pp); keepFieldVisible(password, page);
        if (registrationMode) {
            TextView confirmLabel=sectionLabel("CONFIRMAÇÃO"); LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(-1,-2);clp.topMargin=dp(14);form.addView(confirmLabel,clp);
            confirmPassword = field("Digite a senha novamente"); confirmPassword.setInputType(129); confirmPassword.setImeOptions(EditorInfo.IME_ACTION_DONE);
            form.addView(confirmPassword,fieldParams()); keepFieldVisible(confirmPassword, page);
        }
        Button action = primaryButton(registrationMode ? "CRIAR MINHA CONTA" : "ENTRAR NO JARVIS"); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(54)); bp.topMargin=dp(22); form.addView(action,bp);
        Button switchMode = smallButton(registrationMode ? "JÁ TENHO CONTA  ·  ENTRAR" : "CRIAR UMA CONTA NOVA");
        LinearLayout.LayoutParams smp=new LinearLayout.LayoutParams(-1,dp(48)); smp.topMargin=dp(10); form.addView(switchMode,smp);
        TextView foot = new TextView(this); foot.setText("SESSÃO PRIVADA  •  CONEXÃO CRIPTOGRAFADA"); foot.setTextColor(Color.rgb(100,126,148)); foot.setTextSize(9); foot.setLetterSpacing(.5f); foot.setGravity(Gravity.CENTER); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(22); form.addView(foot,fp);
        action.setOnClickListener(v -> { if (registrationMode) register(); else login(); });
        switchMode.setOnClickListener(v -> { registrationMode = !registrationMode; showLogin(); });
        password.setOnEditorActionListener((v,a,event)->{if(a==EditorInfo.IME_ACTION_DONE){if(registrationMode)register();else login();return true;}return false;});
        if(registrationMode) confirmPassword.setOnEditorActionListener((v,a,event)->{if(a==EditorInfo.IME_ACTION_DONE){register();return true;}return false;});
    }

    private void showChat() {
        // A autenticação usa o mesmo estado busy do chat; sempre liberar ao entrar na conversa.
        busy = false;
        base("JARVIS", "COMMAND CENTER");
        // Controles compactos ficam no cabeçalho principal; não há mais cartão flutuante.
        Button mute = iconButton(voiceEnabled ? "◖))" : "◖×");
        mute.setTextSize(13); mute.setContentDescription(voiceEnabled ? "Silenciar voz" : "Ativar voz");
        LinearLayout.LayoutParams muteParams = new LinearLayout.LayoutParams(dp(34), dp(38));
        muteParams.leftMargin = dp(4); appHeader.addView(mute, muteParams);
        TextView exit = new TextView(this); exit.setText("Sair"); exit.setTextColor(0xFF9BB9CC);
        exit.setTextSize(12); exit.setGravity(Gravity.CENTER); exit.setPadding(dp(8), 0, dp(5), 0);
        exit.setBackground(round(0x22243B52,0x335A8198,dp(10)));
        LinearLayout.LayoutParams exitParams = new LinearLayout.LayoutParams(-2, dp(34));
        exitParams.leftMargin = dp(5); exitParams.rightMargin = dp(2); appHeader.addView(exit, exitParams);
        exit.setOnClickListener(v -> logout());
        mute.setOnClickListener(v->{if(!voiceAvailable){toast("A voz ainda não está disponível no servidor.");return;}voiceEnabled=!voiceEnabled;prefs.edit().putBoolean("voice_enabled",voiceEnabled).apply();mute.setText(voiceEnabled?"◖))":"◖×");mute.setContentDescription(voiceEnabled?"Silenciar voz":"Ativar voz");if(!voiceEnabled)stopAudio();toast(voiceEnabled?"Voz ativada.":"Voz silenciada.");});
        addQuickActions();
        messageScroll = new ScrollView(this); messageScroll.setFillViewport(true); messageScroll.setSmoothScrollingEnabled(true); messages = new LinearLayout(this); messages.setOrientation(LinearLayout.VERTICAL); messages.setPadding(dp(2),dp(8),dp(2),dp(16)); messageScroll.addView(messages); content.addView(messageScroll,new LinearLayout.LayoutParams(-1,0,1));
        View separator=new View(this);separator.setBackgroundColor(Color.rgb(26,57,77));LinearLayout.LayoutParams sep=new LinearLayout.LayoutParams(-1,dp(1));sep.topMargin=dp(7);sep.bottomMargin=dp(9);content.addView(separator,sep);
        LinearLayout compose = new LinearLayout(this); compose.setGravity(Gravity.CENTER_VERTICAL); compose.setPadding(dp(12),dp(7),dp(7),dp(7)); compose.setBackground(round(Color.rgb(6,17,33),Color.rgb(73,139,174),dp(16)));
        composer = new EditText(this); composer.setHint("Escreva para o JARVIS..."); composer.setHintTextColor(Color.rgb(102,126,148)); composer.setTextColor(WHITE); composer.setTextSize(15); composer.setMinLines(1); composer.setMaxLines(4); composer.setInputType(android.text.InputType.TYPE_CLASS_TEXT|android.text.InputType.TYPE_TEXT_FLAG_CAP_SENTENCES|android.text.InputType.TYPE_TEXT_FLAG_MULTI_LINE); composer.setImeOptions(EditorInfo.IME_ACTION_SEND|EditorInfo.IME_FLAG_NO_EXTRACT_UI|EditorInfo.IME_FLAG_NO_ENTER_ACTION); composer.setBackgroundColor(Color.TRANSPARENT); composer.setPadding(dp(5),dp(8),dp(5),dp(8)); compose.addView(composer,new LinearLayout.LayoutParams(0,-2,1));
        send = primaryButton("➤"); send.setTextSize(19); send.setPadding(0,0,0,dp(2)); compose.addView(send,new LinearLayout.LayoutParams(dp(48),dp(46))); content.addView(compose,new LinearLayout.LayoutParams(-1,-2));
        send.setOnClickListener(v -> sendMessage());
        composer.setOnEditorActionListener((v,action,event)->{if(action==EditorInfo.IME_ACTION_SEND || action==EditorInfo.IME_ACTION_DONE || (event!=null&&event.getKeyCode()==android.view.KeyEvent.KEYCODE_ENTER&&event.getAction()==android.view.KeyEvent.ACTION_UP&&!event.isShiftPressed())){sendMessage();return true;}return false;});
        composer.setOnKeyListener((v,keyCode,event)->keyCode==android.view.KeyEvent.KEYCODE_ENTER && event.getAction()==android.view.KeyEvent.ACTION_UP && !event.isShiftPressed() && (sendMessageFromKey()));
        status.setText("● CONECTADO"); status.setTextColor(Color.rgb(117,213,160));
        loadIntegrations();
        loadHistory();
    }

    private void showCommandMenu() {
        io.execute(() -> { try {
            JSONObject data=new JSONObject(request("GET","/api/core/sessions?limit=50",null));
            JSONArray items=data.optJSONArray("items");
            runOnUiThread(() -> {
                java.util.ArrayList<String> labels=new java.util.ArrayList<>();
                java.util.ArrayList<String> ids=new java.util.ArrayList<>();
                labels.add("＋  Nova conversa"); ids.add("__new__");
                if(items!=null) for(int i=0;i<items.length();i++){
                    JSONObject item=items.optJSONObject(i);String id=item.optString("session");
                    String preview=item.optString("preview","Conversa").replaceAll("\\s+"," ");
                    if(preview.length()>42)preview=preview.substring(0,42)+"…";
                    labels.add("◈  "+preview+"  ·  "+item.optInt("messages")+" msgs");ids.add(id);
                }
                labels.add("⌘  Serviços e integrações");ids.add("__services__");
                labels.add("◐  Tema e paleta de cores");ids.add("__theme__");
                String[] choices=labels.toArray(new String[0]);
                new AlertDialog.Builder(this).setTitle("JARVIS  /  CENTRAL DE COMANDO")
                    .setItems(choices,(dialog,which)->{
                        String selected=ids.get(which);
                        if(selected.equals("__new__")){activeSession="chat_"+java.util.UUID.randomUUID().toString().replace("-","").substring(0,16);messages.removeAllViews();addBubble("JARVIS","Nova conversa iniciada. Como posso ajudar?",false);}
                        else if(selected.equals("__services__"))showServices();
                        else if(selected.equals("__theme__"))showThemePicker();
                        else {activeSession=selected;loadHistory();}
                    }).setNegativeButton("Fechar",null).show();
            });
        } catch(Exception e){runOnUiThread(()->toast("Não foi possível carregar suas conversas."));}});
    }

    private String detectServiceIntent(String text) {
        String t=text.toLowerCase(java.util.Locale.ROOT);
        boolean action=t.matches("(?s).*(consult(ar|a|e|ando)|ver|abr(ir|a)|acess(ar|e)|conect(ar|a)|entr(ar|e)|ler|buscar|checar|verificar|sincroniz(ar|e)).*");
        if(!action)return null;
        if(t.matches("(?s).*(gmail|e-?mail|email|caixa de entrada|mensagens do google).*"))return "google";
        if(t.matches("(?s).*(google calendar|calend[aá]rio|agenda|google meet|meet).*"))return "google";
        if(t.matches("(?s).*(github|reposit[oó]rio|issues|commits).*"))return "github";
        if(t.matches("(?s).*(zoom|reuni[oõ]es do zoom).*"))return "zoom";
        if(t.matches("(?s).*(whatsapp|zap).*"))return "whatsapp";
        return null;
    }

    private void showServices() {
        content.removeAllViews();
        TextView title=sectionLabel("INTEGRAÇÕES  /  CONTAS EXTERNAS");content.addView(title);
        TextView hint=new TextView(this);hint.setText("Conecte suas contas com autorização oficial. Ao pedir acesso a um serviço no chat, esta tela também será aberta automaticamente.");hint.setTextColor(MUTED);hint.setTextSize(12);hint.setPadding(0,dp(6),0,dp(14));content.addView(hint);
        ScrollView list=new ScrollView(this);LinearLayout cards=new LinearLayout(this);cards.setOrientation(LinearLayout.VERTICAL);list.addView(cards);content.addView(list,new LinearLayout.LayoutParams(-1,0,1));
        addServiceCard(cards,"GOOGLE","Gmail · Calendar · Meet","Acesso à caixa de entrada, agenda e criação de reuniões.","google");
        addServiceCard(cards,"GITHUB","Repositórios · Issues · Commits","Consultar seus projetos e atividade autorizada.","github");
        addServiceCard(cards,"ZOOM","Reuniões","Consultar e organizar reuniões da sua conta.","zoom");
        addServiceCard(cards,"WHATSAPP","WhatsApp Business","Mensagens pela API oficial da Meta; exige conta Business.","whatsapp");
        addServiceCard(cards,"INTERNET","Pesquisa na web","Pesquisar informações atuais usando o mecanismo configurado no JARVIS.","internet");
        Button back=smallButton("VOLTAR AO CHAT");LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(46));bp.topMargin=dp(10);content.addView(back,bp);back.setOnClickListener(v->showChat());
    }

    private void createMeetLink() {
        io.execute(()->{try{JSONObject result=new JSONObject(request("POST","/api/core/meet/create",new JSONObject()));String link=result.optString("meeting_uri","Link não retornado");runOnUiThread(()->addPanelReply("GOOGLE MEET","Sala criada. Link para compartilhar:\n"+link));}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});
    }

    private void showWhatsAppComposer() {
        LinearLayout form=new LinearLayout(this);form.setOrientation(LinearLayout.VERTICAL);form.setPadding(dp(8),dp(4),dp(8),0);
        EditText to=field("Número com código do país, ex. 5511999999999");form.addView(to,new LinearLayout.LayoutParams(-1,dp(52)));
        EditText message=field("Mensagem");message.setSingleLine(false);message.setMinLines(2);message.setMaxLines(4);LinearLayout.LayoutParams mp=new LinearLayout.LayoutParams(-1,dp(92));mp.topMargin=dp(8);form.addView(message,mp);
        new AlertDialog.Builder(this).setTitle("NOVA MENSAGEM BUSINESS").setView(form).setNegativeButton("Cancelar",null).setPositiveButton("Revisar envio",(d,w)->{
            String recipient=to.getText().toString().trim(),body=message.getText().toString().trim();
            if(recipient.isEmpty()||body.isEmpty()){toast("Informe o número e a mensagem.");return;}
            new AlertDialog.Builder(this).setTitle("CONFIRMAR ENVIO").setMessage("Enviar esta mensagem para "+recipient+"?\n\n"+body).setNegativeButton("Não enviar",null).setPositiveButton("Enviar",(dialog,which)->sendWhatsAppMessage(recipient,body)).show();
        }).show();
    }

    private void sendWhatsAppMessage(String recipient,String body) {
        io.execute(()->{try{JSONObject payload=new JSONObject();payload.put("to",recipient);payload.put("text",body);request("POST","/api/core/whatsapp/messages",payload);runOnUiThread(()->toast("Mensagem enviada pela WhatsApp Business Platform."));}catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});
    }

    private void showWebSearchPrompt() {
        EditText query=field("O que devo pesquisar?");
        new AlertDialog.Builder(this).setTitle("PESQUISA NA INTERNET").setView(query)
            .setNegativeButton("Cancelar",null).setPositiveButton("Pesquisar",(dialog,which)->runWebSearch(query.getText().toString().trim())).show();
    }

    private void runWebSearch(String query) {
        if(query.isEmpty())return;
        io.execute(()->{try{
            String encoded=java.net.URLEncoder.encode(query,"UTF-8");
            JSONObject result=new JSONObject(request("GET","/api/core/search?q="+encoded+"&limit=5",null));
            String answer=result.optString("results","Nenhum resultado.");
            runOnUiThread(()->addPanelReply("PESQUISA WEB",answer));
        }catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});
    }

    private void loadServiceData(String id) {
        String path=id.equals("google")?"/api/core/gmail/messages?query=in%3Ainbox&limit=10":id.equals("calendar")?"/api/core/calendar/events?limit=20":id.equals("github")?"/api/core/github/repos?limit=20":id.equals("zoom")?"/api/core/zoom/meetings?limit=20":"";
        if(id.equals("whatsapp")){addPanelReply("WHATSAPP","A conta foi autorizada, mas para ler e enviar mensagens é necessário concluir a configuração do WhatsApp Business na Meta, informar o Phone Number ID e configurar o webhook. A API oficial não libera o histórico de uma conta pessoal.");return;}
        if(path.isEmpty())return;
        io.execute(()->{try{
            JSONObject data=new JSONObject(request("GET",path,null));JSONArray items=data.optJSONArray("items");StringBuilder out=new StringBuilder();
            if(items==null||items.length()==0)out.append("Nenhum item encontrado.");
            else for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);
                if(id.equals("google"))out.append("• ").append(item.optString("subject","(sem assunto)")).append("\n  De: ").append(item.optString("from")).append("\n  ").append(item.optString("snippet")).append("\n\n");
                else if(id.equals("calendar"))out.append("• ").append(item.optString("summary","(sem título)")).append("\n  ").append(item.optJSONObject("start")==null?"":item.optJSONObject("start").optString("dateTime",item.optJSONObject("start").optString("date"))).append("\n\n");
                else if(id.equals("github"))out.append("• ").append(item.optString("name")).append(item.optBoolean("private")?" [privado]":" [público]").append("\n  ").append(item.optString("url")).append("\n\n");
                else out.append("• ").append(item.optString("topic")).append("\n  ").append(item.optString("start_time")).append("\n  ").append(item.optString("join_url")).append("\n\n");
            }
            runOnUiThread(()->addPanelReply(id.equals("calendar")?"AGENDA GOOGLE":id.toUpperCase(),out.toString().trim()));
        }catch(Exception e){runOnUiThread(()->toast(e.getMessage()));}});
    }

    private void addServiceCard(LinearLayout parent,String name,String subtitle,String description,String id) {
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(14),dp(12),dp(14),dp(12));card.setBackground(round(0xD90A1B30,0x66508BA5,dp(14)));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(9);parent.addView(card,cp);
        TextView n=new TextView(this);n.setText(name);n.setTextColor(CYAN);n.setTextSize(12);n.setTypeface(Typeface.DEFAULT_BOLD);card.addView(n);
        TextView sub=new TextView(this);sub.setText(subtitle);sub.setTextColor(WHITE);sub.setTextSize(14);sub.setPadding(0,dp(4),0,dp(3));card.addView(sub);
        TextView d=new TextView(this);d.setText(description);d.setTextColor(MUTED);d.setTextSize(11);card.addView(d);
        Button connect=smallButton("CONECTAR CON "+name);LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(-1,dp(42));p.topMargin=dp(10);card.addView(connect,p);
        connect.setOnClickListener(v->showServiceLogin(id));
    }

    private void showServiceLogin(String id) {
        if(id.equals("internet")){showWebSearchPrompt();return;}
        String title=id.equals("google")?"Google · Gmail / Calendar / Meet":id.equals("github")?"GitHub":id.equals("zoom")?"Zoom":"WhatsApp Business";
        String detail=id.equals("google")?"Entre com sua conta Google e autorize somente os acessos solicitados. Uma autorização cobre Gmail, Calendar e Meet.":id.equals("github")?"Autorize o JARVIS a consultar os repositórios e atividades permitidos.":id.equals("zoom")?"Entre na sua conta Zoom para autorizar acesso às reuniões.":"A integração usa a plataforma oficial WhatsApp Business da Meta; uma conta pessoal não pode ser conectada por este fluxo.";
        content.removeAllViews();TextView heading=new TextView(this);heading.setText(title);heading.setTextColor(CYAN);heading.setTextSize(19);heading.setTypeface(Typeface.DEFAULT_BOLD);content.addView(heading);
        TextView desc=new TextView(this);desc.setText(detail);desc.setTextColor(MUTED);desc.setTextSize(13);desc.setPadding(0,dp(12),0,dp(18));content.addView(desc);
        Button connect=primaryButton("ABRIR LOGIN SEGURO");content.addView(connect,new LinearLayout.LayoutParams(-1,dp(52)));
        Button dataButton=smallButton(id.equals("google")?"CONSULTAR EMAILS":"CONSULTAR DADOS");LinearLayout.LayoutParams dbp=new LinearLayout.LayoutParams(-1,dp(44));dbp.topMargin=dp(8);content.addView(dataButton,dbp);dataButton.setVisibility(View.GONE);
        Button calendarButton=smallButton("CONSULTAR AGENDA");LinearLayout.LayoutParams cbp=new LinearLayout.LayoutParams(-1,dp(44));cbp.topMargin=dp(6);content.addView(calendarButton,cbp);calendarButton.setVisibility(View.GONE);
        Button meetButton=smallButton("CRIAR LINK DO GOOGLE MEET");LinearLayout.LayoutParams mbp=new LinearLayout.LayoutParams(-1,dp(44));mbp.topMargin=dp(6);content.addView(meetButton,mbp);meetButton.setVisibility(View.GONE);
        Button whatsappButton=smallButton("ENVIAR MENSAGEM BUSINESS");LinearLayout.LayoutParams wbp=new LinearLayout.LayoutParams(-1,dp(44));wbp.topMargin=dp(6);content.addView(whatsappButton,wbp);whatsappButton.setVisibility(View.GONE);
        TextView note=new TextView(this);note.setText("Você será direcionado ao site oficial do serviço. O JARVIS não pede sua senha externa dentro do aplicativo.");note.setTextColor(MUTED);note.setTextSize(11);note.setPadding(0,dp(12),0,dp(10));content.addView(note);
        Button back=smallButton("VOLTAR ÀS INTEGRAÇÕES");LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(46));bp.topMargin=dp(12);content.addView(back,bp);back.setOnClickListener(v->showServices());
        final boolean[] connected={false};
        io.execute(()->{try{JSONObject all=new JSONObject(request("GET","/api/core/connections",null));JSONArray list=all.optJSONArray("items");boolean found=false;if(list!=null)for(int i=0;i<list.length();i++){JSONObject item=list.optJSONObject(i);if(id.equals(item.optString("id"))){found=item.optBoolean("connected",false);break;}}final boolean ok=found;runOnUiThread(()->{connected[0]=ok;if(ok){connect.setText("CONECTADO · GERENCIAR CONTA");dataButton.setVisibility(View.VISIBLE);if(id.equals("google")){calendarButton.setVisibility(View.VISIBLE);meetButton.setVisibility(View.VISIBLE);}if(id.equals("whatsapp"))whatsappButton.setVisibility(View.VISIBLE);note.setText("Conta autorizada. Você pode usar as ações disponíveis abaixo.");}});}catch(Exception ignored){}});
        dataButton.setOnClickListener(v->loadServiceData(id));
        calendarButton.setOnClickListener(v->loadServiceData("calendar"));
        meetButton.setOnClickListener(v->createMeetLink());
        whatsappButton.setOnClickListener(v->showWhatsAppComposer());
        connect.setOnClickListener(v->{if(connected[0]){loadServiceData(id);return;}
            connect.setEnabled(false);connect.setText("PREPARANDO LOGIN...");
            io.execute(()->{try{
                JSONObject response=new JSONObject(request("GET","/api/core/oauth/"+id+"/authorize",null));
                String url=response.optString("authorization_url","");
                if(url.isEmpty())throw new Exception("O servidor não retornou o endereço de autorização.");
                runOnUiThread(()->{connect.setEnabled(true);connect.setText("ABRIR LOGIN SEGURO");startActivity(new Intent(Intent.ACTION_VIEW,Uri.parse(url)));});
            }catch(Exception e){runOnUiThread(()->{connect.setEnabled(true);connect.setText("ABRIR LOGIN SEGURO");toast(e.getMessage());});}});
        });
    }

    private void addQuickActions() {
        HorizontalScrollView strip = new HorizontalScrollView(this); strip.setHorizontalScrollBarEnabled(false);
        LinearLayout chips = new LinearLayout(this); chips.setGravity(Gravity.CENTER_VERTICAL); chips.setPadding(0,0,0,dp(5));
        strip.addView(chips);
        addQuickChip(chips,"CLIMA",this::showWeather);
        addQuickChip(chips,"TAREFAS",this::showTasks);
        addQuickChip(chips,"MEMÓRIA",()->{composer.setText("O que você lembra sobre mim? Consulte sua memória.");composer.setSelection(composer.length());composer.requestFocus();});
        addQuickChip(chips,"SERVIÇOS",this::showServices);
        addQuickChip(chips,"MÓDULOS",this::showModules);
        addQuickChip(chips,"SISTEMA",this::showSystem);
        LinearLayout.LayoutParams params=new LinearLayout.LayoutParams(-1,dp(43)); params.bottomMargin=dp(3);
        content.addView(strip,params);
    }

    private void addQuickChip(LinearLayout row,String label,Runnable action) {
        TextView chip=new TextView(this); chip.setText(label); chip.setTextColor(0xFF9EDBEA); chip.setTextSize(9);
        chip.setTypeface(Typeface.DEFAULT_BOLD); chip.setLetterSpacing(.08f); chip.setGravity(Gravity.CENTER);
        chip.setPadding(dp(13),0,dp(13),0); chip.setBackground(round(0xAA0B1D30,0x66508BA5,dp(18)));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(-2,dp(32)); lp.rightMargin=dp(8); row.addView(chip,lp);
        chip.setOnClickListener(v->action.run());
    }

    private void addPanelReply(String title,String body) {
        addBubble("JARVIS  /  "+title,body,false); scrollBottom();
    }

    private void showWeather() {
        addPanelReply("CLIMA","Consultando as condições atuais...");
        io.execute(()->{try{
            JSONObject data=new JSONObject(request("GET","/api/external/weather?city=Campos%20do%20Jord%C3%A3o",null));
            JSONObject current=data.optJSONObject("current");
            String place=data.optString("city","Campos do Jordão")+(data.optString("region").isEmpty()?"":" · "+data.optString("region"));
            String report="Agora em "+place+":\n"+current.optString("temperature_2m","—")+" °C · sensação de "+current.optString("apparent_temperature","—")+" °C\nUmidade: "+current.optString("relative_humidity_2m","—")+"%\nVento: "+current.optString("wind_speed_10m","—")+" km/h\nPrecipitação: "+current.optString("precipitation","—")+" mm\nFonte: Open-Meteo";
            runOnUiThread(()->addPanelReply("CLIMA",report));
        }catch(Exception e){runOnUiThread(()->addPanelReply("CLIMA","Não consegui consultar o clima agora: "+e.getMessage()));}});
    }

    private void showTasks() {
        addPanelReply("TAREFAS","Carregando suas tarefas...");
        io.execute(()->{try{
            JSONObject data=new JSONObject(request("GET","/api/core/tasks?limit=30",null)); JSONArray items=data.optJSONArray("items");
            StringBuilder out=new StringBuilder();
            if(items==null||items.length()==0)out.append("Não há tarefas registradas.");
            else for(int i=0;i<items.length();i++){JSONObject task=items.optJSONObject(i);out.append("• ").append(task.optString("goal","Tarefa")).append(" — ").append(task.optString("status","desconhecido")).append("\n");}
            runOnUiThread(()->addPanelReply("TAREFAS",out.toString().trim()));
        }catch(Exception e){runOnUiThread(()->addPanelReply("TAREFAS","Não consegui carregar as tarefas: "+e.getMessage()));}});
    }

    private void showModules() {
        io.execute(()->{try{
            JSONObject data=new JSONObject(request("GET","/api/core/modules",null)); JSONArray items=data.optJSONArray("items"); StringBuilder out=new StringBuilder();
            if(items!=null)for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);String state=item.optString("status","indisponível");out.append("• ").append(item.optString("name")).append(" — ").append(state.equals("planned")?"aguardando integração":state).append("\n");}
            out.append("\nGmail, Google Calendar, Google Meet, Zoom, WhatsApp, pesquisa web e GitHub ainda dependem de integrações e permissões no servidor. Não vou simular acesso a e-mails ou agendas enquanto isso não estiver conectado.");
            runOnUiThread(()->addPanelReply("MÓDULOS",out.toString().trim()));
        }catch(Exception e){runOnUiThread(()->addPanelReply("MÓDULOS","Não consegui consultar os módulos: "+e.getMessage()));}});
    }

    private void showSystem() {
        io.execute(()->{try{
            JSONObject data=new JSONObject(request("GET","/api/core/system",null));
            String report="Servidor: "+data.optString("platform","—")+"\nCPU (carga 1 min): "+data.optString("cpu_load_1m","—")+"\nRAM: "+data.optString("ram_used_mb","—")+" / "+data.optString("ram_total_mb","—")+" MB\nDisco: "+data.optString("disk_used_gb","—")+" / "+data.optString("disk_total_gb","—")+" GB";
            runOnUiThread(()->addPanelReply("SISTEMA",report));
        }catch(Exception e){runOnUiThread(()->addPanelReply("SISTEMA","Não consegui consultar o sistema: "+e.getMessage()));}});
    }

    private void keepFieldVisible(EditText field, ScrollView page) {
        field.setOnFocusChangeListener((v, focused) -> {
            if (focused) page.post(() -> {
                int[] location = new int[2];
                field.getLocationInWindow(location);
                int target = Math.max(0, page.getScrollY() + field.getTop() - dp(28));
                page.smoothScrollTo(0, target);
            });
        });
    }

    private boolean sendMessageFromKey() {
        sendMessage();
        return true;
    }

    private void validateSession() {
        io.execute(() -> {
            try { request("GET","/api/core/status",null); JSONObject pref=new JSONObject(request("GET","/api/core/preferences",null)); String selected=pref.optString("theme","orbital"); runOnUiThread(()->{applyPalette(selected);showChat();}); }
            catch(Exception e){ sessionToken=""; prefs.edit().remove("session").apply(); runOnUiThread(this::showLogin); }
        });
    }

    private void register() {
        String user=username.getText().toString().trim(), pass=password.getText().toString();
        String confirm=confirmPassword.getText().toString();
        if(!pass.equals(confirm)){toast("As senhas não coincidem.");return;}
        if(pass.length()<8){toast("A senha precisa ter pelo menos 8 caracteres.");return;}
        authenticate(user,pass,"/auth/register");
    }

    private void login() {
        authenticate(username.getText().toString().trim(),password.getText().toString(),"/auth/login");
    }

    private void authenticate(String user,String pass,String route) {
        if(user.isEmpty()||pass.isEmpty()){toast("Preencha usuário e senha.");return;}
        setBusy(true);
        io.execute(() -> {
            try {
                JSONObject body=new JSONObject(); body.put("username",user); body.put("password",pass); body.put("remember",true);
                HttpURLConnection c=open(route,"POST"); write(c,body.toString()); int code=c.getResponseCode();
                String cookie=c.getHeaderField("Set-Cookie"); String response=read(c,code);
                if(code<200||code>=300) throw new Exception(errorMessage(response,"Não foi possível autenticar."));
                String token=parseSession(cookie); if(token.isEmpty()) throw new Exception("O servidor não retornou uma sessão válida.");
                sessionToken=token; prefs.edit().putString("session",token).apply();
                JSONObject pref=new JSONObject(request("GET","/api/core/preferences",null)); String selected=pref.optString("theme","orbital");
                runOnUiThread(()->{applyPalette(selected);showChat();});
            } catch(Exception e){runOnUiThread(()->{setBusy(false);toast(e.getMessage());});}
        });
    }

    private void loadHistory() {
        io.execute(() -> {
            try {
                JSONObject data=new JSONObject(request("GET","/api/core/history?session="+activeSession+"&limit=80",null));
                JSONArray items=data.optJSONArray("items");
                runOnUiThread(()->renderHistory(items));
            } catch(Exception e){runOnUiThread(()->toast("Não foi possível carregar o histórico."));}
        });
    }

    private void renderHistory(JSONArray items) {
        if(messages==null)return;
        messages.removeAllViews();
        if(items==null||items.length()==0) addBubble("JARVIS","Olá. Estou online e totalmente à sua disposição.\n\nPode falar comigo naturalmente — seja para tirar uma dúvida, organizar uma ideia ou colocar um projeto em movimento. Por onde começamos?",false);
        else for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);addBubble(item.optString("role"),item.optString("text"),"user".equals(item.optString("role")));}
        scrollBottom();
    }

    private void sendMessage() {
        if(busy)return;
        String text=composer.getText().toString().trim(); if(text.isEmpty())return;
        String service=detectServiceIntent(text);
        if(service!=null){composer.setText("");showServiceLogin(service);return;}
        composer.setText(""); addBubble("Você",text,true); scrollBottom(); setBusy(true);
        io.execute(() -> {
            try {
                JSONObject body=new JSONObject(); body.put("message",text); body.put("session",activeSession);
                JSONObject result=new JSONObject(request("POST","/api/core/chat",body));
                String answer=cleanAssistantText(result.optString("text","O núcleo não retornou uma resposta."));
                // Recarrega o histórico canônico do servidor; não depende apenas das bolhas locais.
                JSONObject saved=new JSONObject(request("GET","/api/core/history?session="+activeSession+"&limit=80",null));
                JSONArray items=saved.optJSONArray("items");
                boolean shouldSpeak=voiceEnabled && voiceAvailable;
                runOnUiThread(()->{renderHistory(items);setBusy(false);if(shouldSpeak)status.setText("◌ PREPARANDO VOZ");});
                if(shouldSpeak) synthesizeAndPlay(answer);
            } catch(Exception e){
                String detail=e.getMessage()==null?e.getClass().getSimpleName():e.getMessage();
                android.util.Log.e("JARVIS-MOBILE","Falha ao enviar mensagem",e);
                runOnUiThread(()->{addBubble("ERRO DE CONEXÃO","Não foi possível enviar: "+detail,false);setBusy(false);toast("Falha no envio: "+detail);});
            }
        });
    }

    private void showThemePicker() {
        String[] labels={"Azul orbital","Violeta","Esmeralda","Âmbar","Rubi","Oceano","Monocromático"};
        String[] ids={"orbital","violet","emerald","amber","ruby","ocean","mono"};
        int selected=0;for(int i=0;i<ids.length;i++)if(ids[i].equals(activeTheme))selected=i;
        new AlertDialog.Builder(this).setTitle("Tema e paleta de cores")
            .setSingleChoiceItems(labels,selected,(dialog,which)->{
                String choice=ids[which];dialog.dismiss();
                io.execute(()->{try{
                    JSONObject body=new JSONObject();body.put("theme",choice);
                    JSONObject saved=new JSONObject(request("PUT","/api/core/preferences",body));
                    String theme=saved.optString("theme",choice);
                    runOnUiThread(()->{applyPalette(theme);showChat();toast("Paleta salva na sua conta.");});
                }catch(Exception e){runOnUiThread(()->toast("Não foi possível salvar a paleta: "+e.getMessage()));}});
            }).setNegativeButton("Cancelar",null).show();
    }

    private void applyPalette(String theme) {
        activeTheme=theme;
        switch(theme){
            case "violet": BG=Color.rgb(16,11,27);PANEL=Color.rgb(27,20,48);CYAN=Color.rgb(196,163,255);MUTED=Color.rgb(174,157,198);WHITE=Color.rgb(244,237,255);VIOLET=Color.rgb(142,114,223);break;
            case "emerald": BG=Color.rgb(8,22,16);PANEL=Color.rgb(16,37,28);CYAN=Color.rgb(111,224,176);MUTED=Color.rgb(145,184,163);WHITE=Color.rgb(232,250,239);VIOLET=Color.rgb(88,174,139);break;
            case "amber": BG=Color.rgb(23,17,8);PANEL=Color.rgb(40,32,18);CYAN=Color.rgb(240,195,107);MUTED=Color.rgb(188,166,126);WHITE=Color.rgb(255,246,226);VIOLET=Color.rgb(197,139,85);break;
            case "ruby": BG=Color.rgb(25,10,18);PANEL=Color.rgb(43,20,32);CYAN=Color.rgb(255,130,149);MUTED=Color.rgb(190,145,158);WHITE=Color.rgb(255,235,241);VIOLET=Color.rgb(198,107,145);break;
            case "ocean": BG=Color.rgb(7,19,29);PANEL=Color.rgb(16,37,54);CYAN=Color.rgb(104,201,232);MUTED=Color.rgb(139,171,190);WHITE=Color.rgb(231,247,255);VIOLET=Color.rgb(86,143,191);break;
            case "mono": BG=Color.rgb(13,16,21);PANEL=Color.rgb(26,32,41);CYAN=Color.rgb(212,219,229);MUTED=Color.rgb(147,157,171);WHITE=Color.rgb(242,245,249);VIOLET=Color.rgb(137,149,165);break;
            default: activeTheme="orbital";BG=Color.rgb(5,12,25);PANEL=Color.rgb(12,25,43);CYAN=Color.rgb(111,224,248);MUTED=Color.rgb(145,169,189);WHITE=Color.rgb(232,246,255);VIOLET=Color.rgb(151,126,255);break;
        }
        prefs.edit().putString("theme",activeTheme).apply();
        getWindow().setStatusBarColor(BG);getWindow().setNavigationBarColor(BG);
    }

    private void loadIntegrations() {
        io.execute(() -> {
            try {
                JSONObject data=new JSONObject(request("GET","/api/core/integrations",null));
                JSONObject voice=data.optJSONObject("voice");
                boolean available=voice!=null && voice.optBoolean("available",false);
                runOnUiThread(()->{
                    voiceAvailable=available;
                    if(integrationDetail!=null)integrationDetail.setText("NÚCLEO OPERACIONAL");
                    if(voiceButton!=null){voiceButton.setText(!available?"◖?":(voiceEnabled?"◖))":"◖×"));voiceButton.setContentDescription(!available?"Voz indisponível":(voiceEnabled?"Silenciar voz":"Ativar voz"));}
                    if(status!=null && !available)status.setText("● ONLINE · VOZ PENDENTE");
                });
            } catch(Exception e){android.util.Log.w("JARVIS-MOBILE","Não foi possível consultar integrações",e);}
        });
    }

    private void synthesizeAndPlay(String text) {
        HttpURLConnection c=null;
        try {
            JSONObject body=new JSONObject();body.put("text",text);
            c=(HttpURLConnection)new URL(API+"/api/core/speech").openConnection();
            c.setRequestMethod("POST");c.setConnectTimeout(15000);c.setReadTimeout(90000);c.setDoOutput(true);
            c.setRequestProperty("Accept","audio/mpeg");c.setRequestProperty("Content-Type","application/json; charset=utf-8");
            c.setRequestProperty("Cookie","jarvis_session="+sessionToken);
            try(OutputStream out=c.getOutputStream()){out.write(body.toString().getBytes(StandardCharsets.UTF_8));}
            int code=c.getResponseCode();
            if(code<200||code>=300){String detail=read(c,code);throw new Exception(errorMessage(detail,"A voz não conseguiu gerar o áudio."));}
            File audio=File.createTempFile("jarvis-reply-",".mp3",getCacheDir());
            try(InputStream in=c.getInputStream();FileOutputStream out=new FileOutputStream(audio)){byte[] buffer=new byte[8192];int n;while((n=in.read(buffer))!=-1)out.write(buffer,0,n);}
            runOnUiThread(()->{if(voiceEnabled)playAudio(audio);else audio.delete();});
        } catch(Exception e){
            android.util.Log.e("JARVIS-MOBILE","Falha ao gerar voz",e);
            String detail=e.getMessage()==null?"serviço indisponível":e.getMessage();
            runOnUiThread(()->{if(status!=null)status.setText("● ONLINE · VOZ INDISPONÍVEL");toast("Não consegui falar esta resposta: "+detail);});
        } finally {if(c!=null)c.disconnect();}
    }

    private void playAudio(File audio) {
        stopAudio();
        try {
            mediaPlayer=new MediaPlayer();
            mediaPlayer.setDataSource(audio.getAbsolutePath());
            mediaPlayer.setOnPreparedListener(mp->{mp.start();if(status!=null)status.setText("◖ FALANDO");});
            mediaPlayer.setOnCompletionListener(mp->{stopAudio();audio.delete();if(status!=null)status.setText("● ONLINE");});
            mediaPlayer.setOnErrorListener((mp,what,extra)->{stopAudio();audio.delete();if(status!=null)status.setText("● ONLINE");return true;});
            mediaPlayer.prepareAsync();
        } catch(Exception e){stopAudio();audio.delete();android.util.Log.e("JARVIS-MOBILE","Falha ao reproduzir voz",e);}
    }

    private void stopAudio() {
        if(mediaPlayer!=null){try{if(mediaPlayer.isPlaying())mediaPlayer.stop();}catch(Exception ignored){}try{mediaPlayer.reset();mediaPlayer.release();}catch(Exception ignored){}mediaPlayer=null;}
    }

    private void logout() {
        io.execute(() -> {try{request("POST","/auth/logout",new JSONObject());}catch(Exception ignored){}
            sessionToken="";prefs.edit().remove("session").apply();runOnUiThread(this::showLogin);});
    }

    private HttpURLConnection open(String path,String method)throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL(API+path).openConnection(); c.setRequestMethod(method); c.setConnectTimeout(15000); c.setReadTimeout(30000); c.setRequestProperty("Accept","application/json");
        if(!sessionToken.isEmpty())c.setRequestProperty("Cookie","jarvis_session="+sessionToken);
        if("POST".equals(method)){c.setDoOutput(true);c.setRequestProperty("Content-Type","application/json; charset=utf-8");}
        return c;
    }
    private void write(HttpURLConnection c,String body)throws Exception{try(OutputStream out=c.getOutputStream()){out.write(body.getBytes(StandardCharsets.UTF_8));}}
    private String read(HttpURLConnection c,int code)throws Exception{
        InputStream stream=code>=400?c.getErrorStream():c.getInputStream(); if(stream==null)return "";
        try(BufferedReader br=new BufferedReader(new InputStreamReader(stream,StandardCharsets.UTF_8))){StringBuilder b=new StringBuilder();String line;while((line=br.readLine())!=null)b.append(line);return b.toString();}
        finally{c.disconnect();}
    }
    private String request(String method,String path,JSONObject body)throws Exception{
        HttpURLConnection c=open(path,method);if(body!=null)write(c,body.toString());int code=c.getResponseCode();String data=read(c,code);
        if(code<200||code>=300)throw new Exception(errorMessage(data,"Falha de comunicação ("+code+")."));return data;
    }
    private String parseSession(String cookie){if(cookie==null)return "";for(String part:cookie.split(";")){String p=part.trim();if(p.startsWith("jarvis_session="))return p.substring("jarvis_session=".length());}return "";}
    private String errorMessage(String raw,String fallback){try{return new JSONObject(raw).optString("detail",fallback);}catch(Exception e){return fallback;}}

    private void addBubble(String who,String text,boolean user){
        if(!user) text=cleanAssistantText(text);
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(13),dp(10),dp(13),dp(11));card.setBackground(round(user?Color.rgb(13,29,52):Color.rgb(7,24,39),user?Color.rgb(65,112,157):Color.rgb(45,139,157),dp(12)));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(10); if(user)cp.leftMargin=dp(34);else cp.rightMargin=dp(34);
        TextView label=new TextView(this);label.setText(user?"VOCÊ":who.toUpperCase());label.setTextColor(user?Color.rgb(180,202,231):CYAN);label.setTextSize(9);label.setLetterSpacing(.15f);card.addView(label);
        TextView body=new TextView(this);body.setText(text);body.setTextColor(WHITE);body.setTextSize(14);body.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));body.setLineSpacing(dp(3),1f);body.setPadding(0,dp(6),0,0);card.addView(body);messages.addView(card,cp);
    }
    private String cleanAssistantText(String value){
        if(value==null)return "";
        String cleaned=value;
        cleaned=cleaned.replaceAll("(?is)\\s*\\([^)]*(?:groq|gemini|elevenlabs|openrouter|provedor|modelo de ia)[^)]*\\)", "");
        cleaned=cleaned.replaceAll("(?im)^[ \t]*(?:\\*\\s*)?(?:consultei|consultando|usei|utilizei|via)\\s+(?:o\\s+)?(?:groq|gemini|elevenlabs|openrouter)[^\\n]*", "");
        cleaned=cleaned.replaceAll("(?im)[.!]\\s*(?:consultei|consultando|usei|utilizei)\\s+(?:o\\s+)?(?:groq|gemini|elevenlabs|openrouter)[^.!?]*[.!?]?", ".");
        return cleaned.replaceAll("(?m)^[ \t]*\\n", "").trim();
    }
    private void scrollBottom(){if(messageScroll!=null)messageScroll.post(()->messageScroll.fullScroll(View.FOCUS_DOWN));}
    private TextView sectionLabel(String text){TextView t=new TextView(this);t.setText(text);t.setTextColor(CYAN);t.setTextSize(9);t.setLetterSpacing(.5f);t.setPadding(dp(2),0,0,dp(7));return t;}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(Color.rgb(102,126,148));e.setTextColor(WHITE);e.setTextSize(14);e.setPadding(dp(16),dp(12),dp(16),dp(12));e.setBackground(round(Color.rgb(12,27,43),Color.rgb(38,82,108),dp(14)));e.setSelectAllOnFocus(false);return e;}
    private LinearLayout.LayoutParams fieldParams(){return new LinearLayout.LayoutParams(-1,dp(56));}
    private Button primaryButton(String text){Button b=new Button(this);b.setText(text);b.setTextColor(BG);b.setTextSize(12);b.setTypeface(Typeface.create("sans-serif",Typeface.BOLD));b.setAllCaps(false);b.setBackground(round(CYAN,CYAN,dp(16)));b.setElevation(dp(3));return b;}
    private Button smallButton(String text){Button b=new Button(this);b.setText(text);b.setTextColor(CYAN);b.setTextSize(9);b.setTypeface(Typeface.DEFAULT_BOLD);b.setAllCaps(false);b.setBackground(round(Color.rgb(12,29,45),Color.rgb(37,83,108),dp(13)));return b;}
    private Button iconButton(String glyph){Button b=new Button(this);b.setText(glyph);b.setTextColor(0xFF9BB9CC);b.setTextSize(16);b.setTypeface(Typeface.create("sans-serif",Typeface.NORMAL));b.setAllCaps(false);b.setMinWidth(0);b.setMinimumWidth(0);b.setPadding(0,0,0,dp(2));b.setBackground(round(0x44243B52,0x445A8198,dp(12)));b.setElevation(0);return b;}
    private View orbView(int size){ return new EnergyOrbView(size); }

    private final class HudBackdropView extends View {
        private final Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        private float phase = 0f;
        private final float[] dotsX = new float[34], dotsY = new float[34], dotsS = new float[34];
        HudBackdropView(){super(MainActivity.this);setClickable(false);setLayerType(View.LAYER_TYPE_HARDWARE,null);
            for(int i=0;i<dotsX.length;i++){dotsX[i]=((i*73)%101)/100f;dotsY[i]=((i*47+13)%97)/100f;dotsS[i]=1f+(i%3)*.65f;}
            ValueAnimator drift=ValueAnimator.ofFloat(0f,1f);drift.setDuration(26000);drift.setRepeatCount(ValueAnimator.INFINITE);drift.addUpdateListener(a->{phase=(float)a.getAnimatedValue();invalidate();});drift.start();
        }
        @Override protected void onDraw(Canvas c){super.onDraw(c);float w=getWidth(),h=getHeight();
            p.setShader(new android.graphics.LinearGradient(0,0,w,h,new int[]{0xFF071525,0xFF050D1B,0xFF080D20},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            p.setShader(new RadialGradient(w*.78f,h*(.18f+.08f*(float)Math.sin(phase*6.283)),Math.max(w,h)*.72f,new int[]{0x33205F8D,0x11213E75,0x00050C19},null,Shader.TileMode.CLAMP));c.drawRect(0,0,w,h,p);p.setShader(null);
            p.setColor(0x102F8EB6);p.setStrokeWidth(dp(1));
            float grid=dp(44),offset=(phase*grid*2)%grid;
            for(float x=-grid+offset;x<w+grid;x+=grid)c.drawLine(x,0,x,h,p);
            for(float y=-grid+offset;y<h+grid;y+=grid)c.drawLine(0,y,w,y,p);
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0x2257B9D7);
            float cx=w*.5f,cy=h*.47f,rad=Math.min(w,h)*.39f;
            c.drawCircle(cx,cy,rad,p);c.drawCircle(cx,cy,rad*.82f,p);
            RectF orbit=new RectF(cx-rad*1.28f,cy-rad*.54f,cx+rad*1.28f,cy+rad*.54f);
            p.setColor(0x3356C4DE);c.save();c.rotate(phase*360f,cx,cy);c.drawArc(orbit,18,112,false,p);c.drawArc(orbit,202,68,false,p);c.restore();
            p.setStyle(Paint.Style.FILL);
            for(int i=0;i<dotsX.length;i++){float x=dotsX[i]*w;float y=((dotsY[i]+phase*(.025f+(i%4)*.008f))%1f)*h;int alpha=25+(int)(24*(.5f+.5f*Math.sin(phase*12+i)));p.setColor((alpha<<24)|0x75DFFF);c.drawCircle(x,y,dp(1)*dotsS[i],p);}
            p.setStyle(Paint.Style.STROKE);p.setStrokeWidth(dp(1));p.setColor(0x2264D8EA);
            Path traces=new Path();traces.moveTo(0,h*.23f);traces.lineTo(w*.12f,h*.23f);traces.lineTo(w*.17f,h*.27f);traces.lineTo(w*.31f,h*.27f);
            traces.moveTo(w,h*.72f);traces.lineTo(w*.86f,h*.72f);traces.lineTo(w*.81f,h*.68f);traces.lineTo(w*.68f,h*.68f);c.drawPath(traces,p);
        }
    }

    private final class EnergyOrbView extends View {
        private final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        private final int nominalSize;
        private float rotation=0f, pulse=0f;
        EnergyOrbView(int size){super(MainActivity.this);nominalSize=size;setLayerType(View.LAYER_TYPE_SOFTWARE,null);
            ValueAnimator spin=ValueAnimator.ofFloat(0f,360f);spin.setDuration(12000);spin.setRepeatCount(ValueAnimator.INFINITE);spin.addUpdateListener(a->{rotation=(float)a.getAnimatedValue();invalidate();});spin.start();
            ValueAnimator breathe=ValueAnimator.ofFloat(0f,1f);breathe.setDuration(2600);breathe.setRepeatCount(ValueAnimator.INFINITE);breathe.setRepeatMode(ValueAnimator.REVERSE);breathe.setInterpolator(new AccelerateDecelerateInterpolator());breathe.addUpdateListener(a->{pulse=(float)a.getAnimatedValue();invalidate();});breathe.start();
        }
        @Override protected void onDraw(Canvas canvas){super.onDraw(canvas);float cx=getWidth()/2f,cy=getHeight()/2f,r=Math.min(getWidth(),getHeight())*.46f;
            paint.setStyle(Paint.Style.FILL);paint.setShader(new RadialGradient(cx,cy,r*1.2f,new int[]{0x6639DDFB,0x22216DB8,0x00101A33},null,Shader.TileMode.CLAMP));canvas.drawCircle(cx,cy,r*1.2f,paint);paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,r*.018f));paint.setColor(0x8878DFF8);canvas.drawCircle(cx,cy,r*.91f,paint);
            canvas.save();canvas.rotate(rotation,cx,cy);paint.setStrokeWidth(Math.max(1.5f,r*.045f));paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xDD6FE0F8);RectF ring=new RectF(cx-r*.79f,cy-r*.79f,cx+r*.79f,cy+r*.79f);canvas.drawArc(ring,205,82,false,paint);paint.setColor(0xAA9B8BFF);canvas.drawArc(ring,25,38,false,paint);paint.setStrokeWidth(Math.max(1f,r*.018f));paint.setColor(0x99A9F4FF);canvas.drawArc(ring,105,22,false,paint);canvas.restore();
            float coreR=r*(.59f+.025f*pulse);paint.setStyle(Paint.Style.FILL);paint.setShader(new RadialGradient(cx-r*.14f,cy-r*.18f,coreR*1.65f,new int[]{0xFFF1FFFF,0xFF91F1FF,0xFF218FCB,0xFF122B62},new float[]{0f,.24f,.67f,1f},Shader.TileMode.CLAMP));canvas.drawCircle(cx,cy,coreR,paint);paint.setShader(null);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,r*.018f));paint.setColor(0xCCB7F7FF);canvas.drawCircle(cx,cy,coreR,paint);
            canvas.save();
            canvas.rotate(-rotation*.22f + pulse*5f, cx, cy);
            float emblem = r*.31f;
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1.2f,r*.035f));paint.setStrokeCap(Paint.Cap.ROUND);paint.setColor(0xFFE8FDFF);
            Path iris = new Path();
            iris.moveTo(cx,cy-emblem);iris.quadTo(cx+emblem*.13f,cy-emblem*.18f,cx+emblem,cy);
            iris.quadTo(cx+emblem*.13f,cy+emblem*.18f,cx,cy+emblem);
            iris.quadTo(cx-emblem*.13f,cy+emblem*.18f,cx-emblem,cy);
            iris.quadTo(cx-emblem*.13f,cy-emblem*.18f,cx,cy-emblem);
            canvas.drawPath(iris,paint);
            paint.setStyle(Paint.Style.FILL);paint.setColor(0xFFF3FFFF);canvas.drawCircle(cx,cy,emblem*.19f,paint);
            paint.setStyle(Paint.Style.STROKE);paint.setStrokeWidth(Math.max(1f,r*.022f));paint.setColor(0xCCB8F8FF);
            canvas.drawCircle(cx,cy,emblem*.48f,paint);
            canvas.restore();
            paint.setColor(0xFF8EEBFF);canvas.drawCircle(cx+r*.83f,cy-r*.36f,r*.035f,paint);canvas.drawCircle(cx-r*.84f,cy+r*.31f,r*.025f,paint);
        }
    }
    private GradientDrawable round(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(radius);d.setStroke(dp(1),stroke);return d;}
    private GradientDrawable circle(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(color);d.setStroke(dp(1),stroke);return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private void setBusy(boolean value){busy=value;if(send!=null)send.setEnabled(!value);if(status!=null){status.setText(value?"◌ PENSANDO":"● ONLINE");status.setTextColor(value?VIOLET:Color.rgb(117,213,160));}}
    private void toast(String text){
        runOnUiThread(() -> {
            if (overlayRoot == null) return;
            if (activeNotice != null) {
                overlayRoot.removeView(activeNotice);
                activeNotice = null;
            }
            TextView notice = new TextView(this);
            notice.setText("⌁   " + text);
            notice.setTextColor(WHITE);
            notice.setTextSize(12);
            notice.setLetterSpacing(.015f);
            notice.setGravity(Gravity.CENTER_VERTICAL);
            notice.setPadding(dp(17), dp(14), dp(17), dp(14));
            notice.setMaxLines(3);
            GradientDrawable panel = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT,
                    new int[]{Color.rgb(9,28,49), Color.rgb(15,24,48), Color.rgb(25,19,52)});
            panel.setCornerRadius(dp(13));
            panel.setStroke(dp(1), Color.rgb(65,190,218));
            notice.setBackground(panel);
            notice.setElevation(dp(12));
            FrameLayout.LayoutParams params = new FrameLayout.LayoutParams(-1, -2, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
            params.setMargins(dp(16), dp(18), dp(16), 0);
            overlayRoot.addView(notice, params);
            activeNotice = notice;
            notice.setAlpha(0f);
            notice.setTranslationY(-dp(18));
            notice.animate().alpha(1f).translationY(0f).setDuration(220).start();
            notice.postDelayed(() -> {
                if (activeNotice == notice) {
                    notice.animate().alpha(0f).translationY(-dp(12)).setDuration(180)
                            .withEndAction(() -> {
                                if (notice.getParent() == overlayRoot) overlayRoot.removeView(notice);
                                if (activeNotice == notice) activeNotice = null;
                            }).start();
                }
            }, 3200);
        });
    }
    @Override public void onBackPressed(){super.onBackPressed();}
    @Override protected void onDestroy(){stopAudio();io.shutdownNow();super.onDestroy();}
}
