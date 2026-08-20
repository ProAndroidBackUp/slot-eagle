package com.eag.agl.gle.mds;

import android.app.Activity;

import androidx.annotation.NonNull;

import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;

import org.json.JSONObject;

public class EagleEngine extends Eagle {

    @Override
    public String eagleName() {
        return "engine";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "exit_game": {
                Activity activity = GlobalObject.getActivity();
                if (activity != null) {
                    activity.finish();
                }
                return null;
            }
            case "set_started": {
                if (requestModel.data == null) {
                    EagleBridge.sStarted = false;
                } else {
                    EagleBridge.sStarted = requestModel.data.optBoolean("started", false);
                }
                return null;
            }
            case "started": {
                EagleBridge.sStarted = true;
                return null;
            }
        }
        return super.run(requestModel);
    }
}
