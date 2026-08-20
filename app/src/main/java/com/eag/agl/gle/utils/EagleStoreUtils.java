package com.eag.agl.gle.utils;

import android.content.Context;
import android.content.pm.InstallSourceInfo;
import android.os.Build;

import com.orhanobut.logger.Logger;

public class EagleStoreUtils {

    /**
     * 获取安装来源
     */
    public static String getInstallSource(Context context) {
        if (context == null) {
            return "";
        }
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                // Android 11 及以上使用新 API
                InstallSourceInfo installSourceInfo = context.getPackageManager().getInstallSourceInfo(context.getPackageName());
                return installSourceInfo.getInstallingPackageName();
            } else {
                // Android 11 以下使用旧 API
                return context.getPackageManager().getInstallerPackageName(context.getPackageName());
            }
        } catch (Exception e) {
            Logger.e(e, "");
            return "";
        }
    }
}
