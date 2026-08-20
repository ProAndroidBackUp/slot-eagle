package com.eag.agl.gle.ads;

import android.app.Activity;
import android.util.SparseArray;

import androidx.annotation.NonNull;

import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;
import com.vungle.ads.AdConfig;
import com.vungle.ads.BaseAd;
import com.vungle.ads.InterstitialAd;
import com.vungle.ads.InterstitialAdListener;
import com.vungle.ads.VungleError;

import java.lang.ref.WeakReference;

public class EagleVungleInterstitialAdInstance implements InterstitialAdListener {
    private final static String onAdLoaded = "Interstitial.onAdLoaded";
    private final static String onAdFailedToLoad = "Interstitial.onAdFailedToLoad";
    private final static String onAdShow = "Interstitial.onAdShow";
    private final static String onAdClose = "Interstitial.onAdClose";

    private final static SparseArray<EagleVungleInterstitialAdInstance> sInstances = new SparseArray<>();
    private final InterstitialAd mAdInstance;
    private final String mPlacementId;
    private final WeakReference<Activity> mActivityWeakReference;
    private boolean mIsLoading = false;

    public EagleVungleInterstitialAdInstance(Activity activity, String placementId) {
        mActivityWeakReference = new WeakReference<>(activity);
        mPlacementId = placementId;
        mAdInstance = new InterstitialAd(activity, mPlacementId, new AdConfig());
        mAdInstance.setAdListener(this);
    }

    public static EagleVungleInterstitialAdInstance getInstance(Activity activity, String placementId) {
        EagleVungleInterstitialAdInstance instance;
        int id = placementId.hashCode();
        if (sInstances.indexOfKey(id) < 0) {
            instance = new EagleVungleInterstitialAdInstance(activity, placementId);
            sInstances.put(id, instance);
        } else {
            instance = sInstances.get(id);
        }
        return instance;
    }

    @Override
    public void onAdLoaded(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdLoaded. adUnitId: %s", baseAd.getPlacementId());
        }
        mIsLoading = false;
        EagleBridge.dispatchEventToScript(onAdLoaded, EagleJsonTool.newObject().put("placement_id", baseAd.getPlacementId()).build());
    }

    @Override
    public void onAdFailedToLoad(@NonNull BaseAd baseAd, @NonNull VungleError vungleError) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdFailedToLoad. adUnitId: %s, code: %d, msg: %s", baseAd.getPlacementId(), vungleError.getCode(), vungleError.getErrorMessage());
        }
        mIsLoading = false;
        EagleBridge.dispatchEventToScript(onAdFailedToLoad, EagleJsonTool.newObject().put("placement_id", baseAd.getPlacementId()).build());
    }

    @Override
    public void onAdStart(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdStart. adUnitId: %s", baseAd.getPlacementId());
        }
    }

    @Override
    public void onAdFailedToPlay(@NonNull BaseAd baseAd, @NonNull VungleError vungleError) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdFailedToPlay. adUnitId: %s, code: %d, msg: %s", baseAd.getPlacementId(), vungleError.getCode(), vungleError.getErrorMessage());
        }
    }

    @Override
    public void onAdImpression(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdImpression. adUnitId: %s", baseAd.getPlacementId());
        }
        EagleBridge.dispatchEventToScript(onAdShow, EagleJsonTool.newObject().put("placement_id", baseAd.getPlacementId()).build());
    }

    @Override
    public void onAdClicked(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdClicked. adUnitId: %s", baseAd.getPlacementId());
        }
    }

    @Override
    public void onAdEnd(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdEnd. adUnitId: %s", baseAd.getPlacementId());
        }
        sInstances.remove(baseAd.getPlacementId().hashCode());
        EagleBridge.dispatchEventToScript(onAdClose, EagleJsonTool.newObject().put("placement_id", baseAd.getPlacementId()).build());
    }

    @Override
    public void onAdLeftApplication(@NonNull BaseAd baseAd) {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: onAdLeftApplication. adUnitId: %s", baseAd.getPlacementId());
        }
    }

    public void load() {
        Activity activity = mActivityWeakReference.get();
        if (activity == null) {
            if (BuildConfig.DEBUG) {
                Logger.e("Vungle InterstitialAd: Load. adUnitId: %s. Failed: Invalid Activity", mPlacementId);
            }
            return;
        }
        if (mIsLoading) {
            if (BuildConfig.DEBUG) {
                Logger.i("Vungle InterstitialAd: Load. adUnitId: %s is loading. will skip this load", mPlacementId);
            }
            return;
        }
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: Load. adUnitId: %s", mPlacementId);
        }
        mIsLoading = true;
        activity.runOnUiThread(mAdInstance::load);
    }

    public void show() {
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: Show. adUnitId: %s", mPlacementId);
        }
        Activity activity = mActivityWeakReference.get();
        if (activity == null) {
            return;
        }
        activity.runOnUiThread(() -> {
            mAdInstance.play(activity);
        });
    }

    public boolean isReady() {
        boolean isReady = mAdInstance.canPlayAd();
        if (BuildConfig.DEBUG) {
            Logger.i("Vungle InterstitialAd: isReady: %b. adUnitId: %s", isReady, mPlacementId);
        }
        return isReady;
    }
}
