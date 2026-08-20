package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.R;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleReferrer;
import com.eag.agl.gle.utils.EagleStoreUtils;
import com.orhanobut.logger.Logger;

import org.json.JSONException;
import org.json.JSONObject;

public class EagleGameInfo extends Eagle {
    @Override
    public String eagleName() {
        return "app";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "get_info":
                try {
                    JSONObject json = new JSONObject(BuildConfig.game);
                    json.put("debug", BuildConfig.DEBUG);
                    json.put("app_name", EagleManager.getApplicationContext().getString(R.string.app_name));
                    json.put("package_name", BuildConfig.APPLICATION_ID);
                    json.put("app_version_name", BuildConfig.VERSION_NAME);
                    json.put("app_version_code", BuildConfig.VERSION_CODE);json.put("install_source", EagleStoreUtils.getInstallSource(EagleManager.getActivity()));
                    json.put("install_referrer", EagleReferrer.getActivityReferrer(EagleManager.getActivity()));
                    if (BuildConfig.DEBUG) {
                        Logger.i("当前应用信息:\n%s", json.toString(4));
                    }
                    return json;
                } catch (JSONException e) {
                    Logger.e(e, "");
                    return null;
                }
        }
        return super.run(requestModel);
    }
}
