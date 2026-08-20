package com.eag.agl.gle.mds;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EagleNetwork extends Eagle {

    @Override
    public String eagleName() {
        return "network";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 当前网络是否连接
            case "is_connected":
                return EagleJsonTool.newObject().put("is_connected", com.eag.agl.gle.utils.EagleNetwork.networkIsAvailable(EagleManager.getApplicationContext())).build();
            // 获取当前网络类型
            case "get_network_type":
                return EagleJsonTool.newObject().put("type", com.eag.agl.gle.utils.EagleNetwork.getNetworkType(EagleManager.getApplicationContext())).build();
        }
        return super.run(requestModel);
    }
}
