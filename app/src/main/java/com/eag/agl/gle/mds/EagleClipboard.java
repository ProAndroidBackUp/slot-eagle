package com.eag.agl.gle.mds;

import android.app.Activity;
import android.content.ClipData;
import android.content.ClipDescription;
import android.content.ClipboardManager;
import android.content.Context;
import android.text.TextUtils;

import androidx.annotation.NonNull;

import com.cocos.lib.GlobalObject;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;
import com.orhanobut.logger.Logger;

import org.json.JSONObject;

public class EagleClipboard extends Eagle {

    @Override
    public String eagleName() {
        return "clipboard";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            // 从粘贴板获取文本
            case "get_text": {
                try {
                    Activity activity = GlobalObject.getActivity();
                    if (activity == null) {
                        return null;
                    }
                    ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                    if (clipboard == null || !clipboard.hasPrimaryClip()) {
                        return null;
                    }
                    ClipDescription desc = clipboard.getPrimaryClipDescription();
                    if (desc == null || !desc.hasMimeType(ClipDescription.MIMETYPE_TEXT_PLAIN)) {
                        return null;
                    }
                    ClipData clip = clipboard.getPrimaryClip();
                    if (clip == null || clip.getItemCount() <= 0) {
                        return null;
                    }
                    ClipData.Item item = clip.getItemAt(0);
                    if (item == null) {
                        return null;
                    }
                    CharSequence cs = item.getText();
                    if (cs == null) {
                        return null;
                    }
                    return EagleJsonTool.newObject().put("text", cs.toString()).build();
                } catch (Exception e) {
                    Logger.e(e, "");
                }
                return null;
            }
            // 复制文本到粘贴板
            case "set_text": {
                Activity activity = GlobalObject.getActivity();
                if (activity == null) {
                    return null;
                }
                String text = requestModel.data.optString("text");
                if (TextUtils.isEmpty(text)) {
                    return null;
                }
                activity.runOnUiThread(() -> {
                    try {
                        ClipboardManager clipboard = (ClipboardManager) activity.getSystemService(Context.CLIPBOARD_SERVICE);
                        if (clipboard == null) {
                            return;
                        }
                        ClipData clip = ClipData.newPlainText("Copied Text", text);
                        clipboard.setPrimaryClip(clip);
                    } catch (Exception e) {
                        Logger.e(e, "");
                    }
                });
                return null;
            }
        }
        return super.run(requestModel);
    }
}
