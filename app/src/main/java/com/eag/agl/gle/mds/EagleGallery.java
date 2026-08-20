package com.eag.agl.gle.mds;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Bitmap;
import android.net.Uri;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleBridge;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.md.EagleStatus;
import com.eag.agl.gle.utils.EagleBitmap;
import com.eag.agl.gle.utils.EagleExecutors;
import com.eag.agl.gle.utils.EagleFile;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.cocos.lib.GlobalObject;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

public class EagleGallery extends Eagle {

    private static final int PICK_IMAGE_REQUEST_CODE = 2002;

    /**
     * 选择图片结果，回调给引擎的事件
     */
    private final static String OnImagePickResult = "GalleryJsbModule.OnImagePickResult";
    /**
     * 选择图片成功
     */
    private final static int Suc = 0;
    /**
     * 选择图片失败，没有选择图片
     */
    private final static int ErrorNotPickImage = -1;
    /**
     * 选择图片失败，读取图片失败
     */
    private final static int ErrorParseImageFailed = -2;

    /**
     * 处理打开相册后的访问结果
     *
     * @param requestCode 请求代码
     * @param resultCode  请求结果代码
     * @param data        数据
     */
    public static void onActivityResult(int requestCode, int resultCode, Intent data) {
        // 处理相册选图结果
        if (requestCode == PICK_IMAGE_REQUEST_CODE) {
            Logger.i("相册：用户结束选择流程");

            // 处理没有选中图片
            if (data == null || data.getData() == null) {
                Logger.i("相册：用户没有选择图片");
                EagleBridge.dispatchEventToScript(OnImagePickResult, EagleJsonTool.newObject().put("status", ErrorNotPickImage).build());
                return;
            }

            // 处理选中图片
            final Uri uri = data.getData();
            Logger.i("相册：用户选择了图片：%s 名字：%s", uri.toString(), uri.getLastPathSegment());

            EagleExecutors.CachePool.execute(() -> {
                // 将相册中的图片读取，并生成压缩位图
                Logger.i("相册：压缩用户选中的图片：开始");
                Bitmap bitmap = EagleBitmap.getCompressedBitmap(EagleManager.getApplicationContext(), uri, 756, 1344);
                Logger.i("相册：压缩用户选中的图片：%s", bitmap != null ? "成功" : "失败");
                if (bitmap == null) {
                    EagleBridge.dispatchEventToScript(OnImagePickResult, EagleJsonTool.newObject().put("status", ErrorParseImageFailed).build());
                    return;
                }

                // 将 Bitmap 转换为 Base64 返回
                String result = EagleBitmap.bitmap2Base64(bitmap);
                if (TextUtils.isEmpty(result)) {
                    result = "";
                }
                EagleBitmap.recycleBitmap(bitmap);
                EagleBridge.dispatchEventToScript(OnImagePickResult, EagleJsonTool.newObject().put("status", Suc).put("data", EagleJsonTool.newObject().put("b64", result).build()).build());

                //                // 将压缩位图保存到应用缓存目录
                //                File bitmapFile = new File(GameCommon.getApplicationContext().getExternalCacheDir(), uri.getLastPathSegment() + ".jpg");
                //                Logger.i("相册：保存压缩后的图片到缓存目录：开始 %s", bitmapFile.getAbsolutePath());
                //                boolean suc = FileUtil.saveBitmapToCacheDir(bitmap, bitmapFile);
                //                Logger.i("相册：保存压缩后的图片到缓存目录：%s %s", suc ? "成功" : "失败", bitmapFile.getAbsolutePath());
                //                    Jsb.dispatchEventToScript(OnImagePickResult, Json.newObject().put("status", ErrorSaveImageFailed).build());
                //                if (!suc) {
                //                } else {
                //                    Jsb.dispatchEventToScript(OnImagePickResult, Json.newObject().put("status", Suc).put("data", Json.newObject().put("abs_path", bitmapFile.getAbsolutePath()).build()).build());
                //                }

            });
        }
    }

    /**
     * 打开相册
     */
    private static void openGallery() {
        Logger.i("相册：将打开相册让用户挑选一个图片");
        Activity activity = GlobalObject.getActivity();
        if (activity == null) {
            return;
        }

        // 应用内打开一个半屏的照片选择界面
        Intent intent = new Intent(Intent.ACTION_GET_CONTENT);
        intent.setType("image/*");
        activity.startActivityForResult(intent, PICK_IMAGE_REQUEST_CODE);

        //        // 跳出应用，到一个新的应用选择照片（因为离开了原来的应用，可能会导致原来的应用进入后台断开 socket）
        //        Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
        //        activity.startActivityForResult(intent, PICK_IMAGE_REQUEST_CODE);
    }

    @Override
    public String eagleName() {
        return "gallery";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "pick_image": {
                openGallery();
                return null;
            }
        }
        return super.run(requestModel);
    }

    @Override
    public void runAsync(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "get_image_b64":
                String filePath = requestModel.data.optString("file_path");
                EagleExecutors.CachePool.execute(() -> {
                    String result = EagleFile.getBitmapBase64(filePath);
                    EagleBridge.asyncCallBack(requestModel, EagleStatus.Suc, EagleJsonTool.newObject().put("b64", result == null ? "" : result).build());
                });
                break;
            default:
                super.runAsync(requestModel);
                break;
        }
    }
}
