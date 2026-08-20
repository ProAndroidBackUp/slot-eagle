package com.eag.agl.gle.mds;

import android.app.Activity;
import android.content.Intent;
import android.net.Uri;

import androidx.annotation.NonNull;

import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

public class EagleIntent extends Eagle {

    @Override
    public String eagleName() {
        return "intent";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 通过外部浏览器打开链接
            case "open_url": {
                Activity activity = GlobalObject.getActivity();
                boolean result = false;
                if (activity != null) {
                    String url = requestModel.data.optString("url");
                    try {
                        Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse(url));
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                        activity.startActivity(intent);
                        result = true;
                    } catch (Exception e) {
                        Logger.e("", e);
                    }
                }
                return EagleJsonTool.newObject().put("suc", result).build();
            }
            // 打开指定包名的应用
            case "open_app": {
                Activity activity = GlobalObject.getActivity();
                boolean result = false;
                if (activity != null) {
                    String pkg = requestModel.data.optString("pkg");
                    try {
                        Intent intent = activity.getPackageManager().getLaunchIntentForPackage(pkg);
                        if (intent != null) {
                            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                            activity.startActivity(intent);
                            result = true;
                        }
                    } catch (Exception e) {
                        Logger.e("", e);
                    }
                }
                return EagleJsonTool.newObject().put("suc", result).build();
            }
        }
        return super.run(requestModel);
    }
}
