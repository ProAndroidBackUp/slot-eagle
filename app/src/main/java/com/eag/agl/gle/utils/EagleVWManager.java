package com.eag.agl.gle.utils;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;

import com.eag.agl.gle.EagleVWActivity;
import com.eag.agl.gle.md.EagleBridge;

public class EagleVWManager {

    private final static int TITLE_ACTIVITY_REQ_CODE = 1000;
    private final static String TITLE_ACTIVITY_CLOSED = "TITLE_ACTIVITY_CLOSED";

    /**
     * 打开一个带标题的 WebView Activity
     *
     * @param activity    原始 Activity
     * @param url         待打开的url
     * @param orientation 横竖屏方向
     */
    public static void openTitleWebView(Activity activity, String url, int orientation) {
        activity.runOnUiThread(() -> {
            Intent intent = new Intent(activity, EagleVWActivity.class);
            Bundle bundle = new Bundle();
            bundle.putString("url", url);
            intent.putExtras(bundle);
            activity.startActivityForResult(intent, TITLE_ACTIVITY_REQ_CODE);
        });
    }

    public static void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (requestCode == TITLE_ACTIVITY_REQ_CODE) {
            EagleBridge.dispatchEventToScript(TITLE_ACTIVITY_CLOSED);
        }
    }
}
