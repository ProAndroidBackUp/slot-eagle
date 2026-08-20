package com.eag.agl.gle.utils;

import android.app.Service;
import android.os.Vibrator;

import com.eag.agl.gle.EagleManager;

public class EagleVibratorTool {

    /**
     * 振动
     *
     * @param duration 持续时长（ms）
     */
    public static void vibrate(int duration) {
        Vibrator vb = (Vibrator) EagleManager.getApplicationContext().getSystemService(Service.VIBRATOR_SERVICE);
        if (vb == null) {
            return;
        }
        vb.vibrate(duration);
    }
}
