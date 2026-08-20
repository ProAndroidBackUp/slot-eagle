package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.af.EagleAFManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EagleAF extends Eagle {

    @Override
    public String eagleName() {
        return "appsflyer";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "log_event" -> {
                String eventName = requestModel.data.optString("event_name");
                String eventParams = requestModel.data.optString("event_params");
                EagleAFManager.logEvent(eventName, eventParams);
                return null;
            }
            case "af_uid" -> {
                return EagleJsonTool.newObject().put(requestModel.function, EagleAFManager.getAppsFlyerUid()).build();
            }
            case "af_source" -> {
                return EagleJsonTool.newObject().put(requestModel.function, EagleAFManager.getSource()).build();
            }
            case "af_campaign" -> {
                return EagleJsonTool.newObject().put(requestModel.function, EagleAFManager.getCampaign()).build();
            }
            case "af_conv_data" -> {
                return EagleJsonTool.newObject().put(requestModel.function, EagleAFManager.getConversionData()).build();
            }
        }
        return super.run(requestModel);
    }
}
