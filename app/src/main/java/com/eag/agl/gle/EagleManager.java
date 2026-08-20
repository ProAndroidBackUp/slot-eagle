package com.eag.agl.gle;

import android.app.Activity;
import android.content.Context;

import androidx.annotation.Nullable;

import com.cocos.lib.CocosHelper;
import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.utils.EagleDeviceInfo;
import com.orhanobut.logger.AndroidLogAdapter;
import com.orhanobut.logger.Logger;
import com.orhanobut.logger.PrettyFormatStrategy;

public class EagleManager {

    /**
     * Application Context
     */
    private static Context sApplicationContext = null;

    /**
     * 获取 Application Context
     */
    public static Context getApplicationContext() {
        return sApplicationContext;
    }

    /**
     * 初始化
     *
     * @param context   Application Context
     * @param logEnable 是否允许输出日志
     * @param logTag    日志标签
     */
    public static void init(Context context, boolean logEnable, String logTag) {
        sApplicationContext = context.getApplicationContext();

        // 初始化日志调试
        Logger.addLogAdapter(new AndroidLogAdapter(PrettyFormatStrategy.newBuilder().showThreadInfo(false).methodCount(0).methodOffset(5).tag(logTag).build()) {
            @Override
            public boolean isLoggable(int priority, String tag) {
                return logEnable;
            }
        });

        // 初始化 AdId
        EagleDeviceInfo.initAdId(sApplicationContext);

        // 初始化 AppSetId
        EagleDeviceInfo.initAppSetId(sApplicationContext);
    }

    @Nullable
    public static Activity getActivity() {
        return GlobalObject.getActivity();
    }

    /**
     * 在游戏线程中运行
     */
    public static void runOnGameThread(Runnable runnable) {
        CocosHelper.runOnGameThread(runnable);
    }

    /**
     * 在UI线程中运行
     */
    public static void runOnUiThread(Runnable runnable) {
        Activity activity = getActivity();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(runnable);
    }
}
