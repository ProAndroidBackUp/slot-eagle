package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleVibratorTool;

import org.json.JSONObject;

public class EagleVibrator extends Eagle {

    @Override
    public String eagleName() {
        return "vibrator";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 震动
            case "vibrate": {
                int duration = requestModel.data.optInt("duration");
                EagleVibratorTool.vibrate(duration);
                return null;
            }
        }
        return super.run(requestModel);
    }
}
