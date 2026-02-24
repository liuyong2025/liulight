package com.app.liulight;

import android.os.Bundle;
import android.view.View;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import com.app.liulight.BaseActivity;
import com.app.liulight.liuxutils.AppConfig;
import com.app.liulight.liuxutils.LanguageManager;
import com.app.liulight.R;

public class SettingActivity extends BaseActivity {

    private RadioGroup rgLanguage;
    private RadioButton rbCn, rbEn;
	private TextView tvSettingBack;	

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_setting);

        // 初始化控件
        initView();
        // 根据缓存的语言，设置单选框默认选中状态
        setDefaultLanguageCheck();
        // 设置单选框切换监听
        setLanguageSwitchListener();
		tvSettingBack = findViewById(R.id.tv_setting_back);
		tvSettingBack.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 // 返回上一个页面
                 finish();
             }
         });
    }

    /**
     * 初始化控件
     */
    private void initView() {
        rgLanguage = findViewById(R.id.rg_language);
        rbCn = findViewById(R.id.rb_cn);
        rbEn = findViewById(R.id.rb_en);
    }

    /**
     * 核心：根据LanguageManager的缓存值，默认选中对应单选框
     * 复用BaseActivity的语言逻辑，和APP全局语言保持一致
     */
    private void setDefaultLanguageCheck() {
        String currentLang = LanguageManager.getLanguage(this);
        if (currentLang.equals(AppConfig.LANG_CN)) {
            // 缓存为中文，选中中文单选框
            rbCn.setChecked(true);
        } else {
            // 缓存为英文，选中英文单选框
            rbEn.setChecked(true);
        }
    }

    /**
     * 设置单选框切换监听，切换后实时生效并缓存
     */
    private void setLanguageSwitchListener() {
        rgLanguage.setOnCheckedChangeListener((group, checkedId) -> {
            // 判断选中的单选框，且仅当语言不同时才切换（避免重复点击）
            if (checkedId == R.id.rb_cn && !LanguageManager.getLanguage(this).equals(AppConfig.LANG_CN)) {
                // 切换为中文，缓存并重启页面生效
                //LanguageManager.switchLanguage(SettingActivity.this, LanguageManager.LANG_CN, this::restartCurrentActivity);
				// 移除重启回调，仅发送广播即可
                 LanguageManager.switchLanguage(SettingActivity.this, AppConfig.LANG_CN, null);
            } else if (checkedId == R.id.rb_en && !LanguageManager.getLanguage(this).equals(AppConfig.LANG_EN)) {
                // 切换为英文，缓存并重启页面生效
                //LanguageManager.switchLanguage(SettingActivity.this, LanguageManager.LANG_EN, this::restartCurrentActivity);
				LanguageManager.switchLanguage(SettingActivity.this, AppConfig.LANG_EN, null);
            }
        });
    }
	
	// 重写，处理语言变更后的单选框状态
    @Override
    protected void onLanguageChanged() {
        setDefaultLanguageCheck();
    }
}