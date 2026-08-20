package com.eag.agl.gle.mds;

import android.app.Activity;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.ads.EagleVungleInterstitialAdInstance;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EagleVungleInterstitialAd extends Eagle {

    @Override
    public String eagleName() {
        return "interstitial_ads";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "load" -> {
                String placementId = requestModel.data.optString("placement_id", "");
                Activity activity = EagleManager.getActivity();
                if (activity != null) {
                    EagleVungleInterstitialAdInstance.getInstance(activity, placementId).load();
                }
                return null;
            }
            case "is_ready" -> {
                String placementId = requestModel.data.optString("placement_id", "");
                Activity activity = EagleManager.getActivity();
                boolean isReady = false;
                if (activity != null) {
                    isReady = EagleVungleInterstitialAdInstance.getInstance(activity, placementId).isReady();
                }
                return EagleJsonTool.newObject().put("is_ready", isReady).build();
            }
            case "show" -> {
                String placementId = requestModel.data.optString("placement_id", "");
                Activity activity = EagleManager.getActivity();
                if (activity != null) {
                    EagleVungleInterstitialAdInstance.getInstance(activity, placementId).show();
                }
                return null;
            }
        }
        return super.run(requestModel);
    }
}
