package com.srmzz3.jarvismobile;

import android.app.Activity;
import android.os.Bundle;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;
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
    private static final int BG = Color.rgb(7,17,31), PANEL = Color.rgb(13,27,43), CYAN = Color.rgb(111,224,248), MUTED = Color.rgb(145,169,189), WHITE = Color.rgb(232,246,255);
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private SharedPreferences prefs;
    private String sessionToken = "";
    private LinearLayout root, content, messages;
    private ScrollView messageScroll;
    private TextView status;
    private EditText username, password, composer;
    private Button send;
    private boolean busy = false;
    private boolean registrationMode = false;
    private EditText confirmPassword;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        getWindow().setStatusBarColor(BG);
        getWindow().setNavigationBarColor(BG);
        prefs = getSharedPreferences("jarvis_private_session", MODE_PRIVATE);
        sessionToken = prefs.getString("session", "");
        if (sessionToken.isEmpty()) showLogin(); else validateSession();
    }

    private void base(String title, String subtitle) {
        root = new LinearLayout(this); root.setOrientation(LinearLayout.VERTICAL); root.setBackgroundColor(BG);
        LinearLayout header = new LinearLayout(this); header.setGravity(Gravity.CENTER_VERTICAL); header.setPadding(dp(20),dp(13),dp(18),dp(13)); header.setBackgroundColor(Color.rgb(8,20,36));
        LinearLayout identity = new LinearLayout(this); identity.setOrientation(LinearLayout.VERTICAL);
        TextView brand = new TextView(this); brand.setText(title); brand.setTextColor(CYAN); brand.setTextSize(17); brand.setLetterSpacing(.22f); brand.setTypeface(Typeface.create("sans-serif-medium",Typeface.BOLD));
        TextView sub = new TextView(this); sub.setText(subtitle); sub.setTextColor(MUTED); sub.setTextSize(9); sub.setLetterSpacing(1.4f);
        identity.addView(brand); identity.addView(sub); header.addView(identity,new LinearLayout.LayoutParams(0,-2,1));
        status = new TextView(this); status.setText("● CONECTANDO"); status.setTextColor(MUTED); status.setTextSize(9); header.addView(status);
        root.addView(header); View line = new View(this); line.setBackgroundColor(Color.rgb(28,68,91)); root.addView(line,new LinearLayout.LayoutParams(-1,dp(1)));
        content = new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL); content.setPadding(dp(18),dp(20),dp(18),dp(16)); root.addView(content,new LinearLayout.LayoutParams(-1,0,1));
        setContentView(root);
    }

    private void showLogin() {
        base("J A R V I S", "ACESSO AO NÚCLEO");
        status.setText("● LOGIN"); status.setTextColor(CYAN);
        content.setGravity(Gravity.CENTER);
        TextView orb = new TextView(this); orb.setText("J"); orb.setTextColor(CYAN); orb.setTextSize(30); orb.setGravity(Gravity.CENTER); orb.setTypeface(Typeface.DEFAULT_BOLD); orb.setBackground(circle(Color.rgb(15,46,68),CYAN)); LinearLayout.LayoutParams op=new LinearLayout.LayoutParams(dp(76),dp(76)); op.bottomMargin=dp(22); content.addView(orb,op);
        TextView heading = new TextView(this); heading.setText("Bem-vindo de volta."); heading.setTextColor(WHITE); heading.setTextSize(23); heading.setTypeface(Typeface.DEFAULT_BOLD); content.addView(heading);
        TextView hint = new TextView(this); hint.setText("Entre com sua conta do JARVIS para continuar."); hint.setTextColor(MUTED); hint.setTextSize(12); hint.setPadding(0,dp(8),0,dp(22)); content.addView(hint);
        username = field("Usuário"); content.addView(username,fieldParams());
        password = field("Senha"); password.setInputType(129); LinearLayout.LayoutParams pp=fieldParams(); pp.topMargin=dp(11); content.addView(password,pp);
        if (registrationMode) {
            confirmPassword = field("Confirmar senha"); confirmPassword.setInputType(129);
            LinearLayout.LayoutParams cp=fieldParams(); cp.topMargin=dp(11); content.addView(confirmPassword,cp);
        }
        Button login = primaryButton(registrationMode ? "CRIAR CONTA" : "ENTRAR"); LinearLayout.LayoutParams bp=new LinearLayout.LayoutParams(-1,dp(50)); bp.topMargin=dp(18); content.addView(login,bp);
        Button switchMode = smallButton(registrationMode ? "JÁ TENHO UMA CONTA · ENTRAR" : "NÃO TENHO CONTA · CADASTRAR");
        LinearLayout.LayoutParams smp=new LinearLayout.LayoutParams(-1,dp(44)); smp.topMargin=dp(8); content.addView(switchMode,smp);
        TextView foot = new TextView(this); foot.setText("Sua conta é a mesma do JARVIS online."); foot.setTextColor(Color.rgb(100,126,148)); foot.setTextSize(10); foot.setGravity(Gravity.CENTER); LinearLayout.LayoutParams fp=new LinearLayout.LayoutParams(-1,-2); fp.topMargin=dp(14); content.addView(foot,fp);
        login.setOnClickListener(v -> { if (registrationMode) register(); else login(); });
        switchMode.setOnClickListener(v -> { registrationMode = !registrationMode; showLogin(); });
    }

    private void showChat() {
        base("J A R V I S", "COMMAND CENTER");
        LinearLayout bar = new LinearLayout(this); bar.setGravity(Gravity.CENTER_VERTICAL); bar.setPadding(0,0,0,dp(12));
        TextView welcome = new TextView(this); welcome.setText("NÚCLEO DE CONVERSA"); welcome.setTextColor(CYAN); welcome.setTextSize(9); welcome.setLetterSpacing(1.5f); bar.addView(welcome,new LinearLayout.LayoutParams(0,-2,1));
        Button logout = smallButton("SAIR"); bar.addView(logout); logout.setOnClickListener(v -> logout());
        content.addView(bar);
        messageScroll = new ScrollView(this); messageScroll.setFillViewport(true); messages = new LinearLayout(this); messages.setOrientation(LinearLayout.VERTICAL); messages.setPadding(0,dp(8),0,dp(12)); messageScroll.addView(messages); content.addView(messageScroll,new LinearLayout.LayoutParams(-1,0,1));
        LinearLayout compose = new LinearLayout(this); compose.setGravity(Gravity.CENTER_VERTICAL); compose.setPadding(dp(10),dp(7),dp(7),dp(7)); compose.setBackground(round(Color.rgb(10,22,36),Color.rgb(34,82,108),dp(12)));
        composer = new EditText(this); composer.setHint("Escreva uma mensagem..."); composer.setHintTextColor(Color.rgb(102,126,148)); composer.setTextColor(WHITE); composer.setTextSize(14); composer.setMinLines(1); composer.setMaxLines(4); composer.setBackgroundColor(Color.TRANSPARENT); composer.setPadding(dp(5),dp(6),dp(5),dp(6)); compose.addView(composer,new LinearLayout.LayoutParams(0,-2,1));
        send = primaryButton("↑"); send.setTextSize(20); compose.addView(send,new LinearLayout.LayoutParams(dp(46),dp(44))); content.addView(compose,new LinearLayout.LayoutParams(-1,-2));
        send.setOnClickListener(v -> sendMessage());
        composer.setOnEditorActionListener((v,action,event)->{sendMessage();return true;});
        status.setText("● CONECTADO"); status.setTextColor(Color.rgb(117,213,160));
        loadHistory();
    }

    private void validateSession() {
        io.execute(() -> {
            try { request("GET","/api/core/status",null); runOnUiThread(this::showChat); }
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
                runOnUiThread(this::showChat);
            } catch(Exception e){runOnUiThread(()->{setBusy(false);toast(e.getMessage());});}
        });
    }

    private void loadHistory() {
        io.execute(() -> {
            try {
                JSONObject data=new JSONObject(request("GET","/api/core/history?session=main&limit=80",null));
                JSONArray items=data.optJSONArray("items");
                runOnUiThread(()->{
                    messages.removeAllViews();
                    if(items==null||items.length()==0) addBubble("JARVIS","Conexão estabelecida. Como posso ajudar?",false);
                    else for(int i=0;i<items.length();i++){JSONObject item=items.optJSONObject(i);addBubble(item.optString("role"),item.optString("text"),"user".equals(item.optString("role")));}
                    scrollBottom();
                });
            } catch(Exception e){runOnUiThread(()->toast("Não foi possível carregar o histórico."));}
        });
    }

    private void sendMessage() {
        if(busy)return;
        String text=composer.getText().toString().trim(); if(text.isEmpty())return;
        composer.setText(""); addBubble("Você",text,true); scrollBottom(); setBusy(true);
        io.execute(() -> {
            try {
                JSONObject body=new JSONObject(); body.put("message",text); body.put("session","main");
                JSONObject result=new JSONObject(request("POST","/api/core/chat",body));
                String answer=result.optString("text","O núcleo não retornou uma resposta.");
                runOnUiThread(()->{addBubble("JARVIS",answer,false);scrollBottom();setBusy(false);});
            } catch(Exception e){runOnUiThread(()->{addBubble("SISTEMA","Não consegui falar com o núcleo. Verifique a conexão e tente novamente.",false);setBusy(false);});}
        });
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
        LinearLayout card=new LinearLayout(this);card.setOrientation(LinearLayout.VERTICAL);card.setPadding(dp(13),dp(10),dp(13),dp(11));card.setBackground(round(user?Color.rgb(22,35,57):PANEL,user?Color.rgb(60,92,128):Color.rgb(33,69,91),dp(12)));
        LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(-1,-2);cp.bottomMargin=dp(10); if(user)cp.leftMargin=dp(34);else cp.rightMargin=dp(34);
        TextView label=new TextView(this);label.setText(user?"VOCÊ":who.toUpperCase());label.setTextColor(user?Color.rgb(180,202,231):CYAN);label.setTextSize(9);label.setLetterSpacing(1.1f);card.addView(label);
        TextView body=new TextView(this);body.setText(text);body.setTextColor(WHITE);body.setTextSize(14);body.setLineSpacing(dp(3),1f);body.setPadding(0,dp(6),0,0);card.addView(body);messages.addView(card,cp);
    }
    private void scrollBottom(){if(messageScroll!=null)messageScroll.post(()->messageScroll.fullScroll(View.FOCUS_DOWN));}
    private EditText field(String hint){EditText e=new EditText(this);e.setSingleLine(true);e.setHint(hint);e.setHintTextColor(Color.rgb(102,126,148));e.setTextColor(WHITE);e.setTextSize(14);e.setPadding(dp(14),dp(12),dp(14),dp(12));e.setBackground(round(PANEL,Color.rgb(38,82,108),dp(10)));return e;}
    private LinearLayout.LayoutParams fieldParams(){return new LinearLayout.LayoutParams(-1,dp(52));}
    private Button primaryButton(String text){Button b=new Button(this);b.setText(text);b.setTextColor(BG);b.setTextSize(12);b.setTypeface(Typeface.DEFAULT_BOLD);b.setAllCaps(false);b.setBackground(round(CYAN,CYAN,dp(10)));return b;}
    private Button smallButton(String text){Button b=new Button(this);b.setText(text);b.setTextColor(CYAN);b.setTextSize(9);b.setAllCaps(false);b.setBackground(round(Color.rgb(12,29,45),Color.rgb(37,83,108),dp(8)));return b;}
    private GradientDrawable round(int color,int stroke,int radius){GradientDrawable d=new GradientDrawable();d.setColor(color);d.setCornerRadius(dp(radius));d.setStroke(dp(1),stroke);return d;}
    private GradientDrawable circle(int color,int stroke){GradientDrawable d=new GradientDrawable();d.setShape(GradientDrawable.OVAL);d.setColor(color);d.setStroke(dp(1),stroke);return d;}
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
    private void setBusy(boolean value){busy=value;if(send!=null)send.setEnabled(!value);if(status!=null)status.setText(value?"● PROCESSANDO":"● CONECTADO");}
    private void toast(String text){Toast.makeText(this,text,Toast.LENGTH_LONG).show();}
    @Override public void onBackPressed(){super.onBackPressed();}
    @Override protected void onDestroy(){io.shutdownNow();super.onDestroy();}
}
