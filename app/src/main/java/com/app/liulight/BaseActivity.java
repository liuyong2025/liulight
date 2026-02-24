package com.app.liulight;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import androidx.appcompat.app.AppCompatActivity;

import com.app.liulight.liuxutils.LanguageManager;
import com.app.liulight.liuxutils.LanguageChangeReceiver;
import com.app.liulight.R;

/**
 * 基类Activity：统一处理多语言适配，所有业务页面继承此类
*/

public class BaseActivity extends AppCompatActivity {
	private boolean isLanguageChanged = false;
	// 语言切换广播
	private LanguageChangeReceiver languageChangeReceiver;
	
	@Override
	protected void attachBaseContext(Context newBase) {
		// 应用本地缓存的语言设置
		super.attachBaseContext(LanguageManager.applyLanguage(newBase));
	}
	
	@Override
	protected void onCreate(Bundle savedInstanceState) {
		super.onCreate(savedInstanceState);
		// 固定字体大小，避免系统字体缩放影响
		getResources().getConfiguration().fontScale = 1.0f;
		getResources().updateConfiguration(getResources().getConfiguration(), getResources().getDisplayMetrics());
		// 初始化广播，接收后重启页面
		initLanguageReceiver();

	}
	
	/**
	* 初始化语言切换广播
	*/
	private void initLanguageReceiver() {
		languageChangeReceiver = new LanguageChangeReceiver(() -> {
			// 接收广播，重启当前页面实现语言同步
			//restartCurrentActivity();
			isLanguageChanged = true;
			recreate(); // 用recreate替代重启，保留返回栈
		});
		// 注册广播
		languageChangeReceiver.register(this);
	}
	
	@Override
    protected void onResume() {
        super.onResume();
        if (isLanguageChanged) {
            isLanguageChanged = false;
            // 恢复状态，避免recreate后数据丢失
            onLanguageChanged();
        }
    }
	
	// 供子类重写，处理语言变更后的状态恢复
    protected void onLanguageChanged() {}
	
	/**
	* 重启当前页面，无过渡动画
	*/
	protected void restartCurrentActivity() {
		Intent intent = getIntent();
		finish();
		startActivity(intent);
		overridePendingTransition(0, 0);
	}
	
	@Override
	protected void onDestroy() {
		super.onDestroy();
		// 页面销毁时解注册广播，避免内存泄漏
		if (languageChangeReceiver != null) {
			languageChangeReceiver.unregister(this);
		}
	}
	
	// 统一设置背景图，centerCrop 充满屏幕
	private void setGlobalBackground() {
   	 ImageView imageView = new ImageView(this);
   	 imageView.setLayoutParams(new ViewGroup.LayoutParams(
      	  ViewGroup.LayoutParams.MATCH_PARENT,
       	 ViewGroup.LayoutParams.MATCH_PARENT
   	 ));
   	 // 你的背景图
   	 imageView.setImageResource(R.drawable.bg_logo);
    	imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
    	// 把背景图加到最底层
    	ViewGroup contentView = findViewById(android.R.id.content);
    	contentView.addView(imageView, 0);
	}
}