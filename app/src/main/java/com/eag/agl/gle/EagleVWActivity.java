package com.eag.agl.gle;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.WebSettings;
import android.webkit.WebView;

import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.AppCompatTextView;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.eag.agl.gle.R;
import com.eag.agl.gle.utils.AndroidBug5497Workaround;
import com.eag.agl.gle.utils.EagleVWClient;

public class EagleVWActivity extends AppCompatActivity {

    private WebView mWebView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // 设置几乎全屏（仅在安全区域内全屏显示，保留状态栏，隐藏导航栏）
        // @see https://developer.android.com/training/system-ui/immersive?hl=zh-cn
        getWindow().getDecorView().setSystemUiVisibility(View.SYSTEM_UI_FLAG_IMMERSIVE
                // Set the content to appear under the system bars so that the content doesn't resize when the system bars hide and show.
                | View.SYSTEM_UI_FLAG_LAYOUT_STABLE | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN

                // Hide the status bar
                // | View.SYSTEM_UI_FLAG_FULLSCREEN

                // Hide the nav bar
                | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION);

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_webview_bar);

        // 获取传入参数并打开 url
        Bundle bundle = getIntent().getExtras();
        if (bundle == null) {
            finish();
            return;
        }

        // 非全屏Activity主题， WebView 软键盘适配
        AndroidBug5497Workaround.assistActivity(this);

        // 初始化标题栏
        this.initTitleBar();

        // 初始化 WebView 并加载 url
        this.initWebView(bundle.getString("url", ""));

        // 当用户触发了系统的返回按键时，先返回上一个网页，直到没有为止，此时直接退出当前 Activity
        getOnBackPressedDispatcher().addCallback(new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                if (mWebView.canGoBack()) {
                    mWebView.goBack();
                } else {
                    finish();
                }
            }
        });
    }

    /**
     * 初始化标题栏
     */
    private void initTitleBar() {
        // 适配标题栏边到边
        ViewCompat.setOnApplyWindowInsetsListener(
                findViewById(R.id.title_bar), new OnApplyWindowInsetsListener() {
                    @NonNull
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(@NonNull View v, @NonNull WindowInsetsCompat windowInsets) {
                        Insets insets = windowInsets.getInsets(WindowInsetsCompat.Type.systemBars() | WindowInsetsCompat.Type.displayCutout());
                        ViewGroup.MarginLayoutParams mlp = (ViewGroup.MarginLayoutParams) v.getLayoutParams();
                        mlp.leftMargin = insets.left;
                        mlp.topMargin = insets.top;
                        mlp.rightMargin = insets.right;
                        v.setLayoutParams(mlp);
                        return WindowInsetsCompat.CONSUMED;
                    }
                }
        );

        // 初始化返回按钮
        findViewById(R.id.title_bar_ib_back).setOnClickListener(v -> finish());

        // 初始化标题
        ((AppCompatTextView) findViewById(R.id.title_bar_tv_title)).setText(R.string.app_name);
    }

    /**
     * 初始化 WebView
     */
    @SuppressLint("SetJavaScriptEnabled")
    private void initWebView(String url) {
        mWebView = findViewById(R.id.webview);
        WebSettings settings = mWebView.getSettings();
        // 设置启用数据库缓存
        settings.setDatabaseEnabled(true);
        // 设置启用DOM缓存，当使用到 localStorage 时，必须设置
        settings.setDomStorageEnabled(true);
        // 设置是否可以缩放
        settings.setSupportZoom(false);
        // 设置是否支持<meta>标签的 viewport 属性
        settings.setUseWideViewPort(true);
        // 设定缩放控件可见性
        settings.setDisplayZoomControls(false);
        // 设置缩放工具可见性
        settings.setBuiltInZoomControls(false);
        // 设置支持JavaScript
        settings.setJavaScriptEnabled(true);
        // 设置允许请求 HTTP 链接
        settings.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        // 设置 WebView Client
        mWebView.setWebViewClient(new EagleVWClient(this));
        // 加载网页
        mWebView.loadUrl(url);
    }
}
