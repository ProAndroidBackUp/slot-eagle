package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.ads.EagleVungleAdsManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;

import org.json.JSONObject;

public class EagleVungleAds extends Eagle {

    @Override
    public String eagleName() {
        return "ads";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 获取信息
            case "init" -> {
                String appId = requestModel.data.optString("app_id", "");
                EagleVungleAdsManager.init(EagleManager.getApplicationContext(), appId);
                return null;
            }
        }
        return super.run(requestModel);
    }
}
