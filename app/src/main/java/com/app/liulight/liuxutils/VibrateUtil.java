package com.app.liulight.liuxutils;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * 振动工具类（适配 Android 8.0+）
 */
public class VibrateUtil {

    // 默认振动时长：20ms（轻量反馈，不突兀）
    private static final long DEFAULT_VIBRATE_DURATION = 20;

    /**
     * 触发轻量振动
     */
    public static void vibrateLight(Context context) {
        vibrate(context, DEFAULT_VIBRATE_DURATION);
    }

    /**
     * 自定义振动时长
     */
    public static void vibrate(Context context, long durationMs) {
        if (context == null) return;

        // 获取振动服务
        Vibrator vibrator;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            VibratorManager vibratorManager = (VibratorManager) context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE);
            vibrator = vibratorManager.getDefaultVibrator();
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }

        // 判断设备是否支持振动
        if (!vibrator.hasVibrator()) return;

        // 触发振动
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Android 8.0+ 使用 VibrationEffect
            VibrationEffect effect = VibrationEffect.createOneShot(durationMs, VibrationEffect.DEFAULT_AMPLITUDE);
            vibrator.vibrate(effect);
        } else {
            // 低版本兼容
            vibrator.vibrate(durationMs);
        }
    }
}