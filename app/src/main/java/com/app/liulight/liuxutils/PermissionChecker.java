package com.app.liulight.liuxutils;

import android.Manifest;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

public class PermissionChecker {
	private static boolean isCameraPERMISSIONGRANTED;
    public static final int PERMISSION_REQUEST_CODE = 1001;
	
	// 直接使用 API 等级常量，避免依赖高版本 SDK 中的版本名常量
     private static final int ANDROID_13_API_LEVEL = 33;
	 // 直接使用权限字符串字面量，避免依赖高版本SDK常量
	 private static final String POST_NOTIFICATIONS_PERMISSION = "android.permission.POST_NOTIFICATIONS";

 // 修复：动态获取所需权限数组，语法严格规范
    public static String[] getRequiredPermissions() {
        String[] permissions;
        if (Build.VERSION.SDK_INT >= ANDROID_13_API_LEVEL) {
            // Android 13+ 包含通知权限
            permissions = new String[]{
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.VIBRATE,
                    POST_NOTIFICATIONS_PERMISSION
            };
        } else {
            // 低版本仅需相机和振动权限
            permissions = new String[]{
                    android.Manifest.permission.CAMERA,
                    android.Manifest.permission.VIBRATE
            };
        }
        return permissions;
    }

    /**
     * 检查所有权限是否已授予
     */
    public static boolean checkAllPermissionsGranted(Activity activity) {
        String[] permissions = getRequiredPermissions();
        for (String permission : permissions) {
            if (ContextCompat.checkSelfPermission(activity, permission)
                    != PackageManager.PERMISSION_GRANTED) {
                return false;
            }
        }
        return true;
    }

    /**
     * 请求权限
     */
    public static void requestRequiredPermissions(Activity activity) {
        ActivityCompat.requestPermissions(activity, getRequiredPermissions(), PERMISSION_REQUEST_CODE);
    }

    /**
     * 跳转到应用设置页面
     */
    public static void goToAppSettings(Activity activity) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        Uri uri = Uri.fromParts("package", activity.getPackageName(), null);
        intent.setData(uri);
        activity.startActivity(intent);
        activity.finish();
    }
}