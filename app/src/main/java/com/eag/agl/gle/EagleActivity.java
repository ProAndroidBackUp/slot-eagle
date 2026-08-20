package com.eag.agl.gle;

import android.content.Intent;
import android.view.WindowManager;

import androidx.annotation.NonNull;

import com.eag.agl.gle.mds.EagleGallery;
import com.cocos.lib.CocosActivity;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.mds.EaglePermission;
import com.eag.agl.gle.utils.EagleVWManager;

public class EagleActivity extends CocosActivity {

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // 保持屏幕常亮
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onPause() {
        super.onPause();
        // 移除屏幕常亮
        getWindow().clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);

        // 相册回调处理
        EagleGallery.onActivityResult(requestCode, resultCode, data);

        // 内部 WebView
        EagleVWManager.onActivityResult(requestCode, resultCode, data);
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);

        // 处理权限申请结果
        EaglePermission.onRequestPermissionsResult(requestCode, permissions, grantResults);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();

        EagleBridge.sStarted = false;
    }
}
