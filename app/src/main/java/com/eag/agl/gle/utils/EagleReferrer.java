package com.eag.agl.gle.utils;

import android.app.Activity;
import android.net.Uri;

import com.orhanobut.logger.Logger;

public class EagleReferrer {

    public static String getActivityReferrer(Activity activity) {
        try {
            Uri referrer = activity.getReferrer();
            return referrer != null ? referrer.toString() : "";
        } catch (Exception e) {
            Logger.e(e, "");
            return "";
        }
    }
}
