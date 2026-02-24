package com.app.liulight.liuxutils;

import android.os.Handler;
import android.os.Looper;

public class ContextUtil {
    private static Handler mainHandler = new Handler(Looper.getMainLooper());

    public static Handler getMainHandler() {
        return mainHandler;
    }
}