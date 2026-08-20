package com.eag.agl.gle.md;

import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.cocos.lib.CocosJavascriptJavaBridge;
import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class EagleBridge {

    private final static String namePrefix = "eagle";

    /**
     * 模块Map
     */
    private static final Map<String, Eagle> moduleMap = new HashMap<>();
    /**
     * 引擎是否已经初始化了
     */
    public static boolean sStarted = false;

    /**
     * 注册模块
     *
     * @param module 模块
     */
    public static void register(Eagle module) throws Exception {
        moduleMap.put(namePrefix + module.eagleName(), module);
    }

    /**
     * 注销模块
     *
     * @param module 模块
     */
    public static void unregister(@NonNull Eagle module) {
        moduleMap.remove(namePrefix + module.eagleName());
    }

    /**
     * TS 调用原生模块的同步实现
     *
     * @param requestModel 请求参数
     */
    public static String sync(String requestModel) throws JSONException {
        EagleRequestModel model = new EagleRequestModel(requestModel);
        int status = EagleStatus.Suc;
        JSONObject data = null;
        try {
            Eagle module = moduleMap.get(namePrefix + model.module);
            if (module == null) {
                throw new EagleExceptionModule();
            }
            data = module.run(model);
        } catch (EagleExceptionModule e) {
            status = EagleStatus.InvalidModule;
            if (BuildConfig.DEBUG) {
                Logger.e("sync failed. unregister module name. module: %s", model.module);
            }
        } catch (EagleExceptionFunction e) {
            status = EagleStatus.InvalidFunction;
            if (BuildConfig.DEBUG) {
                Logger.e("sync failed. undefined function. module: %s, function: %s", model.module, model.function);
            }
        } catch (EagleExceptionParams e) {
            status = EagleStatus.InvalidParams;
            if (BuildConfig.DEBUG) {
                Logger.e("sync failed. undefined function. module: %s, function: %s data: %s", model.module, model.function, model.data.toString());
            }
        }
        EagleJsonTool.ObjectBuilder builder = EagleJsonTool.newObject();
        builder.put("status", status);
        if (data != null) {
            builder.put("data", data);
        }
        return builder.build().toString();
    }

    /**
     * TS 调用原生模块的异步实现
     *
     * @param requestModel 请求参数
     */
    public static void async(String requestModel) throws JSONException {
        EagleRequestModel model = new EagleRequestModel(requestModel);
        int status = EagleStatus.Suc;
        try {
            Eagle module = moduleMap.get(namePrefix + model.module);
            if (module == null) {
                throw new EagleExceptionModule();
            }
            module.runAsync(model);
        } catch (EagleExceptionModule e) {
            status = EagleStatus.InvalidModule;
            if (BuildConfig.DEBUG) {
                Logger.e("async failed. unregister module name. module: %s", model.module);
            }
        } catch (EagleExceptionFunction e) {
            status = EagleStatus.InvalidFunction;
            if (BuildConfig.DEBUG) {
                Logger.e("async failed. undefined function. module: %s, function: %s", model.module, model.function);
            }
        } catch (EagleExceptionParams e) {
            status = EagleStatus.InvalidParams;
            if (BuildConfig.DEBUG) {
                Logger.e("async failed. undefined function. module: %s, function: %s data: %s", model.module, model.function, model.data.toString());
            }
        } finally {
            if (status < 0) {
                dispatchEventToScript(model.event_id, EagleJsonTool.newObject().put("status", status).build());
            }
        }
    }

    /**
     * 异步操作的结果回调
     *
     * @param model  请求参数
     * @param status status 处理结果
     * @param data   data 回调参数
     */
    public static void asyncCallBack(EagleRequestModel model, @EagleStatus int status, @Nullable JSONObject data) {
        EagleJsonTool.ObjectBuilder builder = EagleJsonTool.newObject();
        builder.put("status", status);
        if (data != null) {
            builder.put("data", data);
        }
        dispatchEventToScript(model.event_id, builder.build());
    }

    /**
     * 回调TS事件
     *
     * @param eventName 回调事件名
     */
    public static void dispatchEventToScript(String eventName) {
        dispatchEventToScript(eventName, null);
    }

    /**
     * 回调TS事件
     *
     * @param eventName  回调事件名
     * @param jsonObject 回调事件参数
     */
    public static void dispatchEventToScript(String eventName, JSONObject jsonObject) {
        if (!sStarted) {
            return;
        }
        if (TextUtils.isEmpty(eventName)) {
            return;
        }
        try {
            final String params = jsonObject == null ? null : jsonObject.toString();
            EagleManager.runOnGameThread(() -> {
                String cbJsCode;
                if (params == null || params.trim().isEmpty()) {
                    cbJsCode = String.format(Locale.US, "nativeApi.callTs(\"%s\");", eventName);
                } else {
                    cbJsCode = String.format(Locale.US, "nativeApi.callTs(\"%s\", `%s`);", eventName, params);
                }
                try {
                    CocosJavascriptJavaBridge.evalString(cbJsCode);
                } catch (Exception e) {
                    if (BuildConfig.DEBUG) {
                        Logger.e(e, "回调脚本失败：执行c++代码错误。%s", cbJsCode);
                    }
                }
            });
        } catch (Exception e) {
            if (BuildConfig.DEBUG) {
                Logger.e(e, "回调脚本失败：未知错误。eventName: %s, data: %s", eventName, jsonObject == null ? "" : jsonObject.toString());
            }
        }
    }
}
