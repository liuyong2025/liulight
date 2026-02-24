package com.app.liulight.liuxutils;

import android.content.Context;
import android.content.SharedPreferences;

public class AppConfig {
    private static final String PREF_NAME = "liux_config";
    private static final String KEY_LANGUAGE = "current_language";
    private static final String KEY_CURRENT_PAGE = "current_page"; // 0=open, 1=pause, 2=blink
	// 语言标识
    public static final String LANG_CN = "zh-CN";
    public static final String LANG_EN = "en-US";

    private static SharedPreferences getPrefs(Context context) {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public static void setCurrentLanguage(Context context, String lang) {
        getPrefs(context).edit().putString(KEY_LANGUAGE, lang).apply();
    }

    public static String getCurrentLanguage(Context context) {
        return getPrefs(context).getString(KEY_LANGUAGE, ""); // 默认中文
    }

    public static void setCurrentPage(Context context, int page) {
        getPrefs(context).edit().putInt(KEY_CURRENT_PAGE, page).apply();
    }

    public static int getCurrentPage(Context context) {
        return getPrefs(context).getInt(KEY_CURRENT_PAGE, 1); // 默认 pause (index=1)
    }
}