package com.eag.agl.gle.mds;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.eag.agl.gle.BuildConfig;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

import java.lang.ref.WeakReference;

public class EagleLifeCycle extends Eagle {

    WeakReference<Activity> mActivityWeakReference;

    public EagleLifeCycle(Application application, Class<?> targetActivityClass) {
        application.registerActivityLifecycleCallbacks(new Application.ActivityLifecycleCallbacks() {
            @Override
            public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle savedInstanceState) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityCreated(%s)", activity.getClass().getName());
                    }
                    if (mActivityWeakReference != null) {
                        mActivityWeakReference.clear();
                    }
                    mActivityWeakReference = new WeakReference<>(activity);
                }
            }

            @Override
            public void onActivityStarted(@NonNull Activity activity) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityStarted(%s):\n%s", activity.getClass().getName(), getIntentJson().toString());
                    }
                    EagleBridge.dispatchEventToScript("lifecycle.OnStarted");
                }
            }

            @Override
            public void onActivityResumed(@NonNull Activity activity) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityResumed(%s)", activity.getClass().getName());
                    }
                }
            }

            @Override
            public void onActivityPaused(@NonNull Activity activity) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityPaused(%s)", activity.getClass().getName());
                    }
                }
            }

            @Override
            public void onActivityStopped(@NonNull Activity activity) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityStopped(%s)", activity.getClass().getName());
                    }
                    EagleBridge.dispatchEventToScript("lifecycle.OnStopped");
                }
            }

            @Override
            public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle outState) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivitySaveInstanceState(%s)", activity.getClass().getName());
                    }
                }
            }

            @Override
            public void onActivityDestroyed(@NonNull Activity activity) {
                if (targetActivityClass.isInstance(activity)) {
                    if (BuildConfig.DEBUG) {
                        Logger.i("ActivityLifecycleCallbacks: onActivityDestroyed(%s)", activity.getClass().getName());
                    }
                }
            }
        });
    }

    @Override
    public String eagleName() {
        return "lifecycle";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "get_intent":
                return getIntentJson();
        }
        return super.run(requestModel);
    }

    private JSONObject getIntentJson() {
        EagleJsonTool.ObjectBuilder json = EagleJsonTool.newObject();
        if (mActivityWeakReference != null) {
            Activity activity = mActivityWeakReference.get();
            if (activity != null) {
                Intent intent = activity.getIntent();

                // uri
                String uri = intent.getDataString();
                if (!TextUtils.isEmpty(uri)) {
                    json.put("uri", uri);
                }

                // extra
                JSONObject extraJson = EagleJsonTool.bundleToJson(intent.getExtras());
                if (extraJson != null) {
                    json.put("extras", extraJson);
                }
            }
        }
        return json.build();
    }
}
