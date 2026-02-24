package com.app.liulight.fragment;

import android.graphics.Color;
import android.graphics.drawable.AnimationDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.app.liulight.R;

public class FragmentThree extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {

		View rootView = inflater.inflate(R.layout.fragment_flashblink, container, false);
		// 加载 XML 布局：第三个参数设为 false，避免布局被自动添加到 container
		ImageView ivFlash = rootView.findViewById(R.id.ivFlashBlink);

		// 启动闪烁
		AnimationDrawable flashAnimation = (AnimationDrawable) ivFlash.getDrawable();
		flashAnimation.start();

		// 停止闪烁（如需停止）
		// flashAnimation.stop();
		// ivFlash.setImageResource(R.drawable.ic_flashlight_off); // 恢复默认图
        return rootView;
    }
}