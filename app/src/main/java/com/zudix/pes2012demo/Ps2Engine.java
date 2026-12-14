package com.zudix.pes2012demo;

import android.content.Context;
import android.net.Uri;
import android.view.Surface;

/**
 * Contract between the PES 2011 Android shell and a future embedded PS2 engine.
 *
 * This is deliberately an interface only. It does not emulate a PS2 and does not
 * contain or distribute a BIOS or game. A real ARMSX2-backed implementation
 * will be added in a later integration step.
 */
public interface Ps2Engine {
    interface Listener {
        void onEngineReady();
        void onGameLoaded(String title);
        void onError(String message);
    }

    /** Create the native engine instance and prepare its resources. */
    void initialize(Context context, Listener listener);

    /** Attach the rendering surface owned by the Android activity. */
    void attachSurface(Surface surface);

    /** Load a BIOS file supplied by the user from their own PS2 console. */
    void loadBios(Uri biosUri);

    /** Load and start a user-selected PS2 disc image. */
    void bootIso(Uri isoUri);

    void pause();
    void resume();
    void close();
}
