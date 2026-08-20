package com.eag.agl.gle.md;

import org.json.JSONException;
import org.json.JSONObject;

public class EagleRequestModel {
    /**
     * 调用的模块名字
     */
    public String module;

    /**
     * 调用的模块方法
     */
    public String function;

    /**
     * 传入的参数
     */
    public JSONObject data;

    /**
     * 模块方法处理后的返回事件名（同步方法没有此参数）
     */
    public String event_id;

    public EagleRequestModel(String requestModel) throws JSONException {
        JSONObject json = new JSONObject(requestModel);
        module = json.optString("module");
        function = json.optString("function");
        data = json.optJSONObject("data");
        event_id = json.optString("event_id", "");
    }
}
