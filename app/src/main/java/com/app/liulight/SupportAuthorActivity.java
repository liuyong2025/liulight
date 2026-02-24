package com.app.liulight;

import android.os.Bundle;
import android.widget.TextView;
import com.app.liulight.BaseActivity;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.app.liulight.liuxutils.ZXingAsyncBaseUtil;
import com.app.liulight.R;

public class SupportAuthorActivity extends BaseActivity{
	private ImageView ivQr;
	private TextView tvSupportBack;
	private Bitmap currentQrBitmap;
	@Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_support_author);
		tvSupportBack = findViewById(R.id.tv_support_back);
		ivQr = findViewById(R.id.iv_qr);
		generateRoundQR();
		tvSupportBack.setOnClickListener(new View.OnClickListener() {
             @Override
             public void onClick(View v) {
                 // 返回上一个页面
                 finish();
             }
         });
		
    }
	
	private void generateRoundQR() {
    	String content = "wxp://f2f0qhXc74Y-LPGIXmYFJWEMbifH8qXE6WszrdTdhV5p14k";
		int size = 280;
		// 圆角 30px（你可以改）
		int radiusPx = 30;
        // 1. 配置颜色
		// 浅灰色色前景（可自己改）
		//int foregroundColor = 0xFF666666;
		int foregroundColor = getResources().getColor(R.color.white);
		// 背景 = 透明
		//int backgroundColor = 0x00000000; // 或 android.graphics.Color.TRANSPARENT
		int backgroundColor = getResources().getColor(R.color.color_light_gray);
		// 2. 你的 Logo（这里用应用图标示例）
		Bitmap logo = BitmapFactory.decodeResource(getResources(), R.drawable.contact);
		// 3. 调用你要的方法：圆角定位点 + 圆角Logo + 自定义颜色
		//ZXingAsyncBaseUtil.generateQRWithRoundLogo(
		ZXingAsyncBaseUtil.generateQRWithLogoBg(
		content, // 二维码内容
		size,                     // 二维码
		foregroundColor,         // 深绿前景
		backgroundColor,         // 透明背景
		logo,
		backgroundColor, 
		true,
		new ZXingAsyncBaseUtil.OnGenerateListener() {
			@Override
			public void onSuccess(Bitmap bitmap) {
				// 显示到 ImageView
				ivQr.setImageBitmap(bitmap);
				//Toast.makeText(SupportAuthorActivity.this, "生成成功（深绿+透明背景）", Toast.LENGTH_SHORT).show();
			}
			
			@Override
			public void onFail(Exception e) {
				Toast.makeText(SupportAuthorActivity.this, "生成失败：" + e.getMessage(), Toast.LENGTH_SHORT).show();
			}
		}
		);
    }
}