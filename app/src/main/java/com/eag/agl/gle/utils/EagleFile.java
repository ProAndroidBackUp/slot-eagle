package com.eag.agl.gle.utils;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.text.TextUtils;
import android.util.Base64;

import com.orhanobut.logger.Logger;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
public class EagleFile {

    /**
     * 保存位图到应用缓存目录
     *
     * @param context  上下文
     * @param bitmap   位图
     * @param fileName 位图保存文件名
     *
     * @return 是否保存成功
     */
    public static boolean saveBitmapToCacheDir(Context context, Bitmap bitmap, String fileName) {
        // 保存到内部目录
        File dir = new File(context.getExternalCacheDir(), "images");
        if (!dir.exists()) {
            boolean suc = dir.mkdirs();
            if (!suc) {
                Logger.e("保存位图失败：应用图片缓存创建目录失败: %s", dir.getAbsolutePath());
                return false;
            }
        }

        File file = new File(dir, fileName);
        FileOutputStream fileOutputStream = null;
        try {
            fileOutputStream = new FileOutputStream(file);
            return bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fileOutputStream);
        } catch (Exception e) {
            Logger.e(e, "");
            return false;
        } finally {
            EagleStream.closeOutputStream(fileOutputStream);
        }
    }

    /**
     * 将位图保存到指定文件
     *
     * @param bitmap 位图
     * @param file   输出文件
     *
     * @return 是否保存成功
     */
    public static boolean saveBitmapToCacheDir(Bitmap bitmap, File file) {
        FileOutputStream fileOutputStream = null;
        try {
            fileOutputStream = new FileOutputStream(file);
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, fileOutputStream);
            return true;
        } catch (Exception e) {
            Logger.e(e, "");
            return false;
        } finally {
            EagleStream.closeOutputStream(fileOutputStream);
        }
    }

    /**
     * 从文件中获取位图的Base64编码
     *
     * @param filePath 位图路径
     *
     * @return base64编码
     */
    public static String getBitmapBase64(String filePath) {
        if (TextUtils.isEmpty(filePath)) {
            Logger.e("路径为空 %s", filePath);
            return null;
        }
        File file = new File(filePath);
        if (!file.exists()) {
            Logger.e("路径不存在文件 %s", filePath);
            return null;
        }

        String result = null;
        FileInputStream fis = null;
        ByteArrayOutputStream baos = null;
        try {
            fis = new FileInputStream(file);
            Bitmap bitmap = BitmapFactory.decodeStream(fis);
            baos = new ByteArrayOutputStream();
            bitmap.compress(Bitmap.CompressFormat.JPEG, 80, baos);
            byte[] bytes = baos.toByteArray();
            result = Base64.encodeToString(bytes, Base64.NO_WRAP);
            Logger.e("位图文件路径: %s\n位图Base64: %s", filePath, result);
        } catch (Exception e) {
            Logger.e(e, "");
        } finally {
            EagleStream.closeInputStream(fis);
            EagleStream.closeOutputStream(baos);
        }
        return result;
    }
}
