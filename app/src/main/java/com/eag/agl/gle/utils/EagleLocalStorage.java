package com.eag.agl.gle.utils;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.eag.agl.gle.EagleManager;

public class EagleLocalStorage {

    public static void put(String key, String value) {
        SharedPreferences sp = EagleManager.getApplicationContext().getSharedPreferences("eagle", Context.MODE_PRIVATE);
        if (sp == null) {
            return;
        }
        SharedPreferences.Editor editor = sp.edit();
        if (editor == null) {
            return;
        }
        editor.putString(key, value);
        editor.apply();
    }

    public static String get(String key, String defValue) {
        SharedPreferences sp = EagleManager.getApplicationContext().getSharedPreferences("eagle", Context.MODE_PRIVATE);
        if (sp == null) {
            return defValue;
        }
        String value = sp.getString(key, defValue);
        if (TextUtils.isEmpty(value)) {
            return defValue;
        }
        return value;
    }
}
