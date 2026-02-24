package com.app.liulight.liuxutils;

import android.content.ContentValues;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.Rect;
import android.graphics.RectF;
import android.net.Uri;
import android.os.Build;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.util.Log;

import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.google.zxing.qrcode.decoder.ErrorCorrectionLevel;

import java.io.OutputStream;
import java.util.EnumMap;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ZXingAsyncBaseUtil {
	private static final String TAG = "ZXingAsyncBaseUtil";

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();
    private static final Handler mainHandler = new Handler(Looper.getMainLooper());

    private static final int DEFAULT_FG = 0xFF000000;
    private static final int DEFAULT_BG = 0xFFFFFFFF;

    // ====================== 对外生成接口 ======================

    /**
     * 生成纯方形二维码
     */
    public static void generateQR(String content, int size, int fgColor, int bgColor, OnGenerateListener listener) {
        executor.execute(() -> {
            final Bitmap[] result = {null};
            final Exception[] ex = {null};
            try {
                result[0] = createQRBitmap(content, size, fgColor, bgColor);
            } catch (Exception e) {
                ex[0] = e;
            }
            mainHandler.post(() -> {
                if (ex[0] != null) listener.onFail(ex[0]);
                else listener.onSuccess(result[0]);
            });
        });
    }

    /**
     * 生成带Logo方形二维码
     */
    public static void generateQRWithLogo(String content, int size, int fgColor, int bgColor, Bitmap logo, OnGenerateListener listener) {
        executor.execute(() -> {
            final Bitmap[] result = {null};
            final Exception[] ex = {null};
            try {
                Bitmap qr = createQRBitmap(content, size, fgColor, bgColor);
                result[0] = addLogo(qr, logo, size, false);
                qr.recycle();
            } catch (Exception e) {
                ex[0] = e;
            }
            mainHandler.post(() -> {
                if (ex[0] != null) listener.onFail(ex[0]);
                else listener.onSuccess(result[0]);
            });
        });
    }

    /**
     * 生成带圆角Logo方形二维码
     */
    public static void generateQRWithRoundLogo(String content, int size, int fgColor, int bgColor, Bitmap logo, OnGenerateListener listener) {
        executor.execute(() -> {
            final Bitmap[] result = {null};
            final Exception[] ex = {null};
            try {
                Bitmap qr = createQRBitmap(content, size, fgColor, bgColor);
                result[0] = addLogo(qr, logo, size, true);
                qr.recycle();
            } catch (Exception e) {
                ex[0] = e;
            }
            mainHandler.post(() -> {
                if (ex[0] != null) listener.onFail(ex[0]);
                else listener.onSuccess(result[0]);
            });
        });
    }
	
	// ====================== 生成【圆角】带 方形Logo 二维码（纯异步） ======================
	public static void generateRoundQRCodeWithLogo(String content, int size, Bitmap logo, int radiusDp, OnGenerateListener listener) {
	   executor.execute(() -> {
        Bitmap qrBitmap = null;
        Exception exception = null;

        try {
            // 1. 先生成普通二维码
            Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
            hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
            hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
            hints.put(EncodeHintType.MARGIN, 1);

            BitMatrix matrix = new MultiFormatWriter().encode(
                    content,
                    BarcodeFormat.QR_CODE,
                    size,
                    size,
                    hints
            );

            int[] pixels = new int[size * size];
            for (int y = 0; y < size; y++) {
                for (int x = 0; x < size; x++) {
                    pixels[y * size + x] = matrix.get(x, y) ? 0xFF000000 : 0xFFFFFFFF;
                }
            }

            qrBitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
            qrBitmap.setPixels(pixels, 0, size, 0, 0, size, size);

            // 2. 添加 Logo
            if (logo != null) {
                int logoSize = size / 5;
                Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true);
                Canvas canvas = new Canvas(qrBitmap);
                Paint paint = new Paint();
                paint.setAntiAlias(true);
                int left = (size - logoSize) / 2;
                int top = (size - logoSize) / 2;
                canvas.drawBitmap(scaledLogo, left, top, paint);
            }

            // 3. 关键：把二维码 Bitmap 裁成圆角
            Bitmap roundBitmap = getRoundQrcodeBitmap(qrBitmap, radiusDp);
            qrBitmap.recycle(); // 释放原图
            qrBitmap = roundBitmap;

        } catch (Exception e) {
            exception = e;
            Log.e(TAG, "生成圆角二维码失败", e);
        }

        Bitmap finalQrBitmap = qrBitmap;
        Exception finalException = exception;
        mainHandler.post(() -> {
            if (finalException != null) {
                listener.onFail(finalException);
            } else {
                listener.onSuccess(finalQrBitmap);
            }
        });
    });
	}

	// 二维码圆角裁剪工具方法（private，外部不可见）
	private static Bitmap getRoundQrcodeBitmap(Bitmap source, int radiusDp) {
	    int size = source.getWidth();
	    Bitmap output = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
	    Canvas canvas = new Canvas(output);

	    Paint paint = new Paint();
	    paint.setAntiAlias(true);
	    Rect rect = new Rect(0, 0, size, size);

	    canvas.drawRoundRect(0, 0, size, size, radiusDp, radiusDp, paint);
	    paint.setXfermode(new android.graphics.PorterDuffXfermode(android.graphics.PorterDuff.Mode.SRC_IN));
	    canvas.drawBitmap(source, rect, rect, paint);

	    return output;
	}

    // ====================== 核心生成 ======================

    private static Bitmap createQRBitmap(String content, int size, int fgColor, int bgColor) throws Exception {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        hints.put(EncodeHintType.ERROR_CORRECTION, ErrorCorrectionLevel.H);
        hints.put(EncodeHintType.MARGIN, 1);

        BitMatrix matrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, size, size, hints);
        int[] pixels = new int[size * size];
        for (int y = 0; y < size; y++) {
            for (int x = 0; x < size; x++) {
                pixels[y * size + x] = matrix.get(x, y) ? fgColor : bgColor;
            }
        }
        Bitmap bitmap = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888);
        bitmap.setPixels(pixels, 0, size, 0, 0, size, size);
        return bitmap;
    }

    // ====================== 按照bool条件绘制Logo圆角或者方形 ======================

    private static Bitmap addLogo(Bitmap qr, Bitmap logo, int size, boolean roundLogo) {
        if (logo == null || logo.isRecycled()) return qr.copy(qr.getConfig(), true);

        Bitmap out = qr.copy(Bitmap.Config.ARGB_8888, true);
        Canvas canvas = new Canvas(out);
        int logoSize = size / 5;
        Bitmap scaled = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true);
        Bitmap drawLogo = roundLogo ? getRoundLogoBitmap(scaled, logoSize / 8) : scaled;

        int left = (size - drawLogo.getWidth()) / 2;
        int top = (size - drawLogo.getHeight()) / 2;
        canvas.drawBitmap(drawLogo, left, top, new Paint(Paint.ANTI_ALIAS_FLAG));

        scaled.recycle();
        if (roundLogo) drawLogo.recycle();
        return out;
    }
	
	//圆角logo处理
    private static Bitmap getRoundLogoBitmap(Bitmap source, int radius) {
        Bitmap out = Bitmap.createBitmap(source.getWidth(), source.getHeight(), Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        RectF rectF = new RectF(0, 0, source.getWidth(), source.getHeight());
        canvas.drawRoundRect(rectF, radius, radius, paint);
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        canvas.drawBitmap(source, 0, 0, paint);
        return out;
    }
	//=========================
	
	// 【新增】带自定义颜色Logo背景 + 可选圆角Logo
     public static void generateQRWithLogoBg(String content, int size, int fgColor, int bgColor,
                                            Bitmap logo, int logoBgColor, boolean roundLogo, OnGenerateListener listener) {
         executor.execute(() -> {
             final Bitmap[] result = {null};
             final Exception[] ex = {null};
             try {
                 Bitmap qr = createQRBitmap(content, size, fgColor, bgColor);
                 result[0] = addRoundLogoWithRectBg(qr, logo, size, logoBgColor, roundLogo);
                 qr.recycle();
             } catch (Exception e) {
                 ex[0] = e;
             }
             mainHandler.post(() -> {
                 if (ex[0] != null) listener.onFail(ex[0]);
                 else listener.onSuccess(result[0]);
             });
         });
     }
	
	//带圆角背景色的圆角logo绘制	
	private static Bitmap addRoundLogoWithRoundBg(Bitmap qr, Bitmap logo, int size, int logoBgColor, boolean roundLogo) {
         if (logo == null || logo.isRecycled()) return qr.copy(qr.getConfig(), true);
         Bitmap out = qr.copy(Bitmap.Config.ARGB_8888, true);
         Canvas canvas = new Canvas(out);
         Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
         // Logo尺寸与内边距
         int logoSize = size / 5;
         int padding = logoSize / 10;
         int bgTotalSize = logoSize + 2 * padding;
         // 绘制Logo背景圆角矩形
         float left = (size - bgTotalSize) / 2f;
         float top = (size - bgTotalSize) / 2f;
         RectF bgRect = new RectF(left, top, left + bgTotalSize, top + bgTotalSize);
         paint.setColor(logoBgColor);
         canvas.drawRoundRect(bgRect, padding * 2, padding * 2, paint);
         // 缩放并处理Logo圆角
         Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true);
         Bitmap drawLogo = roundLogo ? getRoundLogoBitmap(scaledLogo, logoSize / 8) : scaledLogo;
         // 绘制Logo到背景中心
         float logoLeft = left + padding;
         float logoTop = top + padding;
         canvas.drawBitmap(drawLogo, logoLeft, logoTop, paint);
         // 回收临时Bitmap
         scaledLogo.recycle();
         if (roundLogo) drawLogo.recycle();
         return out;
	}	
	
	//带直角背景色的圆角logo绘制	
	private static Bitmap addRoundLogoWithRectBg(Bitmap qr, Bitmap logo, int size, int logoBgColor, boolean roundLogo) {
         if (logo == null || logo.isRecycled()) return qr.copy(qr.getConfig(), true);
         Bitmap out = qr.copy(Bitmap.Config.ARGB_8888, true);
         Canvas canvas = new Canvas(out);
         Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
         // Logo尺寸与内边距
         int logoSize = size / 5;
         int padding = logoSize / 10;
         int bgTotalSize = logoSize + 2 * padding;
         // 绘制Logo背景圆角矩形
         float left = (size - bgTotalSize) / 2f;
         float top = (size - bgTotalSize) / 2f;
         RectF bgRect = new RectF(left, top, left + bgTotalSize, top + bgTotalSize);
         paint.setColor(logoBgColor);
         // 👇 这里换成 drawRect，无圆角
		 canvas.drawRect(bgRect, paint);
         // 缩放并处理Logo圆角
         Bitmap scaledLogo = Bitmap.createScaledBitmap(logo, logoSize, logoSize, true);
         Bitmap drawLogo = roundLogo ? getRoundLogoBitmap(scaledLogo, logoSize / 8) : scaledLogo;
         // 绘制Logo到背景中心
         float logoLeft = left + padding;
         float logoTop = top + padding;
         canvas.drawBitmap(drawLogo, logoLeft, logoTop, paint);
         // 回收临时Bitmap
         scaledLogo.recycle();
         if (roundLogo) drawLogo.recycle();
         return out;
	}

    // ====================== 保存相册 ======================

    public static void saveToGallery(Context context, Bitmap bitmap, OnSaveListener listener) {
        executor.execute(() -> {
            final boolean[] success = {false};
            final Uri[] uri = {null};
            final String[] err = {null};

            try {
                if (bitmap == null || bitmap.isRecycled()) throw new Exception("bitmap invalid");
                ContentValues values = new ContentValues();
                values.put(MediaStore.Images.Media.MIME_TYPE, "image/png");
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    values.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/QRCode");
                }
                values.put(MediaStore.Images.Media.DISPLAY_NAME, "QR_" + System.currentTimeMillis() + ".png");
                Uri insertUri = context.getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values);
                if (insertUri != null) {
                    OutputStream os = context.getContentResolver().openOutputStream(insertUri);
                    bitmap.compress(Bitmap.CompressFormat.PNG, 100, os);
                    os.close();
                    success[0] = true;
                    uri[0] = insertUri;
                }
            } catch (Exception e) {
                err[0] = e.getMessage();
            }

            mainHandler.post(() -> {
                if (success[0]) listener.onSuccess(uri[0]);
                else listener.onFail(err[0]);
            });
        });
    }

    // ====================== 回调接口 ======================

    public interface OnGenerateListener {
        void onSuccess(Bitmap bitmap);
        void onFail(Exception e);
    }

    public interface OnSaveListener {
        void onSuccess(Uri uri);
        void onFail(String err);
    }
}
