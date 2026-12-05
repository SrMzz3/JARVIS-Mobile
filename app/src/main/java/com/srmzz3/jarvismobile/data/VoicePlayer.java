package com.srmzz3.jarvismobile.data;

import android.content.Context;
import android.media.MediaPlayer;
import android.util.Log;

import java.io.File;

public final class VoicePlayer {
    public interface Listener {
        void onSpeaking(boolean speaking);
        void onError(String message);
    }

    private static final String ENABLED_KEY = "voice_enabled";
    private static final String TAG = "JARVIS-MOBILE";

    private final Context context;
    private final JarvisApi api;
    private final Listener listener;
    private MediaPlayer player;
    private boolean enabled;
    private boolean available;
    private int generation;

    public VoicePlayer(Context context, JarvisApi api, Listener listener) {
        this.context = context;
        this.api = api;
        this.listener = listener;
        this.enabled = api.prefs().getBoolean(ENABLED_KEY, true);
    }

    public boolean isEnabled() { return enabled; }
    public boolean isAvailable() { return available; }
    public void setAvailable(boolean value) { available = value; }

    public void setEnabled(boolean value) {
        enabled = value;
        api.prefs().edit().putBoolean(ENABLED_KEY, value).apply();
        if (!value) stop();
    }

    public boolean canSpeak() { return enabled && available; }

    public void speak(String text) {
        final int ticket = ++generation;
        api.run(() -> api.speech(text, context.getCacheDir()), new JarvisApi.Callback<File>() {
            @Override public void ok(File audio) {
                if (ticket != generation || !enabled) { audio.delete(); return; }
                play(audio);
            }
            @Override public void fail(Exception error) {
                Log.e(TAG, "Falha ao gerar voz", error);
                listener.onError("Não consegui falar esta resposta: " + JarvisApi.describe(error));
            }
        });
    }

    public void stop() {
        generation++;
        release();
        listener.onSpeaking(false);
    }

    public void release() {
        if (player == null) return;
        try { if (player.isPlaying()) player.stop(); } catch (Exception ignored) { }
        try { player.reset(); player.release(); } catch (Exception ignored) { }
        player = null;
    }

    private void play(File audio) {
        release();
        try {
            player = new MediaPlayer();
            player.setDataSource(audio.getAbsolutePath());
            player.setOnPreparedListener(mp -> { mp.start(); listener.onSpeaking(true); });
            player.setOnCompletionListener(mp -> finish(audio));
            player.setOnErrorListener((mp, what, extra) -> { finish(audio); return true; });
            player.prepareAsync();
        } catch (Exception e) {
            Log.e(TAG, "Falha ao reproduzir voz", e);
            finish(audio);
        }
    }

    private void finish(File audio) {
        release();
        audio.delete();
        listener.onSpeaking(false);
    }
}
