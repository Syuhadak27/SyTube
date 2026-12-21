package com.newtube.mobile.ui.settings;

import android.content.Context;

import androidx.annotation.NonNull;

import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.liskovsoft.mediaserviceinterfaces.data.MediaGroup;
import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.BrowsePresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs.menu.providers.ContextMenuManager;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.dialogs.menu.providers.ContextMenuProvider;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.service.SidebarService;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.settings.BackupSettingsPresenter;
import com.liskovsoft.smartyoutubetv2.common.app.presenters.settings.LanguageSettingsPresenter;
import com.liskovsoft.smartyoutubetv2.common.misc.BackupAndRestoreManager;
import com.liskovsoft.smartyoutubetv2.common.misc.MediaServiceManager;
import com.liskovsoft.smartyoutubetv2.common.misc.VideoDownloads;
import com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData;
import com.liskovsoft.smartyoutubetv2.common.prefs.MainUIData;
import com.liskovsoft.smartyoutubetv2.common.prefs.SearchData;
import com.liskovsoft.smartyoutubetv2.common.utils.ClickbaitRemover;
import com.liskovsoft.smartyoutubetv2.tv.R;
import com.liskovsoft.youtubeapi.service.internal.MediaServiceData;
import com.newtube.mobile.CardMenuMigration;
import com.newtube.mobile.ui.common.AppearancePrefs;
import com.newtube.mobile.ui.common.MobileSnackbar;
import com.newtube.mobile.ui.common.ThemeMode;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The app-side pages of the phone Settings: General, Feeds (tabs, hidden videos, the video menu),
 * History and privacy, Backup. Every row here was checked against what the phone actually reads
 * (the 2026-10 audit); rows that only ever did something on a TV are not offered (their stored
 * values are left alone).
 */
final class AppPages {
    private AppPages() {
    }

    // ---------------------------------------------------------------------------------------------
    // Appearance
    // ---------------------------------------------------------------------------------------------

    static SettingsPages.Page appearance(Context context) {
        List<SettingsRow> rows = new ArrayList<>();

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_nav_header)));
        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_floating_header),
                context.getString(R.string.mobile_settings_floating_header_summary),
                () -> AppearancePrefs.isFloatingHeaderEnabled(context),
                enabled -> AppearancePrefs.setFloatingHeaderEnabled(context, enabled)));
        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_floating_bottom_nav),
                context.getString(R.string.mobile_settings_floating_bottom_nav_summary),
                () -> AppearancePrefs.isFloatingBottomBarEnabled(context),
                enabled -> AppearancePrefs.setFloatingBottomBarEnabled(context, enabled)));
        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_floating_nav_note)));

        rows.add(SettingsRow.divider());
        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_theme_header)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_theme))
                .option(context.getString(R.string.mobile_theme_system), ThemeMode.SYSTEM)
                .option(context.getString(R.string.mobile_theme_light), ThemeMode.LIGHT)
                .option(context.getString(R.string.mobile_theme_dark), ThemeMode.DARK)
                .bind(ThemeMode::get, mode -> ThemeMode.set(context, mode)));
        // SyTube liquid glass (from SAMPLE-TEMA MeeTube): off, every glass surface is a plain
        // frosted blur (no lens, light or grain). Applies as surfaces redraw/reopen.
        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_liquid_glass),
                context.getString(R.string.mobile_settings_liquid_glass_summary),
                () -> com.newtube.mobile.ui.common.Glass.isLiquid(context),
                enabled -> com.newtube.mobile.ui.common.Glass.setLiquid(context, enabled)));
        // SyTube liquid glass (from SAMPLE-TEMA MeeTube): sheet style, battery saver, loader,
        // accent, font, OG mode, card style and launch animation picks.
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_sheet_style))
                .option(context.getString(R.string.mobile_settings_sheet_glass),
                        context.getString(R.string.mobile_settings_sheet_glass_desc),
                        com.newtube.mobile.ui.common.SheetGlass.STYLE_GLASS)
                .option(context.getString(R.string.mobile_settings_sheet_amoled),
                        context.getString(R.string.mobile_settings_sheet_amoled_desc),
                        com.newtube.mobile.ui.common.SheetGlass.STYLE_AMOLED)
                .option(context.getString(R.string.mobile_settings_sheet_mist),
                        context.getString(R.string.mobile_settings_sheet_mist_desc),
                        com.newtube.mobile.ui.common.SheetGlass.STYLE_MIST)
                .bind(() -> com.newtube.mobile.ui.common.SheetGlass.style(context),
                        style -> com.newtube.mobile.ui.common.SheetGlass.setStyle(context, style)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_battery_when))
                .option(context.getString(R.string.mobile_settings_battery_light),
                        context.getString(R.string.mobile_settings_battery_light_desc),
                        com.newtube.mobile.ui.common.BatterySaver.LIGHT)
                .option(context.getString(R.string.mobile_settings_battery_keep),
                        context.getString(R.string.mobile_settings_battery_keep_desc),
                        com.newtube.mobile.ui.common.BatterySaver.KEEP)
                .bind(() -> com.newtube.mobile.ui.common.BatterySaver.mode(context),
                        mode -> com.newtube.mobile.ui.common.BatterySaver.setMode(context, mode)));
        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_battery_manual),
                context.getString(R.string.mobile_settings_battery_manual_summary),
                () -> com.newtube.mobile.ui.common.BatterySaver.isManual(context),
                enabled -> com.newtube.mobile.ui.common.BatterySaver.setManual(context, enabled)));
        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_battery_note)));
        rows.add(SettingsRow.<String>choice(context.getString(R.string.mobile_settings_loader))
                .option(context.getString(R.string.mobile_loader_neon), com.newtube.mobile.ui.common.Loader.NEON)
                .option(context.getString(R.string.mobile_loader_frosted), com.newtube.mobile.ui.common.Loader.FROSTED)
                .option(context.getString(R.string.mobile_loader_cookie), com.newtube.mobile.ui.common.Loader.COOKIE)
                .option(context.getString(R.string.mobile_loader_frosted_cookie), com.newtube.mobile.ui.common.Loader.FROSTED_COOKIE)
                .option(context.getString(R.string.mobile_loader_liquid_ring), com.newtube.mobile.ui.common.Loader.LIQUID_RING)
                .option(context.getString(R.string.mobile_loader_glass_orb), com.newtube.mobile.ui.common.Loader.GLASS_ORB)
                .option(context.getString(R.string.mobile_loader_morphing_blob), com.newtube.mobile.ui.common.Loader.MORPHING_BLOB)
                .option(context.getString(R.string.mobile_loader_glass_orbit), com.newtube.mobile.ui.common.Loader.GLASS_ORBIT)
                .bind(() -> com.newtube.mobile.ui.common.Loader.current(context),
                        loader -> com.newtube.mobile.ui.common.Loader.set(context, loader)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_accent))
                .option(context.getString(R.string.mobile_accent_ember), 0)
                .option(context.getString(R.string.mobile_accent_sakura), 1)
                .option(context.getString(R.string.mobile_accent_sunset), 2)
                .option(context.getString(R.string.mobile_accent_honey), 3)
                .option(context.getString(R.string.mobile_accent_jade), 4)
                .option(context.getString(R.string.mobile_accent_ocean), 5)
                .option(context.getString(R.string.mobile_accent_amethyst), 6)
                .option(context.getString(R.string.mobile_accent_pearl), 7)
                .option(context.getString(R.string.mobile_accent_custom), com.newtube.mobile.ui.common.Accent.CUSTOM)
                .bind(() -> com.newtube.mobile.ui.common.Accent.index(context),
                        index -> {
                            if (index == com.newtube.mobile.ui.common.Accent.CUSTOM) {
                                ColorPickerSheet.show(context,
                                        com.newtube.mobile.ui.common.Accent.custom(context),
                                        color -> com.newtube.mobile.ui.common.Accent.setCustom(context, color));
                            } else {
                                com.newtube.mobile.ui.common.Accent.set(context, index);
                            }
                        }));
        if (com.newtube.mobile.ui.common.AppFont.isSupported()) {
            SettingsRow.Choice<String> fonts = SettingsRow.<String>choice(context.getString(R.string.mobile_settings_font))
                    .option(com.newtube.mobile.ui.common.AppFont.preview(context,
                            com.newtube.mobile.ui.common.AppFont.SYSTEM,
                            context.getString(R.string.mobile_theme_system)),
                            com.newtube.mobile.ui.common.AppFont.SYSTEM);
            for (int i = 0; i < com.newtube.mobile.ui.common.AppFont.IDS.length; i++) {
                fonts.option(com.newtube.mobile.ui.common.AppFont.preview(context,
                        com.newtube.mobile.ui.common.AppFont.IDS[i],
                        com.newtube.mobile.ui.common.AppFont.NAMES[i]),
                        com.newtube.mobile.ui.common.AppFont.IDS[i]);
            }
            fonts.option(com.newtube.mobile.ui.common.AppFont.preview(context,
                    com.newtube.mobile.ui.common.AppFont.CUSTOM,
                    context.getString(R.string.mobile_settings_font_file)),
                    com.newtube.mobile.ui.common.AppFont.CUSTOM);
            rows.add(fonts.bind(() -> com.newtube.mobile.ui.common.AppFont.current(context),
                    font -> com.newtube.mobile.ui.common.AppFont.set(context, font)).needsRestart());
        }
        if (com.newtube.mobile.ui.common.AppFont.isEmojiSupported()) {
            String emojiName = com.newtube.mobile.ui.common.AppFont.emojiName(context);
            rows.add(SettingsRow.<String>choice(context.getString(R.string.mobile_settings_emoji))
                    .option(context.getString(R.string.mobile_theme_system), com.newtube.mobile.ui.common.AppFont.SYSTEM)
                    .option(context.getString(R.string.mobile_settings_emoji_file),
                            emojiName != null ? emojiName : context.getString(R.string.mobile_settings_emoji_file_hint),
                            com.newtube.mobile.ui.common.AppFont.EMOJI_FILE)
                    .bind(() -> com.newtube.mobile.ui.common.AppFont.currentEmoji(context),
                            emoji -> com.newtube.mobile.ui.common.AppFont.setEmoji(context, emoji))
                    .needsRestart());
        }
        // SyTube liquid glass (from SAMPLE-TEMA MeeTube AppIcon): the launcher icon pick.
        rows.add(SettingsRow.<String>choice(context.getString(R.string.mobile_settings_app_icon))
                .option(context.getString(R.string.mobile_app_icon_default), com.newtube.mobile.ui.common.AppIcon.DEFAULT)
                .option(context.getString(R.string.mobile_app_icon_classic), com.newtube.mobile.ui.common.AppIcon.CLASSIC)
                .option(context.getString(R.string.mobile_app_icon_fantasy), com.newtube.mobile.ui.common.AppIcon.FANTASY)
                .option(context.getString(R.string.mobile_app_icon_glass_heart), com.newtube.mobile.ui.common.AppIcon.GLASS_HEART)
                .option(context.getString(R.string.mobile_app_icon_ruby), com.newtube.mobile.ui.common.AppIcon.RUBY)
                .option(context.getString(R.string.mobile_app_icon_play), com.newtube.mobile.ui.common.AppIcon.PLAY)
                .option(context.getString(R.string.mobile_app_icon_play_dark), com.newtube.mobile.ui.common.AppIcon.PLAY_DARK)
                .option(context.getString(R.string.mobile_app_icon_blaze), com.newtube.mobile.ui.common.AppIcon.BLAZE)
                .option(context.getString(R.string.mobile_app_icon_red_crt), com.newtube.mobile.ui.common.AppIcon.RED_CRT)
                .option(context.getString(R.string.mobile_app_icon_chrome), com.newtube.mobile.ui.common.AppIcon.CHROME)
                .option(context.getString(R.string.mobile_app_icon_pixel_play), com.newtube.mobile.ui.common.AppIcon.PIXEL_PLAY)
                .option(context.getString(R.string.mobile_app_icon_starry_night), com.newtube.mobile.ui.common.AppIcon.STARRY_NIGHT)
                .option(context.getString(R.string.mobile_app_icon_gta_vi), com.newtube.mobile.ui.common.AppIcon.VICE_CITY)
                .bind(() -> com.newtube.mobile.ui.common.AppIcon.current(context),
                        icon -> com.newtube.mobile.ui.common.AppIcon.set(context, icon)));
        if (com.newtube.mobile.ui.common.AppIcon.hasBackground(context)) {
            rows.add(SettingsRow.<String>choice(context.getString(R.string.mobile_settings_icon_background))
                    .option(context.getString(R.string.mobile_icon_background_black), com.newtube.mobile.ui.common.AppIcon.BACKGROUNDS[0])
                    .option(context.getString(R.string.mobile_icon_background_white), com.newtube.mobile.ui.common.AppIcon.BACKGROUNDS[1])
                    .option(context.getString(R.string.mobile_icon_background_red), com.newtube.mobile.ui.common.AppIcon.BACKGROUNDS[2])
                    .option(context.getString(R.string.mobile_icon_background_glass), com.newtube.mobile.ui.common.AppIcon.BACKGROUNDS[3])
                    .bind(() -> com.newtube.mobile.ui.common.AppIcon.background(context),
                            bg -> com.newtube.mobile.ui.common.AppIcon.setBackground(context, bg)));
        }
        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_youtube_mode),
                context.getString(R.string.mobile_settings_youtube_mode_summary),
                () -> com.newtube.mobile.ui.common.YouTubeMode.isOn(context),
                on -> com.newtube.mobile.ui.common.YouTubeMode.setOn(context, on)).needsRestart());
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_card_style))
                .option(context.getString(R.string.mobile_card_style_plain),
                        context.getString(R.string.mobile_card_style_plain_desc), com.newtube.mobile.ui.common.AccentCard.PLAIN)
                .option(context.getString(R.string.mobile_card_style_minimal),
                        context.getString(R.string.mobile_card_style_minimal_desc), com.newtube.mobile.ui.common.AccentCard.MINIMAL)
                .option(context.getString(R.string.mobile_card_style_ember),
                        context.getString(R.string.mobile_card_style_ember_desc), com.newtube.mobile.ui.common.AccentCard.CORNER_EMBER)
                .option(context.getString(R.string.mobile_card_style_frosted),
                        context.getString(R.string.mobile_card_style_frosted_desc), com.newtube.mobile.ui.common.AccentCard.FROSTED_GLASS)
                .option(context.getString(R.string.mobile_card_style_mist),
                        context.getString(R.string.mobile_card_style_mist_desc), com.newtube.mobile.ui.common.AccentCard.ACCENT_MIST)
                .option(context.getString(R.string.mobile_card_style_rim),
                        context.getString(R.string.mobile_card_style_rim_desc), com.newtube.mobile.ui.common.AccentCard.LIT_RIM)
                .option(context.getString(R.string.mobile_card_style_dual),
                        context.getString(R.string.mobile_card_style_dual_desc), com.newtube.mobile.ui.common.AccentCard.DUAL_LIGHT)
                .bind(() -> com.newtube.mobile.ui.common.AccentCard.style(context),
                        style -> com.newtube.mobile.ui.common.AccentCard.setStyle(context, style)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_launch_animation))
                .option(context.getString(R.string.mobile_launch_glass_tile),
                        context.getString(R.string.mobile_launch_glass_tile_desc), com.newtube.mobile.ui.common.LaunchSplash.GLASS_TILE)
                .option(context.getString(R.string.mobile_launch_glass_shadow),
                        context.getString(R.string.mobile_launch_glass_shadow_desc), com.newtube.mobile.ui.common.LaunchSplash.GLASS_SHADOW)
                .option(context.getString(R.string.mobile_launch_trace),
                        context.getString(R.string.mobile_launch_trace_desc), com.newtube.mobile.ui.common.LaunchSplash.TRACE)
                .option(context.getString(R.string.mobile_launch_pill),
                        context.getString(R.string.mobile_launch_pill_desc), com.newtube.mobile.ui.common.LaunchSplash.PILL)
                .option(context.getString(R.string.mobile_launch_ripple),
                        context.getString(R.string.mobile_launch_ripple_desc), com.newtube.mobile.ui.common.LaunchSplash.RIPPLE)
                .option(context.getString(R.string.mobile_launch_off),
                        context.getString(R.string.mobile_launch_off_desc), com.newtube.mobile.ui.common.LaunchSplash.OFF)
                .bind(() -> com.newtube.mobile.ui.common.LaunchSplash.style(context),
                        style -> com.newtube.mobile.ui.common.LaunchSplash.setStyle(context, style)));

        // SyTube liquid glass (from SAMPLE-TEMA MeeTube): the bottom bar's style, size, glass,
        // lens, glow, names, hiding and stretch (discrete choices stand in for the sample's sliders).
        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_nav_style)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_nav_style))
                .option(context.getString(R.string.mobile_settings_nav_style_meetube), com.newtube.mobile.ui.common.NavStyle.MEETUBE)
                .option(context.getString(R.string.mobile_settings_nav_style_glassy), com.newtube.mobile.ui.common.NavStyle.GLASSY)
                .option(context.getString(R.string.mobile_settings_nav_style_jelly), com.newtube.mobile.ui.common.NavStyle.JELLY)
                .bind(() -> com.newtube.mobile.ui.common.NavStyle.pickedStyle(context),
                        style -> com.newtube.mobile.ui.common.NavStyle.setStyle(context, style)).needsRestart());
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_size, 80, 125, 5,
                () -> com.newtube.mobile.ui.common.NavStyle.size(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setSize(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_spacing, 0, 40, 4,
                () -> com.newtube.mobile.ui.common.NavStyle.spacing(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setSpacing(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_blur, 0, 24, 2,
                () -> com.newtube.mobile.ui.common.NavStyle.blur(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setBlur(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_clear, 0, 100, 10,
                () -> com.newtube.mobile.ui.common.NavStyle.clear(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setClear(context, v)));
        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_nav_lens_size)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_lens_size, 90, 115, 5,
                () -> com.newtube.mobile.ui.common.NavStyle.lensSize(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setLensSize(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_lens_zoom, 100, 122, 2,
                () -> com.newtube.mobile.ui.common.NavStyle.lensZoom(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setLensZoom(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_lens_refraction, 0, 24, 4,
                () -> com.newtube.mobile.ui.common.NavStyle.lensRefraction(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setLensRefraction(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_lens_frost, 0, 16, 4,
                () -> com.newtube.mobile.ui.common.NavStyle.lensFrost(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setLensFrost(context, v)));
        rows.add(navPercentChoice(context, R.string.mobile_settings_nav_lens_clear, 0, 100, 10,
                () -> com.newtube.mobile.ui.common.NavStyle.lensClear(context),
                v -> com.newtube.mobile.ui.common.NavStyle.setLensClear(context, v)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_tab_motion),
                context.getString(R.string.mobile_settings_tab_motion_summary),
                () -> com.newtube.mobile.ui.common.NavLens.enabled(context),
                on -> com.newtube.mobile.ui.common.NavLens.setEnabled(context, on)));
        if (android.os.Build.VERSION.SDK_INT >= 29) {
            rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_bar_stretch),
                    context.getString(R.string.mobile_settings_bar_stretch_summary),
                    () -> com.newtube.mobile.ui.common.Stretch.barOn(context),
                    on -> com.newtube.mobile.ui.common.Stretch.setBarOn(context, on)));
        }
        boolean lightGlow = com.newtube.mobile.ui.common.ThemeMode.isLight(context);
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_tab_glow))
                .option(context.getString(lightGlow ? R.string.mobile_settings_tab_glow_grey : R.string.mobile_settings_tab_glow_white),
                        context.getString(lightGlow ? R.string.mobile_settings_tab_glow_grey_desc : R.string.mobile_settings_tab_glow_white_desc),
                        com.newtube.mobile.ui.browse.NavBloom.MODE_WHITE)
                .option(context.getString(R.string.mobile_settings_tab_glow_tabs),
                        context.getString(R.string.mobile_settings_tab_glow_tabs_desc), com.newtube.mobile.ui.browse.NavBloom.MODE_TABS)
                .option(context.getString(R.string.mobile_settings_tab_glow_accent),
                        context.getString(R.string.mobile_settings_tab_glow_accent_desc), com.newtube.mobile.ui.browse.NavBloom.MODE_ACCENT)
                .option(context.getString(R.string.mobile_settings_tab_glow_off), null, com.newtube.mobile.ui.browse.NavBloom.MODE_OFF)
                .bind(() -> com.newtube.mobile.ui.browse.NavBloom.mode(context),
                        mode -> com.newtube.mobile.ui.browse.NavBloom.setMode(context, mode)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_nav_labels),
                context.getString(R.string.mobile_settings_nav_labels_summary),
                () -> com.newtube.mobile.ui.browse.NavTabs.showLabels(context),
                on -> com.newtube.mobile.ui.browse.NavTabs.setShowLabels(context, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_fixed_nav),
                context.getString(R.string.mobile_settings_fixed_nav_summary),
                () -> com.newtube.mobile.ui.common.NavHider.isFixed(context, false),
                on -> com.newtube.mobile.ui.common.NavHider.setFixed(context, false, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_fixed_top),
                context.getString(R.string.mobile_settings_fixed_top_summary),
                () -> com.newtube.mobile.ui.common.NavHider.isFixed(context, true),
                on -> com.newtube.mobile.ui.common.NavHider.setFixed(context, true, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_home_chips),
                context.getString(R.string.mobile_settings_home_chips_summary),
                () -> com.newtube.mobile.ui.common.HomeBar.chipsShown(context),
                on -> com.newtube.mobile.ui.common.HomeBar.setChipsShown(context, on)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_chip_style))
                .option(context.getString(R.string.mobile_settings_chip_style_segment),
                        context.getString(R.string.mobile_settings_chip_style_segment_desc),
                        com.newtube.mobile.ui.common.Glass.CHIPS_SEGMENT)
                .option(context.getString(R.string.mobile_settings_chip_style_pills),
                        context.getString(R.string.mobile_settings_chip_style_pills_desc),
                        com.newtube.mobile.ui.common.Glass.CHIPS_PILLS)
                .bind(() -> com.newtube.mobile.ui.common.Glass.chipStyle(context),
                        style -> com.newtube.mobile.ui.common.Glass.setChipStyle(context, style)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_scroll_circles))
                .option(context.getString(R.string.mobile_settings_scroll_circles_search),
                        context.getString(R.string.mobile_settings_scroll_circles_search_desc),
                        com.newtube.mobile.ui.browse.NavTabs.CIRCLES_SEARCH)
                .option(context.getString(R.string.mobile_settings_scroll_circles_both),
                        context.getString(R.string.mobile_settings_scroll_circles_both_desc),
                        com.newtube.mobile.ui.browse.NavTabs.CIRCLES_BOTH)
                .option(context.getString(R.string.mobile_settings_scroll_circles_tab),
                        context.getString(R.string.mobile_settings_scroll_circles_tab_desc),
                        com.newtube.mobile.ui.browse.NavTabs.CIRCLES_TAB)
                .bind(() -> com.newtube.mobile.ui.browse.NavTabs.scrollCircles(context),
                        circles -> com.newtube.mobile.ui.browse.NavTabs.setScrollCircles(context, circles)));
        rows.add(SettingsRow.<Boolean>choice(context.getString(R.string.mobile_settings_search_fab))
                .option(context.getString(R.string.mobile_settings_search_fab_right), false)
                .option(context.getString(R.string.mobile_settings_search_fab_left), true)
                .bind(() -> com.newtube.mobile.ui.browse.NavTabs.searchFabLeft(context),
                        left -> com.newtube.mobile.ui.browse.NavTabs.setSearchFabLeft(context, left)));
        rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_nav_reset),
                context.getString(R.string.mobile_settings_nav_reset_summary),
                page -> {
                    com.newtube.mobile.ui.common.NavStyle.reset(context);
                    page.rebuild();
                }));
        // SyTube liquid glass (from SAMPLE-TEMA MeeTube effects): glows, watched line, badge
        // icons, refresh sound and haptics strength.
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_progress_glow),
                context.getString(R.string.mobile_settings_progress_glow_summary),
                () -> com.newtube.mobile.ui.common.GlowProgressBar.enabled(context),
                on -> com.newtube.mobile.ui.common.GlowProgressBar.setEnabled(context, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_search_glow),
                context.getString(R.string.mobile_settings_search_glow_summary),
                () -> com.newtube.mobile.ui.search.SiriGlow.enabled(context),
                on -> com.newtube.mobile.ui.search.SiriGlow.setEnabled(context, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_typing_glow),
                context.getString(R.string.mobile_settings_typing_glow_summary),
                () -> com.newtube.mobile.ui.search.GlowEditText.enabled(context),
                on -> com.newtube.mobile.ui.search.GlowEditText.setEnabled(context, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_watched_bar),
                context.getString(R.string.mobile_settings_watched_bar_summary),
                () -> com.newtube.mobile.ui.common.WatchedBar.isShown(context),
                on -> com.newtube.mobile.ui.common.WatchedBar.setShown(context, on)).needsRestart());
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_badge_icons),
                context.getString(R.string.mobile_settings_badge_icons_summary),
                () -> com.newtube.mobile.ui.common.BadgeIcons.isShown(context),
                on -> com.newtube.mobile.ui.common.BadgeIcons.setShown(context, on)).needsRestart());
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_refresh_sound),
                context.getString(R.string.mobile_settings_refresh_sound_summary),
                () -> com.newtube.mobile.ui.common.RefreshFeedback.isSoundOn(context),
                on -> com.newtube.mobile.ui.common.RefreshFeedback.setSoundOn(context, on)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_haptics),
                context.getString(R.string.mobile_settings_haptics_summary),
                () -> com.newtube.mobile.ui.common.Haptics.isOn(context),
                on -> com.newtube.mobile.ui.common.Haptics.setOn(context, on)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_haptics_strength))
                .option(context.getString(R.string.mobile_settings_haptics_light), com.newtube.mobile.ui.common.Haptics.LIGHT)
                .option(context.getString(R.string.mobile_settings_haptics_medium), com.newtube.mobile.ui.common.Haptics.MEDIUM)
                .option(context.getString(R.string.mobile_settings_haptics_strong), com.newtube.mobile.ui.common.Haptics.STRONG)
                .bind(() -> com.newtube.mobile.ui.common.Haptics.strength(context), level -> {
                    com.newtube.mobile.ui.common.Haptics.setStrength(context, level);
                    com.newtube.mobile.ui.common.Haptics.preview(context);
                }));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_haptics_shorts),
                context.getString(R.string.mobile_settings_haptics_shorts_summary),
                () -> com.newtube.mobile.ui.common.Haptics.shortsSwipe(context),
                on -> com.newtube.mobile.ui.common.Haptics.setShortsSwipe(context, on)));
        // SyTube liquid glass (from SAMPLE-TEMA MeeTube): You page glow, background effect,
        // and lakh/crore counts.
        rows.add(SettingsRow.<Boolean>choice(context.getString(R.string.mobile_settings_you_glow))
                .option(context.getString(R.string.mobile_settings_tab_glow_accent),
                        context.getString(R.string.mobile_settings_you_glow_accent_desc), false)
                .option(context.getString(R.string.mobile_settings_you_glow_rgb),
                        context.getString(R.string.mobile_settings_you_glow_rgb_desc), true)
                .bind(() -> com.newtube.mobile.ui.common.RgbGlow.isRgb(context),
                        rgb -> com.newtube.mobile.ui.common.RgbGlow.setRgb(context, rgb)));
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_home_effect))
                .option(context.getString(R.string.mobile_settings_home_effect_snow),
                        context.getString(R.string.mobile_settings_home_effect_snow_desc),
                        com.newtube.mobile.ui.common.HomeEffect.SNOW)
                .option(context.getString(R.string.mobile_settings_home_effect_sakura),
                        context.getString(R.string.mobile_settings_home_effect_sakura_desc),
                        com.newtube.mobile.ui.common.HomeEffect.SAKURA)
                .option(context.getString(R.string.mobile_settings_home_effect_stars),
                        context.getString(R.string.mobile_settings_home_effect_stars_desc),
                        com.newtube.mobile.ui.common.HomeEffect.STARS)
                .option(context.getString(R.string.mobile_settings_home_effect),
                        context.getString(R.string.mobile_settings_home_effect_off_desc),
                        com.newtube.mobile.ui.common.HomeEffect.OFF)
                .bind(() -> com.newtube.mobile.ui.common.HomeEffect.get(context),
                        effect -> com.newtube.mobile.ui.common.HomeEffect.set(context, effect)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_home_effect_home_only),
                context.getString(R.string.mobile_settings_home_effect_home_only_summary),
                () -> com.newtube.mobile.ui.common.HomeEffect.homeOnly(context),
                on -> com.newtube.mobile.ui.common.HomeEffect.setHomeOnly(context, on)));
        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_home_effect_note)));
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_indian_counts),
                context.getString(R.string.mobile_settings_indian_counts_summary),
                () -> com.newtube.mobile.ui.common.CountStyle.isIndian(context),
                on -> com.newtube.mobile.ui.common.CountStyle.setIndian(context, on)).needsRestart());

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_appearance), rows);
    }

    /** A discrete percent/dp choice standing in for the sample's nav sliders. */
    private static SettingsRow navPercentChoice(Context context, int titleRes, int min, int max, int step,
            java.util.function.IntSupplier get, java.util.function.IntConsumer set) {
        SettingsRow.Choice<Integer> choice = SettingsRow.choice(context.getString(titleRes));
        int current = get.getAsInt();
        for (int v = min; v <= max; v += step) {
            choice.option(v + (titleRes == R.string.mobile_settings_nav_spacing ? "dp" : "%"), v);
        }
        if (current < min || current > max || (current - min) % step != 0) {
            choice.option(current + "%", current);
        }
        return choice.bind(() -> get.getAsInt(), v -> set.accept(v));
    }

    // ---------------------------------------------------------------------------------------------
    // General
    // ---------------------------------------------------------------------------------------------

    static SettingsPages.Page general(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        GeneralData generalData = GeneralData.instance(context);
        MainUIData mainUIData = MainUIData.instance(context);
        SearchData searchData = SearchData.instance(context);

        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_theme))
                .option(context.getString(R.string.mobile_theme_system), ThemeMode.SYSTEM)
                .option(context.getString(R.string.mobile_theme_light), ThemeMode.LIGHT)
                .option(context.getString(R.string.mobile_theme_dark), ThemeMode.DARK)
                .bind(ThemeMode::get, mode -> ThemeMode.set(context, mode)));

        rows.add(SettingsRow.toggle(
                context.getString(R.string.mobile_settings_floating_nav_bar),
                context.getString(R.string.mobile_settings_floating_nav_bar_summary),
                () -> AppearancePrefs.isFloatingBottomBarEnabled(context),
                enabled -> AppearancePrefs.setFloatingBottomBarEnabled(context, enabled)));

        LanguageSettingsPresenter language = LanguageSettingsPresenter.instance(context);
        rows.add(SettingsRow.fromRadio(language.createLanguageCategory(),
                context.getString(R.string.mobile_settings_language)).needsRestart());
        rows.add(SettingsRow.fromRadio(language.createCountryCategory(),
                context.getString(R.string.mobile_settings_country)).needsRestart());

        rows.add(startScreen(context));

        rows.add(interfaceSize(context, mainUIData));

        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_voice_search),
                context.getString(R.string.mobile_settings_voice_search_summary),
                searchData::isInstantVoiceSearchEnabled, searchData::setInstantVoiceSearchEnabled));

        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_24_hour),
                context.getString(R.string.mobile_settings_24_hour_summary),
                generalData::is24HourLocaleEnabled, generalData::set24HourLocaleEnabled).needsRestart());

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_general), rows);
    }

    /** The tab NewTube opens on: the enabled sections, then pinned channels and playlists. */
    private static SettingsRow startScreen(Context context) {
        SidebarService sidebar = SidebarService.instance(context);
        SettingsRow.Choice<Integer> choice = SettingsRow.choice(context.getString(R.string.mobile_settings_start_screen));
        int boot = sidebar.getBootSectionId();
        for (Map.Entry<Integer, Integer> section : sidebar.getDefaultSections().entrySet()) {
            int sectionId = section.getValue();
            boolean current = sectionId == boot;
            if (!current && (sectionId == MediaGroup.TYPE_SHORTS || sectionId == MediaGroup.TYPE_SETTINGS
                    || !sidebar.isSectionPinned(sectionId))) {
                continue;
            }
            choice.option(context.getString(sectionTitle(section.getKey())), sectionId);
        }
        for (Video item : sidebar.getPinnedItems()) {
            if (item != null && item.getTitle() != null) {
                choice.option(item.getTitle(), item.getId());
            }
        }
        return choice.bind(sidebar::getBootSectionId, sidebar::setBootSectionId);
    }

    /**
     * UI scale. The TV list ran from 0.4x; on a phone the useful range is a step or two either way
     * of 1x (a value stored from the old list stays listed so the row still shows it).
     */
    private static SettingsRow interfaceSize(Context context, MainUIData mainUIData) {
        List<Float> scales = new ArrayList<>();
        for (float scale : new float[] {0.8f, 0.85f, 0.9f, 0.95f, 1.0f, 1.05f, 1.1f, 1.15f, 1.2f, 1.25f, 1.3f}) {
            scales.add(scale);
        }
        float current = mainUIData.getUIScale();
        boolean listed = false;
        for (float scale : scales) {
            listed |= Math.abs(scale - current) < 0.001f;
        }
        if (!listed) {
            scales.add(current);
            Collections.sort(scales);
        }
        SettingsRow.Choice<Float> choice = SettingsRow.choice(context.getString(R.string.mobile_settings_interface_size));
        for (float scale : scales) {
            String label = String.format(Locale.US, "%d%%", Math.round(scale * 100));
            choice.option(Math.abs(scale - 1.0f) < 0.001f
                    ? context.getString(R.string.mobile_settings_default_value, label) : label, scale);
        }
        // Equality on the rounded percentage: the stored float may not be bit-identical.
        return choice.bind(() -> nearest(scales, mainUIData.getUIScale()), mainUIData::setUIScale).needsRestart();
    }

    private static Float nearest(List<Float> values, float value) {
        for (Float candidate : values) {
            if (Math.abs(candidate - value) < 0.001f) {
                return candidate;
            }
        }
        return value;
    }

    /** The section list keys Live by the upper-case badge string; the phone says "Live". */
    static int sectionTitle(int resId) {
        return resId == R.string.badge_live ? R.string.header_live : resId;
    }

    // ---------------------------------------------------------------------------------------------
    // Feeds
    // ---------------------------------------------------------------------------------------------

    static SettingsPages.Page feeds(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        MainUIData mainUIData = MainUIData.instance(context);

        rows.add(SettingsRow.page(context.getString(R.string.mobile_settings_tabs),
                () -> context.getString(R.string.mobile_settings_tabs_summary), SettingsPages.FEEDS_TABS));
        rows.add(SettingsRow.page(context.getString(R.string.mobile_settings_hidden),
                () -> hiddenSummary(context), SettingsPages.FEEDS_HIDDEN));
        rows.add(SettingsRow.page(context.getString(R.string.mobile_settings_video_menu),
                () -> context.getString(R.string.mobile_settings_video_menu_summary), SettingsPages.FEEDS_MENU));

        rows.add(SettingsRow.divider());

        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_thumbnails))
                .option(context.getString(R.string.mobile_settings_thumbnails_default), ClickbaitRemover.THUMB_QUALITY_DEFAULT)
                .option(context.getString(R.string.mobile_settings_thumbnails_start), ClickbaitRemover.THUMB_QUALITY_START)
                .option(context.getString(R.string.mobile_settings_thumbnails_middle), ClickbaitRemover.THUMB_QUALITY_MIDDLE)
                .option(context.getString(R.string.mobile_settings_thumbnails_end), ClickbaitRemover.THUMB_QUALITY_END)
                .bind(mainUIData::getThumbQuality, mainUIData::setThumbQuality));

        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_original_titles),
                context.getString(R.string.mobile_settings_original_titles_summary),
                mainUIData::isUnlocalizedTitlesEnabled, on -> {
                    mainUIData.setUnlocalizedTitlesEnabled(on);
                    // The two replace the same title: original wins over DeArrow's.
                    com.liskovsoft.smartyoutubetv2.common.prefs.DeArrowData.instance(context).setReplaceTitlesEnabled(false);
                }));

        // On the phone these change what the feed holds, not its layout (both work): kept as choices.
        rows.add(SettingsRow.<Boolean>choice(context.getString(R.string.mobile_settings_pinned_channels))
                .option(context.getString(R.string.mobile_settings_pinned_channels_all), true)
                .option(context.getString(R.string.mobile_settings_pinned_channels_uploads), false)
                .bind(mainUIData::isPinnedChannelRowsEnabled, mainUIData::setPinnedChannelRowsEnabled)
                .needsRestart());
        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_playlists_style))
                .option(context.getString(R.string.mobile_settings_playlists_style_grid), MainUIData.PLAYLISTS_STYLE_GRID)
                .option(context.getString(R.string.mobile_settings_playlists_style_rows), MainUIData.PLAYLISTS_STYLE_ROWS)
                .bind(mainUIData::getPlaylistsStyle, style -> {
                    mainUIData.setPlaylistsStyle(style);
                    BrowsePresenter.instance(context).updatePlaylistsStyle();
                }));

        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_channels_order))
                .option(context.getString(R.string.mobile_settings_channels_order_recent), MainUIData.CHANNEL_SORTING_LAST_VIEWED)
                .option(context.getString(R.string.mobile_settings_channels_order_name), MainUIData.CHANNEL_SORTING_NAME)
                .option(context.getString(R.string.mobile_settings_channels_order_new), MainUIData.CHANNEL_SORTING_NEW_CONTENT)
                .bind(mainUIData::getChannelCategorySorting, sorting -> {
                    mainUIData.setChannelCategorySorting(sorting);
                    BrowsePresenter.instance(context).updateChannelSorting();
                }));

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_feeds), rows);
    }

    /** Which feeds exist, grouped the way the app shows them: bottom bar, You, Explore. */
    static SettingsPages.Page tabs(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        SidebarService sidebar = SidebarService.instance(context);
        Map<Integer, Integer> sections = sidebar.getDefaultSections();

        int[] bottomBar = {MediaGroup.TYPE_HOME, MediaGroup.TYPE_SUBSCRIPTIONS, MediaGroup.TYPE_HISTORY, VideoDownloads.SECTION_ID};
        int[] you = {MediaGroup.TYPE_USER_PLAYLISTS, MediaGroup.TYPE_MY_VIDEOS, MediaGroup.TYPE_CHANNEL_UPLOADS,
                MediaGroup.TYPE_PLAYBACK_QUEUE, MediaGroup.TYPE_BLOCKED_CHANNELS};

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_tabs_bottom_bar)));
        addSectionToggles(context, rows, sections, bottomBar, true);
        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_tabs_you)));
        addSectionToggles(context, rows, sections, you, true);
        rows.add(SettingsRow.header(context.getString(R.string.mobile_you_explore)));
        // Everything else the section list offers (Trending, Music, Live, ...).
        List<Integer> listed = new ArrayList<>();
        for (int id : bottomBar) {
            listed.add(id);
        }
        for (int id : you) {
            listed.add(id);
        }
        int[] rest = new int[sections.size()];
        int count = 0;
        for (int sectionId : sections.values()) {
            if (!listed.contains(sectionId)) {
                rest[count++] = sectionId;
            }
        }
        addSectionToggles(context, rows, sections, Arrays.copyOf(rest, count), false);
        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_tabs_note)));

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_tabs), rows);
    }

    private static void addSectionToggles(Context context, List<SettingsRow> rows, Map<Integer, Integer> sections,
                                          int[] order, boolean keepOrder) {
        SidebarService sidebar = SidebarService.instance(context);
        for (int sectionId : order) {
            if (sectionId == MediaGroup.TYPE_SETTINGS || sectionId == MediaGroup.TYPE_SHORTS) {
                continue;
            }
            Integer titleRes = null;
            for (Map.Entry<Integer, Integer> entry : sections.entrySet()) {
                if (entry.getValue() == sectionId) {
                    titleRes = entry.getKey();
                    break;
                }
            }
            if (titleRes == null) {
                continue;
            }
            rows.add(SettingsRow.toggle(context.getString(sectionTitle(titleRes)), null,
                    () -> sidebar.isSectionPinned(sectionId),
                    on -> BrowsePresenter.instance(context).enableSection(sectionId, on)));
        }
    }

    /** "Upcoming on Home" / "3 kinds of videos" / "Nothing hidden". */
    private static CharSequence hiddenSummary(Context context) {
        MediaServiceData data = MediaServiceData.instance();
        int count = 0;
        for (int flag : HIDDEN_FLAGS) {
            if (data.isContentHidden(flag)) {
                count++;
            }
        }
        return count == 0 ? context.getString(R.string.mobile_settings_hidden_none)
                : context.getResources().getQuantityString(R.plurals.mobile_settings_hidden_count, count, count);
    }

    private static final int[] HIDDEN_FLAGS = {
            MediaServiceData.CONTENT_WATCHED_HOME,
            MediaServiceData.CONTENT_WATCHED_SUBSCRIPTIONS,
            MediaServiceData.CONTENT_UPCOMING_HOME,
            MediaServiceData.CONTENT_UPCOMING_SUBSCRIPTIONS,
            MediaServiceData.CONTENT_UPCOMING_CHANNEL,
            MediaServiceData.CONTENT_STREAMS_SUBSCRIPTIONS,
            MediaServiceData.CONTENT_WATCHED_WATCH_LATER,
    };

    static SettingsPages.Page hidden(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        MediaServiceData data = MediaServiceData.instance();

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_hidden_watched)));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_watched_home, 0, MediaServiceData.CONTENT_WATCHED_HOME));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_watched_subscriptions, 0, MediaServiceData.CONTENT_WATCHED_SUBSCRIPTIONS));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_watched_later,
                R.string.mobile_settings_hidden_watched_later_summary, MediaServiceData.CONTENT_WATCHED_WATCH_LATER));
        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_hidden_watched_note)));

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_hidden_upcoming)));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_upcoming_home, 0, MediaServiceData.CONTENT_UPCOMING_HOME));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_upcoming_subscriptions, 0, MediaServiceData.CONTENT_UPCOMING_SUBSCRIPTIONS));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_upcoming_channels, 0, MediaServiceData.CONTENT_UPCOMING_CHANNEL));

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_hidden_live)));
        rows.add(hiddenToggle(context, data, R.string.mobile_settings_hidden_live_subscriptions, 0, MediaServiceData.CONTENT_STREAMS_SUBSCRIPTIONS));

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_hidden), rows);
    }

    private static SettingsRow hiddenToggle(Context context, MediaServiceData data, int titleRes, int summaryRes, int flag) {
        return SettingsRow.toggle(context.getString(titleRes), summaryRes != 0 ? context.getString(summaryRes) : null,
                () -> data.isContentHidden(flag), on -> data.setContentHidden(flag, on));
    }

    /**
     * The "⋮" menu on videos and the long-press menu on tabs: one switch per item, grouped by what
     * it does instead of the menu's order. Left out: items whose switch the phone ignores (Return to
     * background video and Open playlist always show when they apply; Move section up follows Move
     * section down), and the ones PhoneOnlyPrefs keeps off: two broken there (Open comments, Pause
     * history) and three from the TV (QR code, the TV's account picker, Check for updates, in About).
     * No per-item position picker: "Usual order" puts back the phone's order.
     */
    static SettingsPages.Page videoMenu(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        MainUIData data = MainUIData.instance(context);

        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_video_menu_note)));

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_play)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PLAY_NEXT, R.string.play_next);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_ADD_TO_QUEUE, R.string.mobile_settings_menu_queue_add);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_SHOW_QUEUE, R.string.action_playback_queue);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PLAY_VIDEO_INCOGNITO, R.string.play_video_incognito);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PLAY_FROM_START, R.string.play_from_start);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PLAY_VIDEO, R.string.play_video);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_STREAM_REMINDER, R.string.set_stream_reminder);

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_save)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_ADD_TO_WATCH_LATER, R.string.add_video_to_watch_later);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_ADD_TO_PLAYLIST, R.string.dialog_add_to_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_RECENT_PLAYLIST, R.string.mobile_settings_menu_recent_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_ADD_TO_NEW_PLAYLIST, R.string.add_video_to_new_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_DOWNLOAD, R.string.dialog_download);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_MARK_AS_WATCHED, R.string.mark_as_watched);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_REMOVE_FROM_HISTORY, R.string.remove_from_history);

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_channel)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_OPEN_CHANNEL, R.string.open_channel);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_SUBSCRIBE, R.string.subscribe_to_channel);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PIN_TO_SIDEBAR, R.string.pin_unpin_from_sidebar);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_NOT_INTERESTED, R.string.not_interested);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_NOT_RECOMMEND_CHANNEL, R.string.not_recommend_channel);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_REMOVE_FROM_SUBSCRIPTIONS, R.string.mobile_settings_menu_hide_subscriptions);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_BLOCK_CHANNEL, R.string.dialog_block_channel);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_EXCLUDE_FROM_CONTENT_BLOCK, R.string.content_block_exclude_channel);

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_share)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_SHARE_LINK, R.string.share_link);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_SHARE_EMBED_LINK, R.string.share_embed_link);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_OPEN_DESCRIPTION, R.string.action_video_info);

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_playlists)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_SAVE_REMOVE_PLAYLIST, R.string.mobile_settings_menu_save_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_CREATE_PLAYLIST, R.string.create_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_RENAME_PLAYLIST, R.string.rename_playlist);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_PLAYLIST_ORDER, R.string.playlist_order);

        rows.add(SettingsRow.header(context.getString(R.string.mobile_settings_menu_tabs)));
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_MOVE_SECTION_DOWN, R.string.mobile_settings_menu_move_section);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_RENAME_SECTION, R.string.rename_section);
        menuToggle(context, rows, data, MainUIData.MENU_ITEM_CLEAR_HISTORY, R.string.clear_history);
        for (ContextMenuProvider provider : new ContextMenuManager(context).getProviders()) {
            menuToggle(context, rows, data, provider.getId(), provider.getTitleResId());
        }

        // Shown only to people whose menu was reordered (by the old per-item picker).
        List<Long> stock = data.getDefaultMenuItemsOrder();
        List<Long> usual = CardMenuMigration.phoneOrder(stock);
        List<Long> current = data.getMenuItemsOrdered();
        if (current.size() < usual.size() || !current.subList(0, usual.size()).equals(usual)) {
            rows.add(SettingsRow.divider());
            rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_menu_usual_order),
                    context.getString(R.string.mobile_settings_menu_usual_order_summary),
                    page -> {
                        data.setMenuItemsOrder(usual);
                        page.rebuild();
                        MobileSnackbar.show(context, R.string.mobile_settings_menu_usual_order_done);
                    }));
        }

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_video_menu), rows);
    }

    private static void menuToggle(Context context, List<SettingsRow> rows, MainUIData data, long item, int titleRes) {
        rows.add(SettingsRow.toggle(context.getString(titleRes), null,
                () -> data.isMenuItemEnabled(item),
                on -> {
                    if (on) {
                        data.setMenuItemEnabled(item);
                    } else {
                        data.setMenuItemDisabled(item);
                    }
                }));
    }

    // ---------------------------------------------------------------------------------------------
    // History and privacy
    // ---------------------------------------------------------------------------------------------

    static SettingsPages.Page privacy(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        GeneralData generalData = GeneralData.instance(context);
        SearchData searchData = SearchData.instance(context);
        boolean signedIn = MediaServiceManager.instance().getSelectedAccount() != null;

        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_watch_history))
                .option(context.getString(R.string.mobile_settings_watch_history_auto),
                        context.getString(R.string.mobile_settings_watch_history_auto_desc), GeneralData.HISTORY_AUTO)
                .option(context.getString(R.string.mobile_settings_watch_history_on),
                        context.getString(R.string.mobile_settings_watch_history_on_desc), GeneralData.HISTORY_ENABLED)
                .option(context.getString(R.string.mobile_settings_watch_history_off),
                        context.getString(R.string.mobile_settings_watch_history_off_desc), GeneralData.HISTORY_DISABLED)
                .bind(generalData::getHistoryState, state -> {
                    generalData.setHistoryState(state);
                    MediaServiceManager.instance().enableHistory(state == GeneralData.HISTORY_AUTO || state == GeneralData.HISTORY_ENABLED);
                }));

        if (signedIn) {
            rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_clear_watch_history),
                    context.getString(R.string.mobile_settings_clear_watch_history_summary),
                    page -> confirm(page, R.string.mobile_settings_clear_watch_history_confirm,
                            R.string.mobile_settings_clear_watch_history_body, R.string.mobile_settings_clear,
                            () -> MediaServiceManager.instance().clearHistory(context, () ->
                                    MobileSnackbar.show(context, R.string.mobile_settings_cleared)))));
        }

        rows.add(SettingsRow.divider());

        // The searches NewTube keeps on the phone (signed in or not); Search also clears them
        // whenever it closes while this is on, as the old dialog did when it closed.
        rows.add(SettingsRow.toggle(context.getString(R.string.mobile_settings_search_history_off),
                context.getString(R.string.mobile_settings_search_history_off_summary),
                searchData::isSearchHistoryDisabled, off -> {
                    searchData.setSearchHistoryDisabled(off);
                    if (off) {
                        MediaServiceManager.instance().clearSearchHistory();
                    }
                }));

        rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_clear_search_history),
                context.getString(R.string.mobile_settings_clear_search_history_summary),
                page -> confirm(page, R.string.mobile_settings_clear_search_history_confirm,
                        R.string.mobile_settings_clear_search_history_body, R.string.mobile_settings_clear,
                        () -> {
                            MediaServiceManager.instance().clearSearchHistory();
                            MobileSnackbar.show(context, R.string.mobile_settings_cleared);
                        })));

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_privacy), rows);
    }

    /** A confirmation whose button repeats the verb ("Clear"), red because it deletes something. */
    static void confirm(@NonNull SettingsPageFragment page, int titleRes, int bodyRes, int buttonRes, Runnable onConfirm) {
        page.showDialog(new MaterialAlertDialogBuilder(page.requireContext(), R.style.MobileAlertDialog)
                .setTitle(titleRes)
                .setMessage(bodyRes)
                .setPositiveButton(buttonRes, (dialog, which) -> onConfirm.run())
                .setNegativeButton(android.R.string.cancel, null)
                .show());
    }

    // ---------------------------------------------------------------------------------------------
    // Backup
    // ---------------------------------------------------------------------------------------------

    static SettingsPages.Page backup(Context context) {
        List<SettingsRow> rows = new ArrayList<>();
        GeneralData generalData = GeneralData.instance(context);
        // Read without BackupSettingsPresenter: while that exists the auto-backup worker only
        // retries (the TV dialog released it on close), so it is created for an action and let go.
        BackupAndRestoreManager paths = new BackupAndRestoreManager(context);
        String backupPath = paths.getBackupRootPath();
        String restorePath = paths.getRestoreRootPath();

        rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_backup_now),
                backupPath != null ? context.getString(R.string.mobile_settings_backup_now_summary, shortPath(backupPath)) : null,
                page -> {
                    BackupSettingsPresenter.instance(page.requireContext()).backupLocal();
                    BackupSettingsPresenter.unhold();
                    MobileSnackbar.show(context, R.string.mobile_settings_backup_done);
                }));

        rows.add(SettingsRow.action(context.getString(R.string.mobile_settings_restore),
                restorePath != null ? context.getString(R.string.mobile_settings_restore_summary, shortPath(restorePath)) : null,
                page -> {
                    BackupSettingsPresenter.instance(page.requireContext()).restoreLocal();
                    BackupSettingsPresenter.unhold();
                }));

        rows.add(SettingsRow.<Integer>choice(context.getString(R.string.mobile_settings_auto_backup))
                .option(context.getString(R.string.mobile_settings_auto_backup_off), -1)
                .option(context.getString(R.string.once_a_day), 1)
                .option(context.getString(R.string.once_a_week), 7)
                .option(context.getString(R.string.once_a_month), 30)
                .bind(generalData::getLocalDriveBackupFreqDays,
                        days -> {
                            BackupSettingsPresenter.instance(context).setAutoBackupDays(days);
                            BackupSettingsPresenter.unhold();
                        }));

        rows.add(SettingsRow.note(context.getString(R.string.mobile_settings_backup_note)));

        return new SettingsPages.Page(context.getString(R.string.mobile_settings_backup), rows);
    }

    /**
     * "/storage/emulated/0/Documents/SmartTubeBackup/<pkg>_<date>.zip" -> "Documents/SmartTubeBackup":
     * the folder to look in, not the file name of the next backup.
     */
    private static String shortPath(String path) {
        if (path.endsWith(".zip") && path.lastIndexOf('/') > 0) {
            path = path.substring(0, path.lastIndexOf('/'));
        }
        String prefix = "/storage/emulated/0/";
        return path.startsWith(prefix) ? path.substring(prefix.length()) : path;
    }
}
