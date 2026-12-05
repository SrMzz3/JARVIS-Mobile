package com.srmzz3.jarvismobile.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public final class JarvisApi {
    public static final String BASE = "https://jarvis-command-center-htlc.onrender.com";
    private static final String PREFS = "jarvis_private_session";
    private static final String SESSION_KEY = "session";

    public interface Task<T> { T run() throws Exception; }
    public interface Callback<T> { void ok(T value); void fail(Exception error); }
    public interface ConnectionListener { void onConnection(boolean online); }

    public static final class ApiException extends Exception {
        public final int code;
        public ApiException(int code, String message) { super(message); this.code = code; }
    }

    private final SharedPreferences prefs;
    private final ExecutorService io = Executors.newFixedThreadPool(3);
    private final Handler main = new Handler(Looper.getMainLooper());
    private volatile String token;
    private volatile boolean alive = true;
    private ConnectionListener listener;

    public JarvisApi(Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        token = prefs.getString(SESSION_KEY, "");
    }

    public SharedPreferences prefs() { return prefs; }
    public boolean hasSession() { return !token.isEmpty(); }
    public void setConnectionListener(ConnectionListener l) { listener = l; }

    public void clearSession() {
        token = "";
        prefs.edit().remove(SESSION_KEY).apply();
    }

    public void shutdown() {
        alive = false;
        io.shutdownNow();
    }

    public <T> void run(Task<T> task, Callback<T> callback) {
        if (!alive) return;
        io.execute(() -> {
            try {
                T value = task.run();
                main.post(() -> {
                    if (!alive) return;
                    report(true);
                    callback.ok(value);
                });
            } catch (Exception e) {
                main.post(() -> {
                    if (!alive) return;
                    report(!isNetwork(e));
                    callback.fail(e);
                });
            }
        });
    }

    private void report(boolean online) {
        if (listener != null) listener.onConnection(online);
    }

    public static boolean isNetwork(Exception e) {
        return !(e instanceof ApiException) && e instanceof IOException;
    }

    public static String describe(Exception e) {
        if (isNetwork(e)) return "Sem conexão com o núcleo. Verifique sua internet.";
        String message = e.getMessage();
        return message == null || message.isEmpty() ? e.getClass().getSimpleName() : message;
    }

    public String request(String method, String path, JSONObject body) throws Exception {
        HttpURLConnection c = open(path, method);
        if (body != null) write(c, body.toString());
        int code = c.getResponseCode();
        String data = read(c, code);
        if (code < 200 || code >= 300) throw new ApiException(code, errorMessage(data, "Falha de comunicação (" + code + ")."));
        return data;
    }

    public JSONObject json(String method, String path, JSONObject body) throws Exception {
        return new JSONObject(request(method, path, body));
    }

    public void authenticate(String user, String pass, String route) throws Exception {
        JSONObject body = new JSONObject();
        body.put("username", user);
        body.put("password", pass);
        body.put("remember", true);
        HttpURLConnection c = open(route, "POST");
        write(c, body.toString());
        int code = c.getResponseCode();
        String cookie = c.getHeaderField("Set-Cookie");
        String response = read(c, code);
        if (code < 200 || code >= 300) throw new ApiException(code, errorMessage(response, "Não foi possível autenticar."));
        String session = parseSession(cookie);
        if (session.isEmpty()) throw new ApiException(code, "O servidor não retornou uma sessão válida.");
        token = session;
        prefs.edit().putString(SESSION_KEY, session).apply();
    }

    public void logout() {
        try { request("POST", "/auth/logout", new JSONObject()); } catch (Exception ignored) { }
        clearSession();
    }

    public File speech(String text, File cacheDir) throws Exception {
        HttpURLConnection c = null;
        try {
            JSONObject body = new JSONObject();
            body.put("text", text);
            c = (HttpURLConnection) new URL(BASE + "/api/core/speech").openConnection();
            c.setRequestMethod("POST");
            c.setConnectTimeout(15000);
            c.setReadTimeout(90000);
            c.setDoOutput(true);
            c.setRequestProperty("Accept", "audio/mpeg");
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
            c.setRequestProperty("Cookie", "jarvis_session=" + token);
            write(c, body.toString());
            int code = c.getResponseCode();
            if (code < 200 || code >= 300) throw new ApiException(code, errorMessage(read(c, code), "A voz não conseguiu gerar o áudio."));
            File audio = File.createTempFile("jarvis-reply-", ".mp3", cacheDir);
            try (InputStream in = c.getInputStream(); FileOutputStream out = new FileOutputStream(audio)) {
                byte[] buffer = new byte[8192];
                int n;
                while ((n = in.read(buffer)) != -1) out.write(buffer, 0, n);
            }
            return audio;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private HttpURLConnection open(String path, String method) throws Exception {
        HttpURLConnection c = (HttpURLConnection) new URL(BASE + path).openConnection();
        c.setRequestMethod(method);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        c.setRequestProperty("Accept", "application/json");
        if (!token.isEmpty()) c.setRequestProperty("Cookie", "jarvis_session=" + token);
        if ("POST".equals(method)) {
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
        }
        return c;
    }

    private void write(HttpURLConnection c, String body) throws Exception {
        try (OutputStream out = c.getOutputStream()) { out.write(body.getBytes(StandardCharsets.UTF_8)); }
    }

    private String read(HttpURLConnection c, int code) throws Exception {
        InputStream stream = code >= 400 ? c.getErrorStream() : c.getInputStream();
        if (stream == null) return "";
        try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
            StringBuilder b = new StringBuilder();
            String line;
            while ((line = br.readLine()) != null) b.append(line);
            return b.toString();
        } finally {
            c.disconnect();
        }
    }

    private static String parseSession(String cookie) {
        if (cookie == null) return "";
        for (String part : cookie.split(";")) {
            String p = part.trim();
            if (p.startsWith("jarvis_session=")) return p.substring("jarvis_session=".length());
        }
        return "";
    }

    private static String errorMessage(String raw, String fallback) {
        try { return new JSONObject(raw).optString("detail", fallback); } catch (Exception e) { return fallback; }
    }
}
