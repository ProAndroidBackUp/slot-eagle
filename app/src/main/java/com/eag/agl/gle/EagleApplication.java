package com.eag.agl.gle;

import android.app.Application;

import com.eag.agl.gle.af.EagleAFManager;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.mds.EagleAF;
import com.eag.agl.gle.mds.EagleClipboard;
import com.eag.agl.gle.mds.EagleDeviceInfo;
import com.eag.agl.gle.mds.EagleEngine;
import com.eag.agl.gle.mds.EagleGallery;
import com.eag.agl.gle.mds.EagleGameInfo;
import com.eag.agl.gle.mds.EagleIntent;
import com.eag.agl.gle.mds.EagleLifeCycle;
import com.eag.agl.gle.mds.EagleNetwork;
import com.eag.agl.gle.mds.EaglePermission;
import com.eag.agl.gle.mds.EaglePhoneInfo;
import com.eag.agl.gle.mds.EagleShare;
import com.eag.agl.gle.mds.EagleVibrator;
import com.eag.agl.gle.mds.EagleVungleAds;
import com.eag.agl.gle.mds.EagleVungleInterstitialAd;
import com.eag.agl.gle.mds.EagleVungleRewardedAd;
import com.eag.agl.gle.mds.EagleWebView;
import com.orhanobut.logger.Logger;

public class EagleApplication extends Application {

    @Override
    public void onCreate() {
        super.onCreate();

        EagleManager.init(this, BuildConfig.DEBUG | BuildConfig.enableNativeLog, "eagle");

        try {

            // AppsFlyer
            EagleBridge.register(new EagleAF());
            EagleAFManager.init(this, BuildConfig.DEBUG, BuildConfig.af_dev_key);

            // VungleAds
            EagleBridge.register(new EagleVungleAds());
            EagleBridge.register(new EagleVungleRewardedAd());
            EagleBridge.register(new EagleVungleInterstitialAd());

            // 注册默认模块引擎功能模块
            EagleBridge.register(new EagleEngine());
            EagleBridge.register(new EagleLifeCycle(this, EagleActivity.class));
            EagleBridge.register(new EagleClipboard());
            EagleBridge.register(new EagleDeviceInfo());
            EagleBridge.register(new EagleIntent());
            EagleBridge.register(new EagleNetwork());
            EagleBridge.register(new EaglePermission());
            EagleBridge.register(new EaglePhoneInfo());
            EagleBridge.register(new EagleShare());
            EagleBridge.register(new EagleVibrator());
            EagleBridge.register(new EagleWebView());
            EagleBridge.register(new EagleGameInfo());
            EagleBridge.register(new EagleGallery());
        } catch (Exception e) {
            Logger.e(e, "");
        }
    }
}
