package com.chery.viewpager2transfer;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffXfermode;
import android.graphics.RectF;
import android.os.Build;
import android.renderscript.Allocation;
import android.renderscript.Element;
import android.renderscript.RenderScript;
import android.renderscript.ScriptIntrinsicBlur;

public class BlurUtils {
    // 最大模糊半径（RenderScript 最大支持25）
    private static final float MAX_BLUR_RADIUS = 25f;

    /**
     * 生成模糊后的Bitmap
     * @param context 上下文
     * @param source 原Bitmap
     * @param blurRatio 模糊比例（0~1，0=无模糊，1=最大模糊）
     * @return 模糊后的Bitmap
     */
    public static Bitmap getBlurBitmap(Context context, Bitmap source, float blurRatio) {
        if (source == null || blurRatio <= 0f) {
            return source;
        }
        // 限制模糊比例范围
        blurRatio = Math.min(blurRatio, 1f);
        float blurRadius = blurRatio * MAX_BLUR_RADIUS;

        // 创建RenderScript
        RenderScript rs = RenderScript.create(context);
        Allocation input = Allocation.createFromBitmap(rs, source);
        Allocation output = Allocation.createTyped(rs, input.getType());
        ScriptIntrinsicBlur blurScript = ScriptIntrinsicBlur.create(rs, Element.U8_4(rs));
        blurScript.setRadius(blurRadius);
        blurScript.setInput(input);
        blurScript.forEach(output);

        // 生成模糊Bitmap
        Bitmap blurredBitmap = Bitmap.createBitmap(source.getWidth(), source.getHeight(), source.getConfig());
        output.copyTo(blurredBitmap);

        // 释放资源
        input.destroy();
        output.destroy();
        blurScript.destroy();
        rs.destroy();

        return blurredBitmap;
    }

    /**
     * 混合原Bitmap和模糊Bitmap（实现“边缘模糊，中心清晰”）
     * @param source 原Bitmap
     * @param blurredBitmap 模糊Bitmap
     * @param blurProgress 模糊进度（0~1，1=完全模糊）
     * @return 混合后的Bitmap
     */
    public static Bitmap mixBlurAndSource(Bitmap source, Bitmap blurredBitmap, float blurProgress) {
        if (source == null || blurredBitmap == null) {
            return source;
        }
        Bitmap result = Bitmap.createBitmap(source.getWidth(), source.getHeight(), source.getConfig());
        Canvas canvas = new Canvas(result);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

        // 先画模糊图
        canvas.drawBitmap(blurredBitmap, 0, 0, paint);

        // 画原图（根据进度裁剪，实现渐变模糊）
        paint.setXfermode(new PorterDuffXfermode(PorterDuff.Mode.SRC_IN));
        float clearWidth = source.getWidth() * (1 - blurProgress);
        RectF clearRect = new RectF(0, 0, clearWidth, source.getHeight());
        canvas.drawRect(clearRect, paint);
        paint.setXfermode(null);

        return result;
    }
}