package com.app.liulight.liuxutils;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.provider.Settings;

public class PermissionIntentUtil {

    // 跳相机权限页面（极致精准）
    public static void jumpToCameraPermission(Context context) {
        try {
            Intent intent = new Intent("android.settings.MANAGE_APP_PERMISSIONS");
            intent.setData(Uri.parse("package:" + context.getPackageName()));
            intent.putExtra("android.intent.extra.PERMISSION_GROUP_NAME", "android.permission-group.CAMERA");
            context.startActivity(intent);
        } catch (Exception e) {
            jumpToAppDetails(context);
        }
    }

    // 跳通知权限
    public static void jumpToNotificationPermission(Context context) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent intent = new Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS);
                intent.putExtra(Settings.EXTRA_APP_PACKAGE, context.getPackageName());
                context.startActivity(intent);
            } else {
                jumpToAppDetails(context);
            }
        } catch (Exception e) {
            jumpToAppDetails(context);
        }
    }

    // 应用详情页（兜底）
    public static void jumpToAppDetails(Context context) {
        Intent intent = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
        intent.setData(Uri.parse("package:" + context.getPackageName()));
        context.startActivity(intent);
    }
}