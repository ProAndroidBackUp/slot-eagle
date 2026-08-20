package com.cocos.lib;

import com.eag.agl.gle.md.EagleBridge;

import org.json.JSONException;

public class CocosJsbBridge {

    public static String callSync(String requestModel) throws JSONException {
        return EagleBridge.sync(requestModel);
    }

    public static void callAsync(String requestModel) throws JSONException {
        EagleBridge.async(requestModel);
    }
}
