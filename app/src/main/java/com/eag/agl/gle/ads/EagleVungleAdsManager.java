package com.eag.agl.gle.ads;

import android.content.Context;

import androidx.annotation.NonNull;

import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.md.EagleBridge;
import com.orhanobut.logger.Logger;
import com.vungle.ads.InitializationListener;
import com.vungle.ads.VungleAds;
import com.vungle.ads.VungleError;

public class EagleVungleAdsManager {
    private final static String onAdInitSuc = "Ads.onAdInitSuc";
    private final static String onAdInitFailed = "Ads.onAdInitFailed";

    public static void init(Context context, String appId) {
        InitializationListener listener = new InitializationListener() {
            @Override
            public void onSuccess() {
                if (BuildConfig.DEBUG) {
                    Logger.i("Vungle Ads: init onSuccess()");
                }
                EagleBridge.dispatchEventToScript(onAdInitSuc);
            }

            @Override
            public void onError(@NonNull VungleError vungleError) {
                if (BuildConfig.DEBUG) {
                    Logger.i("Vungle Ads: init onError():" + vungleError.getErrorMessage());
                }
                EagleBridge.dispatchEventToScript(onAdInitFailed);
            }
        };
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle Ads: init with appid: %s", appId);
        }
        VungleAds.init(context, appId, listener);
    }
}
