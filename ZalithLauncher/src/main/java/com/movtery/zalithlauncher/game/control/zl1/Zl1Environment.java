package com.movtery.zalithlauncher.game.control.zl1;

import android.content.Context;
import android.util.DisplayMetrics;

/**
 * Display/environment values the ported Zalith Launcher 1 control engine needs.
 * Zalith Launcher 1 read these from its Tools/CallbackBridge/AllSettings singletons.
 */
public final class Zl1Environment {
    /** Button scale (percent). Zalith 1 layouts are stored relative to their own "scaledAt". */
    public static final float BUTTON_SCALE = 100f;
    /** Zalith 1 default for "button all caps". */
    public static final boolean BUTTON_ALL_CAPS = true;

    private static float density = 1f;
    private static int screenWidth = 1;
    private static int screenHeight = 1;

    private Zl1Environment() {}

    /** Update from the display; the overlay refines the size once it is measured. */
    public static void init(Context context) {
        DisplayMetrics metrics = context.getResources().getDisplayMetrics();
        density = metrics.density;
        if (screenWidth <= 1 || screenHeight <= 1) {
            screenWidth = Math.max(metrics.widthPixels, metrics.heightPixels);
            screenHeight = Math.min(metrics.widthPixels, metrics.heightPixels);
        }
    }

    public static void setScreenSize(int width, int height) {
        if (width > 0 && height > 0) {
            screenWidth = width;
            screenHeight = height;
        }
    }

    public static float dpToPx(float dp) {
        return dp * density;
    }

    public static float pxToDp(float px) {
        return px / density;
    }

    public static int screenWidth() {
        return screenWidth;
    }

    public static int screenHeight() {
        return screenHeight;
    }

    public static boolean isValidString(String string) {
        return string != null && !string.isEmpty();
    }
}
