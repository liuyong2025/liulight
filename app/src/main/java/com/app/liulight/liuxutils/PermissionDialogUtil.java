package com.app.liulight.liuxutils;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.LinearLayout;

import com.app.liulight.liuxutils.PermissionIntentUtil;
import com.app.liulight.R;

public class PermissionDialogUtil {

    private static Dialog mDialog;

    public static void showPermissionDialog(
            Context context,
            boolean hasCamera,
            boolean hasNotify
    ) {
        dismiss();

        mDialog = new Dialog(context);
        mDialog.setContentView(R.layout.dialog_permission);
        mDialog.setCancelable(false);

        Window window = mDialog.getWindow();
		if (window != null) {
			// 1. 设置背景透明（去除默认边框）
			window.setBackgroundDrawableResource(android.R.color.transparent);
			
			WindowManager.LayoutParams lp = window.getAttributes();
			
			// 2. 关键代码：设置宽度为屏幕宽度
			lp.width = WindowManager.LayoutParams.MATCH_PARENT;
			
			lp.dimAmount = 0.6f;
			lp.gravity = Gravity.CENTER; // 确保居中
			window.setAttributes(lp);
			window.addFlags(WindowManager.LayoutParams.FLAG_DIM_BEHIND);
		}

        LinearLayout item_camera = mDialog.findViewById(R.id.item_camera);
        LinearLayout item_notification = mDialog.findViewById(R.id.item_notification);
        Button btn_camera = mDialog.findViewById(R.id.btn_camera);
        Button btn_notification = mDialog.findViewById(R.id.btn_notification);
        Button btn_exit = mDialog.findViewById(R.id.btn_exit);

        // 相机
        btn_camera.setOnClickListener(v ->
                PermissionIntentUtil.jumpToCameraPermission(context)
        );

        // 通知
        btn_notification.setOnClickListener(v ->
                PermissionIntentUtil.jumpToNotificationPermission(context)
        );

        // 退出
        btn_exit.setOnClickListener(v -> {
            if (context instanceof android.app.Activity) {
                ((android.app.Activity) context).finish();
            }
        });

        // 只显示未授权项
        item_camera.setVisibility(hasCamera ? View.GONE : View.VISIBLE);
        item_notification.setVisibility(hasNotify ? View.GONE : View.VISIBLE);

        mDialog.show();
    }
	
	/**
    * 完全退出App，结束进程
    */
    public static void exitApp() {
        // 2. 结束App进程
        android.os.Process.killProcess(android.os.Process.myPid());
        // 3. 退出VM（可选，更彻底）
        System.exit(0);
    }

    public static void dismiss() {
        if (mDialog != null && mDialog.isShowing()) {
            mDialog.dismiss();
			exitApp();
        }
        mDialog = null;
    }
}