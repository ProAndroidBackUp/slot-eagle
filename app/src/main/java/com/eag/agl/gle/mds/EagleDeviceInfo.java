package com.eag.agl.gle.mds;

import android.content.Context;
import android.os.Build;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EagleDeviceInfo extends Eagle {

    @Override
    public String eagleName() {
        return "device";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "brand" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getBrand()).build();
            }
            case "model" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getModel()).build();
            }
            case "screen_width" -> {
                return EagleJsonTool.newObject()
                        .put(requestModel.function, ((WindowManager) EagleManager.getApplicationContext().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getWidth())
                        .build();
            }
            case "screen_height" -> {
                return EagleJsonTool.newObject()
                        .put(requestModel.function, ((WindowManager) EagleManager.getApplicationContext().getSystemService(Context.WINDOW_SERVICE)).getDefaultDisplay().getHeight())
                        .build();
            }
            case "language" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getLanguage()).build();
            }
            case "sys_ver_code" -> {
                return EagleJsonTool.newObject().put(requestModel.function, Build.VERSION.SDK_INT).build();
            }
            case "sys_ver_name" -> {
                return EagleJsonTool.newObject().put(requestModel.function, Build.VERSION.RELEASE).build();
            }
            case "adid" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getAdId()).build();
            }
            case "idfv" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getAppSetId()).build();
            }
            case "android_id" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getAndroidId(EagleManager.getApplicationContext())).build();
            }
            case "country_iso" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.getCountryIso(EagleManager.getApplicationContext()).toLowerCase()).build();
            }
            case "is_vpn_on" -> {
                return EagleJsonTool.newObject().put(requestModel.function, com.eag.agl.gle.utils.EagleDeviceInfo.isVpnOn(EagleManager.getApplicationContext())).build();
            }
        }
        return super.run(requestModel);
    }
}
