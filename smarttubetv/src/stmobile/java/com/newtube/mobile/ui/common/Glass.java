package com.newtube.mobile.ui.common;

import android.app.ActivityManager;
import android.content.Context;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * SYTUBE(glass): wires a {@link GlassView} to the {@link GlassSource} it frosts, and backs the
 * Liquid glass setting with {@link AppearancePrefs} (so toggling it re-applies the browse bars
 * like the floating toggles do). Ported from MeeTube's ui.common.Glass, minus its player-button
 * and chip-style picks, which this fork does not have.
 */
public final class Glass {
    private Glass() {
    }

    /**
     * The Liquid glass setting: off, every glass is a plain frosted blur (no lens, light or grain).
     * Default on.
     */
    public static boolean isLiquid(Context context) {
        return AppearancePrefs.isLiquidGlassEnabled(context);
    }

    public static void setLiquid(Context context, boolean on) {
        AppearancePrefs.setLiquidGlassEnabled(context, on);
    }

    /** A low-RAM phone: a top bar shows its tint alone instead of a live blur (GlassView's glassTopBar). */
    public static boolean lowEnd(Context context) {
        ActivityManager manager =
                (ActivityManager) context.getSystemService(Context.ACTIVITY_SERVICE);
        return manager != null && manager.isLowRamDevice();
    }

    /** A top bar's frost tint: the page colour (black, or white in the light theme) at 70%, never washed out. */
    public static int barTint(Context context) {
        return (ContextCompat.getColor(context, R.color.mobile_color_background) & 0xFFFFFF) | 0xB3000000;
    }

    /** Wires {@code glass} to frost {@code source}; a no-op for any other view pair. */
    public static void blur(View glass, View source) {
        if (glass instanceof GlassView && source instanceof GlassSource) {
            ((GlassView) glass).setSource((GlassSource) source);
        }
    }
}
