package com.newtube.mobile.ui.common;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Resources;
import android.content.res.TypedValue;
import android.graphics.Typeface;
import android.os.Build;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.TextPaint;
import android.text.style.MetricAffectingSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.res.ResourcesCompat;

import com.liskovsoft.smartyoutubetv2.tv.R;

import java.util.Arrays;

/**
 * SyTube liquid glass (from SAMPLE-TEMA MeeTube AppFont): the picked bundled font for every
 * screen's text, applied as a theme overlay by {@link Loader#applyTo}. The sample's custom
 * font-file picker and emoji-font overlay are not ported.
 */
public final class AppFont {
    public static final String SYSTEM = "system";

    /** The fonts that come with the app: each one's saved id, name and theme overlay. */
    public static final String[] IDS = {"google_sans", "minecraft", "vazirmatn", "atkinson", "fraunces",
            "geist_mono", "manrope", "nunito", "opendyslexic", "outfit", "plus_jakarta_sans", "urbanist"};
    public static final String[] NAMES = {"Google Sans", "Minecraft", "Vazirmatn", "Atkinson Hyperlegible", "Fraunces",
            "Geist Mono", "Manrope", "Nunito", "OpenDyslexic", "Outfit", "Plus Jakarta Sans", "Urbanist"};
    private static final int[] FONTS = {R.font.app_google_sans, R.font.app_minecraft, R.font.app_vazirmatn, R.font.app_atkinson,
            R.font.app_fraunces, R.font.app_geist_mono, R.font.app_manrope, R.font.app_nunito,
            R.font.app_opendyslexic, R.font.app_outfit, R.font.app_plus_jakarta_sans, R.font.app_urbanist};
    private static final int[] OVERLAYS = {R.style.ThemeOverlay_MeeTube_Font_GoogleSans,
            R.style.ThemeOverlay_MeeTube_Font_Minecraft, R.style.ThemeOverlay_MeeTube_Font_Vazirmatn,
            R.style.ThemeOverlay_MeeTube_Font_Atkinson,
            R.style.ThemeOverlay_MeeTube_Font_Fraunces,
            R.style.ThemeOverlay_MeeTube_Font_GeistMono,
            R.style.ThemeOverlay_MeeTube_Font_Manrope,
            R.style.ThemeOverlay_MeeTube_Font_Nunito,
            R.style.ThemeOverlay_MeeTube_Font_OpenDyslexic,
            R.style.ThemeOverlay_MeeTube_Font_Outfit,
            R.style.ThemeOverlay_MeeTube_Font_PlusJakartaSans,
            R.style.ThemeOverlay_MeeTube_Font_Urbanist};

    private static final String PREFS = "meetube_font";

    private AppFont() {
    }

    public static boolean isSupported() {
        return Build.VERSION.SDK_INT >= 26;
    }

    public static String current(Context context) {
        String font = prefs(context).getString("font", SYSTEM);
        return Arrays.asList(IDS).contains(font) ? font : SYSTEM;
    }

    public static void set(Context context, String font) {
        prefs(context).edit().putString("font", font).apply();
    }

    /** {@code name} written in {@code font} itself, for the font picker; loaded when first drawn. */
    public static CharSequence preview(Context context, String font, CharSequence name) {
        int bundled = Arrays.asList(IDS).indexOf(font);
        SpannableString text = new SpannableString(name);
        text.setSpan(new MetricAffectingSpan() {
            @Nullable private Typeface mFont;

            @Override
            public void updateMeasureState(@NonNull TextPaint paint) {
                if (mFont == null) {
                    try {
                        mFont = bundled >= 0 ? ResourcesCompat.getFont(context, FONTS[bundled]) : null;
                    } catch (Resources.NotFoundException ignored) {
                        // the system's, below
                    }
                    if (mFont == null) {
                        mFont = Typeface.create("sans-serif", Typeface.NORMAL);
                    }
                }
                paint.setTypeface(mFont);
            }

            @Override
            public void updateDrawState(@NonNull TextPaint paint) {
                updateMeasureState(paint);
            }
        }, 0, text.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        return text;
    }

    static void applyTo(Context context, Resources.Theme theme) {
        if (!isSupported()) {
            return;
        }
        int bundled = Arrays.asList(IDS).indexOf(current(context));
        if (bundled >= 0) {
            theme.applyStyle(OVERLAYS[bundled], true);
        }
    }

    public static Typeface regular(Context context) {
        return resolve(context, R.attr.appFontRegular, "sans-serif");
    }

    public static Typeface medium(Context context) {
        return resolve(context, R.attr.appFontMedium, "sans-serif-medium");
    }

    public static Typeface bold(Context context) {
        return Typeface.create(regular(context), Typeface.BOLD);
    }

    private static Typeface resolve(Context context, int attr, String system) {
        TypedValue value = new TypedValue();
        if (isSupported() && context.getTheme().resolveAttribute(attr, value, true)) {
            if (value.resourceId != 0) {
                try {
                    Typeface font = ResourcesCompat.getFont(context, value.resourceId);
                    if (font != null) {
                        return font;
                    }
                } catch (Resources.NotFoundException ignored) {
                    // fall through to the system family
                }
            } else if (value.string != null) {
                system = value.string.toString();
            }
        }
        return Typeface.create(system, Typeface.NORMAL);
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
