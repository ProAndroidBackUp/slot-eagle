package com.eag.agl.gle.mds;

import android.app.Activity;
import android.content.Context;
import android.content.pm.PackageManager;

import androidx.annotation.NonNull;
import androidx.core.app.ActivityCompat;
import androidx.core.content.ContextCompat;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

public class EaglePermission extends Eagle {

    private final static int PermissionReqCode = 8888;

    private final static String OnRequestPermissionsResult = "PermissionJsbModule.OnRequestPermissionsResult";

    /**
     * 权限是否已经申请
     *
     * @param context    上下文
     * @param permission 检查的权限 e.g. Manifest.permission.POST_NOTIFICATIONS
     */
    public static boolean isPermissionGranted(Context context, String permission) {
        boolean isGranted = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED;
        Logger.i("Permission: permission: %s isGranted: %b", permission, isGranted);
        return isGranted;
    }

    /**
     * 申请权限之前，是否应该展示申请权限的理由弹窗UI
     *
     * @param activity   上下文
     * @param permission 权限
     */
    public static boolean shouldShowRequestPermissionRationale(Activity activity, String permission) {
        boolean shouldShowRequestPermissionRationale = ActivityCompat.shouldShowRequestPermissionRationale(activity, permission);
        Logger.i("Permission: permission: %s shouldShowRequestPermissionRationale: %b", permission, shouldShowRequestPermissionRationale);
        return shouldShowRequestPermissionRationale;
    }

    /**
     * 申请权限
     *
     * @param activity   上下文
     * @param permission 权限
     */
    public static void requestPermission(Activity activity, String permission) {
        activity.requestPermissions(new String[]{permission}, PermissionReqCode);
    }

    /**
     * 处理申请权限结果回调
     *
     * @param requestCode  请求代码
     * @param permissions  权限列表
     * @param grantResults 权限列表对应的申请结果
     */
    public static void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode != PermissionReqCode) {
            return;
        }
        // If request is cancelled, the result arrays are empty.
        if (permissions.length > 0) {
            EagleJsonTool.ObjectBuilder jsonObject = EagleJsonTool.newObject();
            for (int i = 0; i < permissions.length; ++i) {
                boolean isGranted = grantResults[i] == PackageManager.PERMISSION_GRANTED;
                Logger.i("Permission: permission: %s isGranted: %b", permissions[i], isGranted);
                jsonObject.put(permissions[i], isGranted);
            }

            EagleBridge.dispatchEventToScript(OnRequestPermissionsResult, jsonObject.build());

            // Explain to the user that the feature is unavailable because the feature requires a permission that the user has denied.
            // At the same time, respect the user's decision. Don't link to system settings in an effort to convince the user to change their decision.
        }
    }

    @Override
    public String eagleName() {
        return "permission";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "isPermissionGranted": {
                Activity activity = EagleManager.getActivity();
                boolean result = false;
                if (activity != null) {
                    String permission = requestModel.data.optString("permission");
                    result = isPermissionGranted(activity, permission);
                }
                return EagleJsonTool.newObject().put("result", result).build();
            }
            case "shouldShowRequestPermissionRationale": {
                Activity activity = EagleManager.getActivity();
                boolean result = false;
                if (activity != null) {
                    String permission = requestModel.data.optString("permission");
                    result = shouldShowRequestPermissionRationale(activity, permission);
                }
                return EagleJsonTool.newObject().put("result", result).build();
            }
            case "requestPermission": {
                Activity activity = EagleManager.getActivity();
                if (activity != null) {
                    String permission = requestModel.data.optString("permission");
                    requestPermission(activity, permission);
                }
                return null;
            }
        }
        return super.run(requestModel);
    }
}
