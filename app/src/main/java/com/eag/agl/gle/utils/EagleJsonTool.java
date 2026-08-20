package com.eag.agl.gle.utils;

import android.os.Bundle;
import android.text.TextUtils;

import com.eag.agl.gle.BuildConfig;
import com.orhanobut.logger.Logger;

import org.json.JSONArray;
import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

public class EagleJsonTool {

    public static ObjectBuilder newObject() {
        return new ObjectBuilder();
    }

    public static ArrayBuilder newArray() {
        return new ArrayBuilder();
    }

    public static Bundle jsonToBundle(String jsonStr) {
        if (!TextUtils.isEmpty(jsonStr)) {
            try {
                JSONObject jsonObj = new JSONObject(jsonStr);
                return jsonToBundle(jsonObj);
            } catch (JSONException e) {
                Logger.e(e, "");
            }
        }
        return null;
    }

    public static Bundle jsonToBundle(JSONObject json) {
        try {
            Bundle bundle = new Bundle();
            Iterator<String> iterator = json.keys();
            while (iterator.hasNext()) {
                String key = iterator.next();
                Object value = json.get(key);
                switch (value.getClass().getSimpleName()) {
                    case "String":
                        bundle.putString(key, (String) value);
                        break;
                    case "Integer":
                        bundle.putInt(key, (Integer) value);
                        break;
                    case "Long":
                        bundle.putLong(key, (Long) value);
                        break;
                    case "Boolean":
                        bundle.putBoolean(key, (Boolean) value);
                        break;
                    case "JSONObject":
                        bundle.putBundle(key, jsonToBundle((JSONObject) value));
                        break;
                    case "Float":
                        bundle.putFloat(key, (Float) value);
                        break;
                    case "Double":
                        bundle.putDouble(key, (Double) value);
                        break;
                    default:
                        bundle.putString(key, value.getClass().getSimpleName());
                }
            }
            return bundle;
        } catch (JSONException e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static Map<String, String> json2StringMap(String jsonStr) {
        if (jsonStr == null) {
            return null;
        }
        try {
            Map<String, String> map = new HashMap<>();
            JSONObject json = new JSONObject(jsonStr);
            for (Iterator<String> it = json.keys(); it.hasNext(); ) {
                String key = it.next();
                Object value = json.opt(key);
                if (value == null) {
                    continue;
                }
                map.put(key, value.toString());
            }
            return map;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static Map<String, Object> jsonToMap(String jsonStr) {
        if (!TextUtils.isEmpty(jsonStr)) {
            try {
                JSONObject jsonObj = new JSONObject(jsonStr);
                return jsonToMap(jsonObj);
            } catch (JSONException e) {
                Logger.e(e, "");
            }
        }
        return null;
    }

    public static Map<String, Object> jsonToMap(JSONObject json) {
        if (json == null) {
            return null;
        }
        Map<String, Object> map = new HashMap<>();
        for (Iterator<String> it = json.keys(); it.hasNext(); ) {
            String key = it.next();
            Object value = json.opt(key);
            if (value == null) {
                continue;
            }
            map.put(key, value);
        }
        return map;
    }

    public static JSONObject stringMapToJson(HashMap<String, String> map) {
        try {
            JSONObject json = new JSONObject();
            for (String key : map.keySet()) {
                Object value = map.get(key);
                if (value == null) {
                    continue;
                }
                json.put(key, value.toString());
            }
            return json;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static Bundle mapToBundle(HashMap<String, Object> map) {
        try {
            Bundle bundle = new Bundle();
            for (String key : map.keySet()) {
                Object value = map.get(key);
                if (value == null) {
                    continue;
                }
                switch (value.getClass().getSimpleName()) {
                    case "String":
                        bundle.putString(key, (String) value);
                        break;
                    case "Integer":
                        bundle.putInt(key, (Integer) value);
                        break;
                    case "Long":
                        bundle.putLong(key, (Long) value);
                        break;
                    case "Boolean":
                        bundle.putBoolean(key, (Boolean) value);
                        break;
                    case "JSONObject":
                        bundle.putBundle(key, jsonToBundle((JSONObject) value));
                        break;
                    case "Float":
                        bundle.putFloat(key, (Float) value);
                        break;
                    case "Double":
                        bundle.putDouble(key, (Double) value);
                        break;
                    default:
                        bundle.putString(key, value.getClass().getSimpleName());
                }
            }
            return bundle;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static Map<String, Object> bundleToMap(Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        try {
            Map<String, Object> map = new HashMap<>();
            Set<String> ks = bundle.keySet();
            for (String key : ks) {
                Object value = bundle.get(key);
                if (value == null) {
                    continue;
                }
                map.put(key, value);
            }
            return map;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static Map<String, String> bundleToStringMap(Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        try {
            Map<String, String> map = new HashMap<>();
            Set<String> ks = bundle.keySet();
            for (String key : ks) {
                Object value = bundle.get(key);
                if (value == null) {
                    continue;
                }
                map.put(key, value.toString());
            }
            return map;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static JSONObject bundleToJson(Bundle bundle) {
        if (bundle == null) {
            return null;
        }
        try {
            JSONObject json = new JSONObject();
            Set<String> ks = bundle.keySet();
            for (String key : ks) {
                Object value = bundle.get(key);
                if (value == null) {
                    continue;
                }
                json.put(key, value);
            }
            return json;
        } catch (Throwable e) {
            Logger.e(e, "");
            return null;
        }
    }

    public static class ObjectBuilder {

        private final JSONObject jsonObject = new JSONObject();

        private ObjectBuilder() {
        }

        public ObjectBuilder put(String key, Object value) {
            if (value == null) {
                if (BuildConfig.DEBUG) {
                    Logger.w("不可以将一个 java null 对象回传给 js，当前key: " + key);
                }
                return this;
            }
            try {
                jsonObject.put(key, value);
            } catch (Throwable e) {
                Logger.e(e, "");
            }
            return this;
        }

        public ObjectBuilder put(String key, String value) {
            if (value == null) {
                if (BuildConfig.DEBUG) {
                    Logger.w("不可以将一个 java null String回传给 js，当前key: " + key);
                }
                return this;
            }
            try {
                jsonObject.put(key, value);
            } catch (Throwable e) {
                Logger.e(e, "");
            }
            return this;
        }

        public JSONObject build() {
            return jsonObject;
        }
    }

    public static class ArrayBuilder {

        private final JSONArray mJsonArray = new JSONArray();

        private ArrayBuilder() {
        }

        public ArrayBuilder put(Object value) {
            if (value == null) {
                if (BuildConfig.DEBUG) {
                    Logger.w("不可以将一个 java null 对象回传给 js");
                }
                return this;
            }
            try {
                mJsonArray.put(value);
            } catch (Throwable e) {
                Logger.e(e, "");
            }
            return this;
        }

        public JSONArray build() {
            return mJsonArray;
        }
    }

}
