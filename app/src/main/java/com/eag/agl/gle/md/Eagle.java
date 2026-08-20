package com.eag.agl.gle.md;

import androidx.annotation.NonNull;

import org.json.JSONObject;

public abstract class Eagle {
    /**
     * 返回模块名字
     *
     * @return 返回模块名字
     */
    public abstract String eagleName();

    /**
     * 调用同步方法
     *
     * @param requestModel 请求参数
     *
     * @return 业务处理后的业务结果
     *
     * @throws EagleExceptionFunction 调用不支持的Function时，抛出
     * @throws EagleExceptionParams   无效的传入参数时，抛出
     */
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        throw new EagleExceptionFunction();
    }

    /**
     * @param requestModel 请求参数
     *
     * @throws EagleExceptionFunction 调用不支持的Function时，抛出
     * @throws EagleExceptionParams   无效的传入参数时，抛出
     */
    public void runAsync(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        throw new EagleExceptionFunction();
    }
}
