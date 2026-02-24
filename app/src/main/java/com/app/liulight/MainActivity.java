package com.app.liulight;

import android.content.DialogInterface;
import android.hardware.lights.Light;
import android.net.Uri;
import android.os.Looper;
import android.provider.Settings;
import android.view.Window;
import android.view.WindowManager;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.activity.result.ActivityResultLauncher;
import androidx.appcompat.app.AlertDialog;
import android.os.Handler;
import androidx.appcompat.app.AppCompatActivity;

import android.os.Bundle;

import android.Manifest;
import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.speech.RecognizerIntent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.core.app.ActivityCompat;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;
import androidx.appcompat.app.AppCompatActivity;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.RecyclerView;
import androidx.viewpager2.adapter.FragmentStateAdapter;
import androidx.viewpager2.widget.ViewPager2;
import com.app.liulight.BaseActivity;
import com.app.liulight.SettingActivity;
import com.app.liulight.liuxutils.AppConfig;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;
import androidx.annotation.NonNull;
import com.app.liulight.R;
import com.app.liulight.fragment.FragmentOne;
import com.app.liulight.fragment.FragmentTwo;
import com.app.liulight.fragment.FragmentThree;
import com.app.liulight.liuxutils.LightToolUtil;
import com.app.liulight.liuxutils.VibrateUtil;
import com.app.liulight.liuxutils.PopupMenuUtil;
import com.app.liulight.liuxutils.PermissionChecker;

import com.app.liulight.liuxutils.PermissionDialogUtil;

import androidx.viewpager2.adapter.FragmentStateAdapter;

import android.os.Bundle;
import android.os.Build; // 这个必须加
import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends BaseActivity {

    private ViewPager2 viewPager;
    private ImageView ivOpen, ivPause, ivBlink;
    private TextView tvOpen, tvPause, tvBlink;
    private View btnOpen, btnBlink, btnPause, btnMore;

    private static final int PAGE_OPEN = 0;
	private static final int PAGE_PAUSE = 1;
	private static final int PAGE_BLINK = 2;
	
	private boolean mIsBusinessInited = false;
	
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);
		initViews();
    }
	

    private void initViews() {
        viewPager = findViewById(R.id.viewPager);
        btnOpen = findViewById(R.id.btnOpen);
        btnBlink = findViewById(R.id.btnBlink);
        btnPause = findViewById(R.id.btnPause);
		
        ivOpen = findViewById(R.id.ivOpen);
        ivBlink = findViewById(R.id.ivBlink);
        ivPause = findViewById(R.id.ivPause);
		
        tvOpen = findViewById(R.id.tvOpen);
        tvBlink = findViewById(R.id.tvBlink);
        tvPause = findViewById(R.id.tvPause);
		
		btnMore = findViewById(R.id.btnMore);
    }

    private void setupViewPager() {
        List<Fragment> fragments = new ArrayList<>();
        fragments.add(new FragmentOne());
        fragments.add(new FragmentTwo());
		fragments.add(new FragmentThree());

        viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                return fragments.get(position);
            }

            @Override
            public int getItemCount() {
                return fragments.size();
            }
        });

		// 🔥 关键1：设置 PageTransformer 实现“视觉无动画”
        viewPager.setPageTransformer((page, position) -> {
            if (Math.abs(position) < 0.001f) {
                // 当前页：显示
                page.setAlpha(1f);
                page.setVisibility(View.VISIBLE);
            } else {
                // 非当前页：立即隐藏（避免滑动过程中的绘制）
                page.setAlpha(0f);
                page.setVisibility(View.INVISIBLE);
            }
        });

        // 🔥 关键2：彻底禁用 RecyclerView 的 item 动画
        try {
            Field recyclerViewField = ViewPager2.class.getDeclaredField("mRecyclerView");
            recyclerViewField.setAccessible(true);
            RecyclerView recyclerView = (RecyclerView) recyclerViewField.get(viewPager);
            recyclerView.setItemAnimator(null);
        } catch (Exception e) {
            e.printStackTrace();
        }

        // 监听页面切换，更新底部按钮状态
        viewPager.registerOnPageChangeCallback(new ViewPager2.OnPageChangeCallback() {
            @Override
            public void onPageSelected(int position) {
				if (AppConfig.getCurrentPage(MainActivity.this)==position){
					return;
				}else {
					AppConfig.setCurrentPage(MainActivity.this,position);
					handleTorchByPage(position);
                	updateButtonState(position);
					}
            }
        });
    }
	
	private void handleTorchByPage(int currentPage){
		switch (currentPage) {
			case 0:
				LightToolUtil.turnOn(MainActivity.this); 
				VibrateUtil.vibrateLight(MainActivity.this);
				break;
            case 1: 
				LightToolUtil.turnOff(MainActivity.this);
				VibrateUtil.vibrateLight(MainActivity.this);
				break;
            case 2: 
				LightToolUtil.startBlink(MainActivity.this, 500); 
				VibrateUtil.vibrateLight(MainActivity.this);
				break;
        }
	}

   private void setupClickListeners() {
        btnOpen.setOnClickListener(v -> {
            viewPager.setCurrentItem(PAGE_OPEN, false);
			updateButtonState(PAGE_OPEN);
            //switchLightState(PAGE_OPEN);
			LightToolUtil.turnOn(this);
			VibrateUtil.vibrateLight(MainActivity.this);
		});
        btnBlink.setOnClickListener(v -> {
            viewPager.setCurrentItem(PAGE_BLINK, false);
			updateButtonState(PAGE_BLINK);
			//switchLightState(PAGE_BLINK);
			LightToolUtil.startBlink(this, 500);
			VibrateUtil.vibrateLight(MainActivity.this);
		});
		
        btnPause.setOnClickListener(v -> {
            viewPager.setCurrentItem(PAGE_PAUSE, false);
			updateButtonState(PAGE_PAUSE);
			//switchLightState(PAGE_PAUSE);
			LightToolUtil.turnOff(this);
			VibrateUtil.vibrateLight(MainActivity.this);
        });
		
		// 正确写法1：使用 btnMore 作为锚点
		btnMore.setOnClickListener(v -> {
			new PopupMenuUtil(MainActivity.this)
					.addOption(R.drawable.ic_setting, getString(R.string.setting), view -> {
						// 核心修复：使用 requireContext() 获取 Activity 上下文
						startActivity(new Intent(MainActivity.this, SettingActivity.class));
					})
					.addOption(R.drawable.logo, getString(R.string.about_soft), view -> {
						startActivity(new Intent(MainActivity.this, AboutAppActivity.class));
					})
            		.addOption(R.drawable.ic_support, getString(R.string.support_author), view -> {
						// 核心修复：使用 requireContext() 获取 Activity 上下文
						startActivity(new Intent(MainActivity.this, SupportAuthorActivity.class));
					})
					.addOption(R.drawable.ic_exit, getString(R.string.app_exit), view -> {
						exitApp();
					})
            		.show(btnMore); // 这里直接用 btnMore 作为锚点
			});
    	}
	

	
	//按钮图标状态
    private void updateButtonState(int currentPage) {
        boolean isOpenActive = (currentPage == PAGE_OPEN);
        boolean isBlinkActive = (currentPage == PAGE_BLINK);
		boolean isPauseActive = (currentPage == PAGE_PAUSE);

        ivOpen.setImageResource(isOpenActive ? R.drawable.ic_open_active : R.drawable.ic_open_normal);
        tvOpen.setTextColor(getColor(isOpenActive ? R.color.btn_text_active : R.color.btn_text_normal));

        ivBlink.setImageResource(isBlinkActive ? R.drawable.ic_blink_active : R.drawable.ic_blink_normal);
        tvBlink.setTextColor(getColor(isBlinkActive ? R.color.btn_text_active : R.color.btn_text_normal));
		
		ivPause.setImageResource(isPauseActive ? R.drawable.ic_pause_active : R.drawable.ic_pause_normal);
        tvPause.setTextColor(getColor(isPauseActive ? R.color.btn_text_active : R.color.btn_text_normal));
		return;
    }
	
	// ================== 语言切换后：恢复页面 + 按钮高亮 + 手电筒 ==================
    private void restoreAllState() {
		int currentPage = AppConfig.getCurrentPage(this);
		viewPager.setCurrentItem(currentPage, false);
		switch (currentPage) {
           case PAGE_OPEN:
				LightToolUtil.turnOn(MainActivity.this);
        		updateButtonState(PAGE_OPEN);
				break;
		   case PAGE_PAUSE:
				LightToolUtil.turnOff(MainActivity.this);
        		updateButtonState(PAGE_PAUSE);
				break;
           case PAGE_BLINK:
				LightToolUtil.startBlink(MainActivity.this, 500);
        		updateButtonState(PAGE_BLINK);
				break;
       }
    }
	
	/**
    * 业务逻辑初始化（权限通过后执行）
    */
    private void initBusinessLogic() {
		if (mIsBusinessInited) {
             // 已经初始化过，只恢复状态，不再重复绑监听
             restoreAllState();
             return;
         }
         // 1. 初始化 Fragment（只一次）
         setupViewPager();
         // 2. 设置所有点击事件（只一次）
         setupClickListeners();
         // 3. 恢复状态
         restoreAllState();
         // 标记已初始化
         mIsBusinessInited = true;
    }
	
	
	// ================== 语言切换回调（BaseActivity 里的） ==================
	@Override
    protected void onLanguageChanged() {
        // 语言切换后，重新恢复全部状态
        restoreAllState();
    }
	
	@Override
    protected void onDestroy() {
        super.onDestroy();
        // 释放所有资源，避免内存泄漏
        LightToolUtil.release();
    }
	
	/**
    * 完全退出App，结束进程
    */
    private void exitApp() {
        // 1. 关闭所有Activity
        finishAffinity();
        // 2. 结束App进程
        android.os.Process.killProcess(android.os.Process.myPid());
        // 3. 退出VM（可选，更彻底）
        System.exit(0);
    }
	
	@Override
    protected void onResume() {
        super.onResume();
        checkPermission();
    }
	
	private void checkPermission() {
         boolean hasCamera = hasCameraPermission();
         boolean hasNotify = hasNotificationPermission();
         if (hasCamera && hasNotify) {
             PermissionDialogUtil.dismiss();
			 // 权限全给了 → 正常走逻辑
			initBusinessLogic();
         } else {
             PermissionDialogUtil.showPermissionDialog(this, hasCamera, hasNotify);
         }
     }
     // 相机权限
     private boolean hasCameraPermission() {
         return checkSelfPermission(android.Manifest.permission.CAMERA)
                 == getPackageManager().PERMISSION_GRANTED;
     }
     // 通知权限
     private boolean hasNotificationPermission() {
         if (Build.VERSION.SDK_INT >= 33) {
             return checkSelfPermission("android.permission.POST_NOTIFICATIONS")
                     == getPackageManager().PERMISSION_GRANTED;
         } else {
             return true;
         }
     }

}