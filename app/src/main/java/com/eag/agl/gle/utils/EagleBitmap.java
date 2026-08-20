package com.eag.agl.gle.utils;

import android.content.ContentResolver;
import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.util.Base64;

import com.orhanobut.logger.Logger;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
public class EagleBitmap {

    /**
     * 从指定uri中获取压缩位图
     *
     * @param uri       uri
     * @param maxWidth  压缩后的位图的最大宽度
     * @param maxHeight 压缩后的位图的最大高度
     *
     * @return 压缩后的位图
     */
    public static Bitmap getCompressedBitmap(Context context, Uri uri, int maxWidth, int maxHeight) {
        ContentResolver resolver = context.getContentResolver();
        if (resolver == null) {
            return null;
        }

        // 解析图片的周边信息（宽高）
        BitmapFactory.Options options = new BitmapFactory.Options();
        InputStream is = null;
        try {
            is = resolver.openInputStream(uri);
            options.inJustDecodeBounds = true;
            BitmapFactory.decodeStream(is, null, options);
        } catch (Exception e) {
            Logger.e(e, "");
        } finally {
            EagleStream.closeInputStream(is);
        }

        // 根据最大宽高，计算图片采样率
        options.inSampleSize = calculateInSampleSize(options, maxWidth, maxHeight);

        // 重新读取完整图片信息并压缩
        Bitmap bitmap = null;
        try {
            is = resolver.openInputStream(uri);
            options.inJustDecodeBounds = false;
            bitmap = BitmapFactory.decodeStream(is, null, options);
        } catch (Exception e) {
            Logger.e(e, "");
        } finally {
            EagleStream.closeInputStream(is);
        }
        return bitmap;
    }

    /**
     * 计算位图采样率（必须是2的幂）
     *
     * @param options   位图属性
     * @param maxWidth  压缩后位图最大宽度
     * @param maxHeight 压缩后位图最大高度
     *
     * @return 采样率（必须是2的幂）
     */
    public static int calculateInSampleSize(BitmapFactory.Options options, int maxWidth, int maxHeight) {
        final int bmWidth = options.outWidth;
        final int bmHeight = options.outHeight;
        int inSampleSize = 1;
        while ((bmWidth / inSampleSize) > maxWidth || (bmHeight / inSampleSize) > maxHeight) {
            inSampleSize *= 2;
        }
        Logger.i("原始位图宽高: %dx%d, 最大宽高: %dx%d, 压缩率: %d, 压缩后宽高: %dx%d", bmWidth, bmHeight, maxWidth, maxHeight, inSampleSize, bmWidth / inSampleSize, bmHeight / inSampleSize);
        return inSampleSize;
    }

    /**
     * 从文件中获取位图的Base64编码
     *
     * @param bitmap 位图
     *
     * @return base64编码
     */
    public static String bitmap2Base64(Bitmap bitmap) {
        String result = null;
        ByteArrayOutputStream baos = null;
        try {
            baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] bytes = baos.toByteArray();
            result = Base64.encodeToString(bytes, Base64.NO_WRAP);
        } catch (Exception e) {
            Logger.e(e, "");
        } finally {
            EagleStream.closeOutputStream(baos);
        }
        Logger.i("位图Base64: %s", result);
        return result;
    }

    /**
     * 释放 Bitmap
     */
    public static void recycleBitmap(Bitmap bitmap) {
        if (bitmap == null) {
            return;
        }
        if (bitmap.isRecycled()) {
            return;
        }
        bitmap.recycle();
    }
}
