package com.eag.agl.gle.utils;

import android.annotation.SuppressLint;
import android.content.Context;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.os.Build;
import android.provider.Settings;
import android.telephony.TelephonyManager;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.eag.agl.gle.BuildConfig;
import com.google.android.gms.ads.identifier.AdvertisingIdClient;
import com.google.android.gms.appset.AppSet;
import com.google.android.gms.appset.AppSetIdClient;
import com.google.android.gms.appset.AppSetIdInfo;
import com.google.android.gms.tasks.Task;
import com.orhanobut.logger.Logger;

import java.util.Locale;

public class EagleDeviceInfo {

    private final static String sAdIdCacheKey = "eagle_adid";
    private static String sAppSetId = null;
    private static String sAdId = null;

    /**
     * 获得设备品牌
     */
    public static String getBrand() {
        String value = Build.BRAND;
        value = value == null ? "" : value.trim();
        return value;
    }

    /**
     * 获得设备型号
     */
    public static String getModel() {
        String value = Build.MODEL;
        value = value == null ? "" : value.trim();
        return value;
    }

    /**
     * 获取设备唯一标识androidId
     */
    @SuppressLint("HardwareIds")
    public static String getAndroidId(@NonNull Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }

    public static String getLanguage() {
        return Locale.getDefault().getLanguage() + "_" + Locale.getDefault().getCountry();
    }

    /**
     * 检测系统是否正在使用 VPN 连接
     */
    public static boolean isVpnOn(Context context) {
        boolean isVpnOn = false;
        try {
            ConnectivityManager connectivityManager = (ConnectivityManager) context.getSystemService(Context.CONNECTIVITY_SERVICE);
            Network activeNetwork = connectivityManager.getActiveNetwork();
            if (activeNetwork != null) {
                NetworkCapabilities caps = connectivityManager.getNetworkCapabilities(activeNetwork);
                if (caps != null) {
                    isVpnOn = caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN);
                }
            }
        } catch (Exception e) {
            Logger.e(e, "");
        }
        return isVpnOn;
    }

    /**
     * 获取国家 ISO 编码
     */
    public static String getCountryIso(Context context) {
        try {
            TelephonyManager tm = (TelephonyManager) context.getSystemService(Context.TELEPHONY_SERVICE);
            String iso = tm.getSimCountryIso();
            if (!TextUtils.isEmpty(iso)) {
                return iso;
            }
            iso = tm.getNetworkCountryIso();
            if (!TextUtils.isEmpty(iso)) {
                return iso;
            }
            iso = Locale.getDefault().getCountry();
            if (!TextUtils.isEmpty(iso)) {
                return iso;
            }
            return "";
        } catch (Exception e) {
            Logger.e(e, "");
        }
        return "";
    }

    public static String getAppSetId() {
        return TextUtils.isEmpty(sAppSetId) ? "" : sAppSetId;
    }

    public static void initAppSetId(Context context) {
        EagleExecutors.CachePool.execute(() -> {
            AppSetIdClient client = AppSet.getClient(context);
            Task<AppSetIdInfo> task = client.getAppSetIdInfo();
            task.addOnSuccessListener(info -> {
                // Determine current scope of app set ID.
                int scope = info.getScope();
                // Read app set ID value, which uses version 4 of the universally unique identifier (UUID) format.
                sAppSetId = info.getId();
                if (BuildConfig.DEBUG) {
                    Logger.i("初始化 App Set Id 成功, 当前 App Set Id: %s", getAppSetId());
                }
            });

            task.addOnFailureListener(e -> {
                Logger.e(e, "");
                if (BuildConfig.DEBUG) {
                    Logger.i("初始化 App Set Id 失败, 当前 App Set Id: %s", getAppSetId());
                }
            });
        });
    }

    public static String getAdId() {
        if (TextUtils.isEmpty(sAdId)) {
            sAdId = EagleLocalStorage.get(sAdIdCacheKey, "");
        }
        return sAdId;
    }

    public static void initAdId(Context context) {
        final Context applicationContext = context.getApplicationContext();
        EagleExecutors.CachePool.execute(() -> {
            try {
                // 从缓存中获取广告ID
                String adId = getAdId();
                if (!TextUtils.isEmpty(adId) && !"00000000-0000-0000-0000-000000000000".equalsIgnoreCase(adId)) {
                    return;
                }

                // 从官方 API 获取广告ID
                AdvertisingIdClient.Info info = AdvertisingIdClient.getAdvertisingIdInfo(applicationContext);
                sAdId = info.getId();
                EagleLocalStorage.put(sAdIdCacheKey, sAdId);
            } catch (Exception e) {
                Logger.e(e, "");
            } finally {
                if (BuildConfig.DEBUG) {
                    Logger.i("初始化 Google Advertising Id 完毕, 当前 Google Advertising Id: %s", getAdId());
                }
            }
        });
    }
}
