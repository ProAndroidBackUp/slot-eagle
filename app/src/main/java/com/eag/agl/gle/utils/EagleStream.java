package com.eag.agl.gle.utils;

import androidx.annotation.Nullable;

import com.orhanobut.logger.Logger;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
public class EagleStream {

    /**
     * 关闭输入流
     *
     * @param inputStream 输入流
     */
    public static void closeInputStream(@Nullable InputStream inputStream) {
        try {
            if (inputStream != null) {
                inputStream.close();
            }
        } catch (IOException e) {
            Logger.e(e, "关闭输入流失败");
        }
    }

    /**
     * 关闭输出流
     *
     * @param outputStream 输入流
     */
    public static void closeOutputStream(@Nullable OutputStream outputStream) {
        try {
            if (outputStream != null) {
                outputStream.close();
            }
        } catch (IOException e) {
            Logger.e(e, "关闭输出流失败");
        }
    }
}
