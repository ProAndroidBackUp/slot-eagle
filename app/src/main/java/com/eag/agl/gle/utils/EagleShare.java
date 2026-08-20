package com.eag.agl.gle.utils;

import android.content.Intent;
import android.text.TextUtils;

import com.cocos.lib.GlobalObject;
import com.orhanobut.logger.Logger;

public class EagleShare {

    /**
     * 分享文本
     *
     * @param shareTitle        分享标题
     * @param targetPackageName 可以接受分享的包名，比如 com.tencent.mobileqq 代表这次分享文本只能分享到 qq 中
     * @param shareText         分享文本
     *
     * @return true 成功触发分享 false 不能触发分享
     */
    public static boolean shareText(String shareTitle, String targetPackageName, String shareText) {
        try {
            Intent intent = new Intent();
            intent.setAction(Intent.ACTION_SEND);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
            intent.setType("text/plain");
            intent.putExtra(Intent.EXTRA_TEXT, shareText);
            if (!TextUtils.isEmpty(targetPackageName)) {
                intent.setPackage(targetPackageName);
            }
            // 创建一个 Intent 选择器，让用户选择这次发分享的接受目标
            if (TextUtils.isEmpty(shareTitle)) {
                intent = Intent.createChooser(intent, null);
            } else {
                intent = Intent.createChooser(intent, shareTitle);
            }

            // Verify the original intent will resolve to at least one activity
            if (intent.resolveActivity(GlobalObject.getActivity().getPackageManager()) != null) {
                GlobalObject.getActivity().startActivity(intent);
                return true;
            }
        } catch (Exception e) {
            Logger.e(e, "");
        }
        return false;
    }
}
