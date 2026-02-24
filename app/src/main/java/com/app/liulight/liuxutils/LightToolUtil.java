package com.app.liulight.liuxutils;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.hardware.camera2.CameraAccessException;
import android.hardware.camera2.CameraManager;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;

import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import android.Manifest;

public class LightToolUtil {

    private static CameraManager cameraManager;
    private static String cameraId = "0";

    private static HandlerThread flashHandlerThread;
    private static Handler flashHandler;
    private static Runnable flashRunnable;
    private static int flashInterval = 500;

    // ================== 自己维护灯的开关状态，不依赖 getTorchMode ==================
    private static boolean isTorchOn = false;

    // ================== 三状态互斥 SP ==================
    private static final String SP_NAME = "flash_state_sp";
    private static final String KEY_CURRENT_STATE = "current_flash_state";
    public static final String STATE_ON    = "STATE_ON";
    public static final String STATE_BLINK = "STATE_BLINK";
    public static final String STATE_OFF   = "STATE_OFF";

    private static String currentState = STATE_OFF;
    private static SharedPreferences sp;

    private static void initSP(Context context) {
        if (sp == null) {
            sp = context.getSharedPreferences(SP_NAME, Context.MODE_PRIVATE);
        }
    }

    private static void initAsyncHandler() {
        if (flashHandler == null) {
            flashHandlerThread = new HandlerThread("FlashThread");
            flashHandlerThread.start();
            flashHandler = new Handler(flashHandlerThread.getLooper());
        }
    }

    public static void initFlash(Context context) {
        initSP(context);
        if (cameraManager == null) {
            cameraManager = (CameraManager) context.getSystemService(Context.CAMERA_SERVICE);
            try {
                if (cameraManager.getCameraIdList() != null && cameraManager.getCameraIdList().length > 0) {
                    cameraId = cameraManager.getCameraIdList()[0];
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        initAsyncHandler();
    }

    // ================== 保存唯一状态 ==================
    private static void saveState(String state) {
        if (sp == null) return;
        sp.edit().putString(KEY_CURRENT_STATE, state).apply();
        currentState = state;
    }

    // ================== 外部获取当前状态 ==================
    public static String getCurrentState() {
        return currentState;
    }

    // ================== 恢复全部状态（语言切换/页面重建调用） ==================
    public static void restoreState(Context context) {
        if (!hasFlash(context)) return;
        initFlash(context);
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED)
            return;

        String cache = sp.getString(KEY_CURRENT_STATE, STATE_OFF);
        try {
            switch (cache) {
                case STATE_ON:
                    cameraManager.setTorchMode(cameraId, true);
                    isTorchOn = true;
                    saveState(STATE_ON);
                    break;
                case STATE_BLINK:
                    startBlinkInternal(context, 500);
                    break;
                case STATE_OFF:
                default:
                    cameraManager.setTorchMode(cameraId, false);
                    isTorchOn = false;
                    saveState(STATE_OFF);
                    break;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================== 打开 ==================
    public static void turnOn(Context context) {
        if (!hasFlash(context) || !hasCameraPermission(context)) return;
        initFlash(context);
        stopBlink();
        try {
            cameraManager.setTorchMode(cameraId, true);
            isTorchOn = true;
            saveState(STATE_ON);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================== 停止 ==================
    public static void turnOff(Context context) {
        if (!hasFlash(context)) return;
        initFlash(context);
        stopBlink();
        try {
            cameraManager.setTorchMode(cameraId, false);
            isTorchOn = false;
            saveState(STATE_OFF);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

	// ================== 闪烁 ==================
    public static void startBlink(Context context, int ms) {
        if (!hasFlash(context) || !hasCameraPermission(context)) return;
        stopBlink();
        startBlinkInternal(context, ms);
    }
    private static void startBlinkInternal(Context context, int ms) {
        initFlash(context);
        flashInterval = ms;
        flashRunnable = new Runnable() {
            @Override
            public void run() {
                try {
                    // 不再调用 getTorchMode，用自己维护的 isTorchOn
                    boolean newState = !isTorchOn;
                    cameraManager.setTorchMode(cameraId, newState);
                    isTorchOn = newState;
                } catch (Exception e) {
                    e.printStackTrace();
                }
                if (flashHandler != null && STATE_BLINK.equals(currentState)) {
                    flashHandler.postDelayed(this, flashInterval);
                }
            }
        };
        try {
            cameraManager.setTorchMode(cameraId, true);
            isTorchOn = true;
        } catch (Exception e) {
            e.printStackTrace();
        }
        flashHandler.post(flashRunnable);
        saveState(STATE_BLINK);
    }
    public static void stopBlink() {
        if (flashRunnable != null && flashHandler != null) {
            flashHandler.removeCallbacks(flashRunnable);
            flashRunnable = null;
        }
        // 停止闪烁后，根据当前灯状态保存
        saveState(isTorchOn ? STATE_ON : STATE_OFF);
    }
    // ================== 工具 ==================
    public static boolean hasFlash(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_CAMERA_FLASH);
    }
    private static boolean hasCameraPermission(Context context) {
        return ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED;
    }
    public static void requestPermission(Activity activity) {
        ActivityCompat.requestPermissions(activity,
                new String[]{Manifest.permission.CAMERA, Manifest.permission.READ_PHONE_STATE}, 1001);
    }
    public static void release() {
        stopBlink();
        if (flashHandlerThread != null) {
            flashHandlerThread.quitSafely();
            flashHandlerThread = null;
        }
        flashHandler = null;
        cameraManager = null;
        currentState = STATE_OFF;
        isTorchOn = false;
        sp = null;
    }
}
