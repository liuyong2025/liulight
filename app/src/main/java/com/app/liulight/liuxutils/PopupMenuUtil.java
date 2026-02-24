package com.app.liulight.liuxutils;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.PopupWindow;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

public class PopupMenuUtil {
	private Context context;
	private PopupWindow popupWindow;
	private List<MenuOption> menuOptions = new ArrayList<>();
	private int anchorCenterX;
	
	// 颜色常量
	private static final int COLOR_POPUP_BG = 0xFF4D4D4D;
	private static final int COLOR_DIVIDER = 0xFFFFFFFF;
	private static final int COLOR_TEXT = 0xFFFFFFFF;
	private static final int COLOR_TRIANGLE = COLOR_POPUP_BG;
	
	// 尺寸常量
	private static final int CORNER_RADIUS_DP = 8;
	private static final int TRIANGLE_SIZE_DP = 15;
	private static final int MENU_ITEM_HEIGHT_DP = 48;
	private static final int MENU_WIDTH_DP = 170;
	private static final int ICON_SIZE_DP = 20;
	private static final int ICON_TEXT_MARGIN_DP = 10;
	private static final int TOP_TRANSPARENT_PADDING_DP = TRIANGLE_SIZE_DP + 4;
	
	// 菜单项实体类
	public static class MenuOption {
		public int iconResId;
		public String title;
		public View.OnClickListener onClickListener;
		
		public MenuOption(int iconResId, String title, View.OnClickListener onClickListener) {
			this.iconResId = iconResId;
			this.title = title;
			this.onClickListener = onClickListener;
		}
	}
	
	public PopupMenuUtil(Context context) {
		this.context = context;
	}
	
	// 添加菜单项
	public PopupMenuUtil addOption(int iconResId, String title, View.OnClickListener onClickListener) {
		menuOptions.add(new MenuOption(iconResId, title, onClickListener));
		return this;
	}
	
	// 显示弹窗
	public void show(View anchorView) {
		if (popupWindow != null && popupWindow.isShowing()) {
			popupWindow.dismiss();
		}
		
		// 计算锚点按钮在屏幕上的绝对中心X坐标（精准）
		int[] anchorLocation = new int[2];
		anchorView.getLocationOnScreen(anchorLocation);
		anchorCenterX = anchorLocation[0] + anchorView.getWidth() / 2;
		
		// 1. 外层透明容器 - 承载三角绘制区域，防裁剪
		LinearLayout outerContainer = new LinearLayout(context);
		outerContainer.setOrientation(LinearLayout.VERTICAL);
		outerContainer.setPadding(0, dp2px(TOP_TRANSPARENT_PADDING_DP), 0, 0);
		outerContainer.setBackgroundColor(Color.TRANSPARENT);
		outerContainer.setClipChildren(false);
		outerContainer.setClipToPadding(false);
		
		// 2. 核心弹窗布局 - 垂直LinearLayout，承载菜单项+绘制三角
		TrianglePopupLayout rootLayout = new TrianglePopupLayout(context, anchorCenterX);
		rootLayout.setPadding(dp2px(4), dp2px(4), dp2px(4), dp2px(4));
		
		// 弹窗背景+圆角
		GradientDrawable bgDrawable = new GradientDrawable();
		bgDrawable.setColor(COLOR_POPUP_BG);
		bgDrawable.setCornerRadius(dp2px(CORNER_RADIUS_DP));
		rootLayout.setBackground(bgDrawable);
		
		// 3. 循环添加菜单项和分割线（垂直排列，无重叠）
		for (int i = 0; i < menuOptions.size(); i++) {
			MenuOption option = menuOptions.get(i);
			rootLayout.addView(createMenuItem(option));
			
			// 最后一个菜单项不添加分割线
			if (i != menuOptions.size() - 1) {
				View divider = new View(context);
				divider.setLayoutParams(new LinearLayout.LayoutParams(
				ViewGroup.LayoutParams.MATCH_PARENT,
				dp2px(0.5f)
				));
				divider.setBackgroundColor(COLOR_DIVIDER);
				rootLayout.addView(divider);
			}
		}
		
		outerContainer.addView(rootLayout);
		
		// 4. 创建PopupWindow - 无无效方法，纯有效设置
		popupWindow = new PopupWindow(
		outerContainer,
		dp2px(MENU_WIDTH_DP),
		ViewGroup.LayoutParams.WRAP_CONTENT,
		true
		);
		popupWindow.setBackgroundDrawable(context.getResources().getDrawable(android.R.color.transparent));
		popupWindow.setOutsideTouchable(true);
		popupWindow.setFocusable(true);
		popupWindow.setElevation(dp2px(8)); // 阴影，贴近微信效果
		
		// 内容布局防裁剪，双重保障
		if (popupWindow.getContentView() instanceof ViewGroup) {
			((ViewGroup) popupWindow.getContentView()).setClipChildren(false);
			((ViewGroup) popupWindow.getContentView()).setClipToPadding(false);
		}
		
		// 5. 显示弹窗 - 垂直偏移适配透明区域，三角精准露出
		popupWindow.showAsDropDown(
		anchorView,
		0,
		-dp2px(TOP_TRANSPARENT_PADDING_DP),
		Gravity.END
		);
	}
	
	// 创建单个菜单项（水平LinearLayout，图标+文字）
	private LinearLayout createMenuItem(MenuOption option) {
		LinearLayout itemLayout = new LinearLayout(context);
		itemLayout.setOrientation(LinearLayout.HORIZONTAL);
		itemLayout.setGravity(Gravity.CENTER_VERTICAL);
		itemLayout.setPadding(dp2px(16), dp2px(0), dp2px(16), dp2px(0));
		itemLayout.setLayoutParams(new LinearLayout.LayoutParams(
		ViewGroup.LayoutParams.MATCH_PARENT,
		dp2px(MENU_ITEM_HEIGHT_DP)
		));
		itemLayout.setClickable(true);
		// 点击回调+关闭弹窗
		itemLayout.setOnClickListener(v -> {
			option.onClickListener.onClick(v);
			dismiss();
		});
		
		// 菜单项图标
		ImageView ivIcon = new ImageView(context);
		LinearLayout.LayoutParams iconParams = new LinearLayout.LayoutParams(dp2px(ICON_SIZE_DP), dp2px(ICON_SIZE_DP));
		iconParams.rightMargin = dp2px(ICON_TEXT_MARGIN_DP);
		ivIcon.setLayoutParams(iconParams);
		ivIcon.setScaleType(ImageView.ScaleType.CENTER_INSIDE);
		ivIcon.setImageResource(option.iconResId);
		itemLayout.addView(ivIcon);
		
		// 菜单项文字
		TextView tvTitle = new TextView(context);
		tvTitle.setLayoutParams(new LinearLayout.LayoutParams(
		ViewGroup.LayoutParams.WRAP_CONTENT,
		ViewGroup.LayoutParams.WRAP_CONTENT
		));
		tvTitle.setText(option.title);
		tvTitle.setTextColor(COLOR_TEXT);
		tvTitle.setTextSize(16);
		itemLayout.addView(tvTitle);
		
		return itemLayout;
	}
	
	// 核心：垂直LinearLayout，绘制正三角（尖角朝上）+ 精准对齐锚点
	private class TrianglePopupLayout extends LinearLayout {
		private int triangleSize;
		private int anchorCenterX;
		
		public TrianglePopupLayout(Context context, int anchorCenterX) {
			super(context);
			this.anchorCenterX = anchorCenterX;
			this.triangleSize = dp2px(TRIANGLE_SIZE_DP);
			setOrientation(LinearLayout.VERTICAL); // 垂直排列菜单项
			setClipChildren(false);
			setClipToPadding(false);
			setWillNotDraw(false); // 强制触发onDraw，绘制三角
		}
		
		@Override
		protected void onDraw(Canvas canvas) {
			super.onDraw(canvas);
			drawTriangle(canvas);
		}
		
		// 最终修正：绘制尖角朝上的三角 + 精准坐标计算
		private void drawTriangle(Canvas canvas) {
			// 布局未测量完成/锚点坐标异常，不绘制
			if (anchorCenterX <= 0 || getWidth() == 0 || getHeight() == 0) {
				return;
			}
			
			int halfSize = triangleSize / 2;
			// 精准获取弹窗在屏幕上的绝对X坐标（和锚点获取逻辑一致，无偏差）
			int[] popupLocation = new int[2];
			getLocationOnScreen(popupLocation);
			int popupScreenX = popupLocation[0];
			
			// 三角X坐标：锚点正下方，水平完全居中
			int triX = anchorCenterX - popupScreenX;
			// 三角Y坐标：上移4dp，底边刚好贴合弹窗顶部，视觉自然
			int triY = -dp2px(10);
			
			// 画笔：抗锯齿+填充三角颜色（和弹窗背景一致）
			Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
			paint.setColor(COLOR_TRIANGLE);
			paint.setStyle(Paint.Style.FILL);
			paint.setAntiAlias(true); // 双重抗锯齿，三角边缘更顺滑
			
			// 正确路径：尖角朝上（对准锚点），底边朝下（贴合弹窗）★★★
			Path path = new Path();
			path.moveTo(triX, triY); // 上尖角（核心：锚点正下方）
			path.lineTo(triX - halfSize, triY + triangleSize); // 左下点
			path.lineTo(triX + halfSize, triY + triangleSize); // 右下点
			path.close(); // 闭合路径，形成正三角
			
			canvas.drawPath(path, paint);
		}
	}
	
	// 关闭弹窗
	public void dismiss() {
		if (popupWindow != null && popupWindow.isShowing()) {
			popupWindow.dismiss();
		}
	}
	
	// 全局dp转px工具方法（统一使用，无冗余）
	private int dp2px(float dpValue) {
		float scale = context.getResources().getDisplayMetrics().density;
		return (int) (dpValue * scale + 0.5f);
	}
}