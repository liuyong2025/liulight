package com.app.liulight.fragment;

import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.ViewGroup;
import android.widget.TextView;
import android.view.LayoutInflater;
import android.view.View;
import androidx.fragment.app.Fragment;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import com.app.liulight.R;

public class FragmentTwo extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
		// 加载 XML 布局：第三个参数设为 false，避免布局被自动添加到 container
		View rootView = inflater.inflate(R.layout.fragment_flashpause, container, false);
		
        return rootView;
    }
}