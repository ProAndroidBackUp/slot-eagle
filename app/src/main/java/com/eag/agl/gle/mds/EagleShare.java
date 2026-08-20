package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EagleShare extends Eagle {

    @Override
    public String eagleName() {
        return "share";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 分享文本
            case "share_text": {
                String shareTitle = requestModel.data.optString("share_title");
                String targetPackageName = requestModel.data.optString("target_package_name");
                String shareText = requestModel.data.optString("share_text");
                boolean result = com.eag.agl.gle.utils.EagleShare.shareText(shareTitle, targetPackageName, shareText);
                return EagleJsonTool.newObject().put("suc", result).build();
            }
        }
        return super.run(requestModel);
    }
}
