package com.srmzz3.jarvismobile.screen;

import android.content.Context;
import android.view.View;

public abstract class Screen {
    protected final Host host;
    protected final Context ctx;

    protected Screen(Host host) {
        this.host = host;
        this.ctx = host.context();
    }

    public abstract View view();
    public void onShow() { }
    public void onConnection(boolean online) { }
}
