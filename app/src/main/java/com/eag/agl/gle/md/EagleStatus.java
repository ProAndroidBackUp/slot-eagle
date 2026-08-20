package com.eag.agl.gle.md;

import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;

import androidx.annotation.IntDef;

@IntDef({EagleStatus.Suc, EagleStatus.InvalidModule, EagleStatus.InvalidFunction, EagleStatus.InvalidParams})
@Retention(RetentionPolicy.SOURCE)
public @interface EagleStatus {

    /**
     * 调用成功
     */
    int Suc = 1;

    /**
     * 调用失败，不支持此模块
     */
    int InvalidModule = -1;

    /**
     * 调用失败，不支持调用此功能
     */
    int InvalidFunction = -2;

    /**
     * 调用失败，传入参数异常
     */
    int InvalidParams = -3;
}
