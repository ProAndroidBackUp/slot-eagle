package com.eag.agl.gle.af;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.text.TextUtils;

import com.appsflyer.AppsFlyerLib;
import com.appsflyer.share.AppsFlyerConversionListener;
import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.eag.agl.gle.utils.EagleLocalStorage;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

import java.util.Map;

public class EagleAFManager {

    private static Context sApplicationContext = null;

    private static Activity sActivity = null;

    /**
     * 初始化
     *
     * @param context   上下文
     * @param debug     是否开启调试模式
     * @param appDevKey AF 开发者 Key
     */
    public static void init(Context context, boolean debug, String appDevKey) {
        long start = System.currentTimeMillis();
        AppsFlyerConversionListener conversionDataListener = new AppsFlyerConversionListener() {

            @Override
            public void onConversionDataSuccess(Map<String, Object> map) {
                // 输出日志
                if (BuildConfig.DEBUG) {
                    StringBuilder sb = new StringBuilder();
                    for (String attrName : map.keySet()) {
                        sb.append(attrName).append(": ").append(map.get(attrName)).append("\n");
                    }
                    Logger.i("AppsFlyer: onConversionDataSuccess.\n\n%s", sb.toString());
                }

                // 获取 Source 参数
                String source = "";
                try {
                    Object afStatuesObj = map.get("af_status");
                    if (afStatuesObj != null) {
                        String afStatues = afStatuesObj.toString();
                        if (afStatues.equalsIgnoreCase("organic")) {
                            // 自然安装
                            source = afStatues;
                        } else if (afStatues.equalsIgnoreCase("non-organic")) {
                            // 非自然安装
                            Object mediaSource = map.get("media_source");
                            if (mediaSource != null) {
                                source = mediaSource.toString();
                            }
                        }
                    }
                } catch (Throwable e) {
                    Logger.e(e, "");
                } finally {
                    setSource(source);
                }

                // 获取 Campaign 参数
                String campaign = "";
                try {
                    Object campaignObj = map.get("campaign");
                    if (campaignObj != null) {
                        campaign = campaignObj.toString();
                    }
                } catch (Throwable e) {
                    Logger.e(e, "");
                } finally {
                    setCampaign(campaign);
                }

                // 保存整份归因数据
                try {
                    JSONObject json = new JSONObject();
                    for (String key : map.keySet()) {
                        try {
                            Object value = map.get(key);
                            if (value != null) {
                                json.put(key, value.toString());
                            }
                        } catch (Exception e) {
                            Logger.e(e, "");
                        }
                    }
                    setConversionData(json.toString());
                } catch (Throwable e) {
                    Logger.e(e, "");
                }

                // 埋点统计参数
                Bundle bundle = new Bundle();
                if (!map.isEmpty()) {
                    for (String attrName : map.keySet()) {
                        Object value = map.get(attrName);
                        if (value == null) {
                            bundle.putString(attrName, "");
                        } else {
                            bundle.putString(attrName, value.toString());
                        }
                    }
                }
                long cost = System.currentTimeMillis() - start;
                bundle.putLong("cost", cost);

                // 埋点统计: 每次归因回到都上报的事件
                logEvent(Report.OnConversionDataSuccess, bundle);

                // 回调TS
                EagleBridge.dispatchEventToScript(Engine.OnConversionDataSuccess);
            }

            @Override
            public void onConversionDataFail(String s) {
                if (BuildConfig.DEBUG) {
                    Logger.w("AppsFlyer: onConversionDataFail: %s", s);
                }

                // 埋点统计
                Bundle bundle = new Bundle();
                bundle.putString("msg", s);
                logEvent(Report.OnConversionDataFail, bundle);

                // 回调TS
                EagleBridge.dispatchEventToScript(Engine.OnConversionDataFail);
            }
        };
        sApplicationContext = context.getApplicationContext();

        sActivity = GlobalObject.getActivity();

        // 设置调试模式
        AppsFlyerLib.getInstance().setDebugLog(debug);

        // 初始化配置
        AppsFlyerLib.getInstance().init(appDevKey, conversionDataListener, sApplicationContext);

        // 从启动器收集数据
        AppsFlyerLib.getInstance().collectDataFromLauncherActivity(sActivity);

        // 注册session监听
        AppsFlyerLib.getInstance().registerSessionReadyListener(() -> {
            // 开始归因
            AppsFlyerLib.getInstance().start();
        });
    }

    /**
     * 获取 AF Uid
     *
     * @return e.g. 1675837038766-244275884293361272
     */
    public static String getAppsFlyerUid() {
        return sApplicationContext == null ? "" : AppsFlyerLib.getInstance().getAppsFlyerUID(sApplicationContext);
    }

    /**
     * 获取整份归因数据JSON字符串
     */
    public static String getConversionData() {
        return EagleLocalStorage.get(Cache.KeyConversionData, "");
    }

    public static void setConversionData(String jsonString) {
        EagleLocalStorage.put(Cache.KeyConversionData, jsonString);
    }

    /**
     * 获取归因渠道
     *
     * @return e.g. Facebook Ads
     */
    public static String getSource() {
        return EagleLocalStorage.get(Cache.KeySource, "");
    }

    public static void setSource(String source) {
        EagleLocalStorage.put(Cache.KeySource, source);
    }

    /**
     * 获取子渠道/ 战役
     *
     * @return e.g. xxx
     */
    public static String getCampaign() {
        return EagleLocalStorage.get(Cache.KeyCampaign, "");
    }

    public static void setCampaign(String campaign) {
        EagleLocalStorage.put(Cache.KeyCampaign, campaign);
    }

    public static void logEvent(String eventName, String jsonStr) {
        if (sApplicationContext == null) {
            return;
        }
        AppsFlyerLib.getInstance().logEvent(sApplicationContext, eventName, TextUtils.isEmpty(jsonStr) ? null : EagleJsonTool.jsonToMap(jsonStr));
    }

    public static void logEvent(String eventName, Bundle bundle) {
        if (sApplicationContext == null) {
            return;
        }
        AppsFlyerLib.getInstance().logEvent(sApplicationContext, eventName, EagleJsonTool.bundleToMap(bundle));
    }

    final static class Cache {

        final static String KeySource = "af_sou_eagle";

        final static String KeyCampaign = "af_cam_eagle";

        final static String KeyConversionData = "af_con_eagle";
    }

    final static class Report {

        final static String OnConversionDataSuccess = "af_on_conv_success";

        final static String OnConversionDataFail = "af_on_conv_err";
    }

    final static class Engine {

        final static String OnConversionDataSuccess = "AppsFlyerEvent.OnConversionDataSuccess";

        final static String OnConversionDataFail = "AppsFlyerEvent.OnConversionDataFail";
    }
}
