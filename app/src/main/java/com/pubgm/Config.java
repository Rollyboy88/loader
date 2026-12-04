package com.pubgm;

import com.pubgm.R;

/** Branding and game configuration. Endpoint URLs are intentionally kept in
 * Login.h and MainActivity.java so they are easy to locate and edit. */
public final class Config {
    private Config() {}

    public static final String APP_NAME = "Codexmaster";
    public static final String APP_VERSION = "4.7.0";
    public static final int APP_LOGO = R.drawable.ic_launcher;
    public static final int[] GAME_LIST_ICON = new int[]{
            R.drawable.main_bgmi,
            R.drawable.main_bgmi,
            R.drawable.main_bgmi,
            R.drawable.main_bgmi,
            R.drawable.main_bgmi
    };
    public static final String[] GAME_LIST_PKG = {
            "com.pubg.imobile",
            "com.tencent.ig",
            "com.pubg.krmobile",
            "com.rekoo.pubgm",
            "com.vng.pubgmobile"
    };
    public static final String[] GAME_LIST_TITLE = {
            "BGMI",
            "PUBG MOBILE GLOBAL",
            "PUBG MOBILE KOREA",
            "PUBG MOBILE TAIWAN",
            "PUBG MOBILE VNG"
    };
    public static final String[] GAME_LIST_VERSION = {"4.7.0", "4.7.0", "4.7.0", "4.7.0", "4.7.0"};
    public static final String[] GAME_LIST_DESCRIPTION = {
            "BATTLEGROUNDS MOBILE INDIA",
            "PLAYERUNKNOWN'S BATTLEGROUNDS MOBILE",
            "PUBG MOBILE KOREA",
            "PUBG MOBILE TAIWAN",
            "PUBG MOBILE VNG"
    };
    public static String VERSION_NAME_JK = APP_VERSION;
}
