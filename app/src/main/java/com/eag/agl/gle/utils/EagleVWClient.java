package com.eag.agl.gle.utils;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.net.http.SslError;
import android.webkit.SslErrorHandler;
import android.webkit.WebResourceRequest;
import android.webkit.WebView;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.webkit.WebViewClientCompat;

import com.orhanobut.logger.Logger;

import java.lang.ref.WeakReference;

public class EagleVWClient extends WebViewClientCompat {

    protected final WeakReference<Activity> mActivityReference;

    public EagleVWClient(Activity activity) {
        mActivityReference = new WeakReference<>(activity);
    }

    @SuppressLint("WebViewClientOnReceivedSslError")
    @Override
    public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
        // 当WebView加载HTTPS链接时，Android系统会自动验证该链接的SSL证书。如果证书验证失败，WebView会抛出SSLHandshakeException异常。
        // 弹窗让用户选择进入界面

        Activity activity = mActivityReference.get();
        if (activity == null) {
            return;
        }

        new AlertDialog.Builder(activity).setMessage("SSL Error")
                .setPositiveButton("Continue", (dialog, which) -> handler.proceed())
                .setNegativeButton("Stop", (dialog, which) -> handler.cancel())
                .create()
                .show();
    }

    @Override
    public boolean shouldOverrideUrlLoading(@NonNull WebView view, @NonNull WebResourceRequest request) {
        Activity activity = mActivityReference.get();
        if (activity != null) {
            // 让内部 WebView 支持跳转到非 http scheme
            try {
                String url = request.getUrl().toString();
                if (!url.startsWith("http://") && !url.startsWith("https://")) {
                    Intent intent = new Intent(Intent.ACTION_VIEW, request.getUrl());
                    intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    activity.startActivity(intent);
                    return true;
                }
            } catch (Exception e) {
                // 如果手机上行没有可以处理此 scheme 的app，那么可能会导致 crash 这里捕捉此类异常，并返回 true ，让外部浏览器处理此种情况
                Logger.e(e, "");
                return true;
            }
        }
        // return false，以实现当用户点击网页中的链接时，还是在我们的webview中打开
        return false;
    }
}
