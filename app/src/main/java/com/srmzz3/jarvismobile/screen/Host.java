package com.srmzz3.jarvismobile.screen;

import android.content.Context;

import com.srmzz3.jarvismobile.data.JarvisApi;
import com.srmzz3.jarvismobile.data.VoicePlayer;

public interface Host {
    Context context();
    JarvisApi api();
    VoicePlayer voice();
    boolean isOnline();
    String activeSession();
    void toast(String message);
    void alert(String message);
    void select(Tab tab);
    void openConversation(String sessionId);
    void openService(String id);
    void onAuthenticated();
    void logout();
}
