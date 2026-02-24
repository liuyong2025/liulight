package com.app.liulight.liuxutils;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;

/**
 * 语言切换广播：用于通知所有页面刷新语言
 */
public class LanguageChangeReceiver extends BroadcastReceiver {
    // 广播唯一标识
    public static final String ACTION_LANGUAGE_CHANGE = "com.app.shoudiantong.ACTION_LANGUAGE_CHANGE";
    // 广播回调
    private OnLanguageChangeListener listener;

    public LanguageChangeReceiver(OnLanguageChangeListener listener) {
        this.listener = listener;
    }

    // 接收广播，触发回调
    @Override
    public void onReceive(Context context, Intent intent) {
        if (ACTION_LANGUAGE_CHANGE.equals(intent.getAction()) && listener != null) {
            listener.onLanguageChanged();
        }
    }

    // 注册广播
    public void register(Context context) {
        IntentFilter filter = new IntentFilter();
        filter.addAction(ACTION_LANGUAGE_CHANGE);
        context.registerReceiver(this, filter);
    }

    // 解注册广播（必须在页面销毁时调用，避免内存泄漏）
    public void unregister(Context context) {
        context.unregisterReceiver(this);
    }

    // 广播回调接口
    public interface OnLanguageChangeListener {
        void onLanguageChanged();
    }

    // 发送语言切换广播（全局调用）
    public static void sendBroadcast(Context context) {
        Intent intent = new Intent(ACTION_LANGUAGE_CHANGE);
        context.sendBroadcast(intent);
    }
}