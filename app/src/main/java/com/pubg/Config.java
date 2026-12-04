package com.pubg;

public final class Config {
    public static final int USER_ID = 0;
    public static final Config INSTANCE = new Config();
    public static String STATUS_BY = "online";
    public static final int[] GAME_LIST_ICON = {R.drawable.pubg_india};
    public static final String[] GAME_LIST_PKG = {"com.tencent.ig", "com.pubg.krmobile", "com.vng.pubgmobile", "com.rekoo.pubgm", "com.pubg.imobile"};

    private Config() {
    }
}
