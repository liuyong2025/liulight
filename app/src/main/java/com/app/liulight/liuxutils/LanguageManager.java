package com.app.liulight.liuxutils;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.Configuration;
import android.content.res.Resources;
import android.os.Build;
import android.os.LocaleList;

import java.util.Locale;

import com.app.liulight.liuxutils.AppConfig;

/**
 * 多语言管理工具类 - 中英文切换 + SharedPreferences本地缓存
 */
public class LanguageManager {

    /**
     * 获取本地缓存的语言，无则返回系统默认
     */
    public static String getLanguage(Context context) {
        String lang = AppConfig.getCurrentLanguage(context);
        if (lang.isEmpty()) {
            // 获取系统默认语言
            Locale systemLocale;
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                systemLocale = Resources.getSystem().getConfiguration().getLocales().get(0);
            } else {
                systemLocale = Resources.getSystem().getConfiguration().locale;
            }
            lang = systemLocale.getLanguage().equals("zh") ? AppConfig.LANG_CN : AppConfig.LANG_EN;
        }
        return lang;
    }

    /**
     * 应用语言设置 - 全局生效
     */
    public static Context applyLanguage(Context context) {
        String language = getLanguage(context);
        Resources resources = context.getResources();
        Configuration config = resources.getConfiguration();
        Locale locale = new Locale(language.split("-")[0], language.split("-")[1]);

        // 适配Android 7.0+ 多语言
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale);
            LocaleList localeList = new LocaleList(locale);
            LocaleList.setDefault(localeList);
            config.setLocales(localeList);
            context = context.createConfigurationContext(config);
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.JELLY_BEAN_MR1) {
            config.setLocale(locale);
            context = context.createConfigurationContext(config);
        } else {
            config.locale = locale;
            resources.updateConfiguration(config, resources.getDisplayMetrics());
        }
        return context;
    }

    /**
     * 切换语言并立即生效（需重启当前Activity）
     * @param context 上下文
     * @param language 语言标识 LANG_CN / LANG_EN
     * @param listener 切换完成回调（用于重启Activity）
     */
	// 改造：添加发送广播逻辑
    public static void switchLanguage(Context context, String language, OnLanguageSwitchListener listener) {
		AppConfig.setCurrentLanguage(context, language);
		// 发送全局广播，通知所有页面刷新语言
		LanguageChangeReceiver.sendBroadcast(context);
		if (listener != null) {
			listener.onSwitchComplete();
		}
	}

    // 语言切换回调
    public interface OnLanguageSwitchListener {
        void onSwitchComplete();
    }
}