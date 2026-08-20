package com.eag.agl.gle.mds;

import android.content.pm.ActivityInfo;

import androidx.annotation.NonNull;

import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleVWManager;

import org.json.JSONObject;

public class EagleWebView extends Eagle {

    @Override
    public String eagleName() {
        return "webview";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "open": {
                String url = requestModel.data.optString("url");
                int orientation = requestModel.data.optInt("orientation", ActivityInfo.SCREEN_ORIENTATION_PORTRAIT);
                EagleVWManager.openTitleWebView(GlobalObject.getActivity(), url, orientation);
                return null;
            }
        }
        return super.run(requestModel);
    }
}
