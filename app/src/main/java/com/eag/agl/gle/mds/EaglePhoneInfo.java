package com.eag.agl.gle.mds;

import android.content.Context;
import android.telephony.TelephonyManager;

import androidx.annotation.NonNull;

import com.eag.agl.gle.EagleManager;
import com.eag.agl.gle.md.Eagle;
import com.eag.agl.gle.md.EagleExceptionFunction;
import com.eag.agl.gle.md.EagleExceptionParams;
import com.eag.agl.gle.md.EagleRequestModel;
import com.eag.agl.gle.utils.EagleJsonTool;

import org.json.JSONObject;

public class EaglePhoneInfo extends Eagle {
    @Override
    public String eagleName() {
        return "phone";
    }

    @Override
    public JSONObject run(@NonNull EagleRequestModel requestModel) throws EagleExceptionFunction, EagleExceptionParams {
        switch (requestModel.function) {
            case "has_sim_card": {
                TelephonyManager tm = (TelephonyManager) EagleManager.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                boolean hasSimCard;
                switch (tm.getSimState()) {
                    case TelephonyManager.SIM_STATE_ABSENT:
                    case TelephonyManager.SIM_STATE_UNKNOWN:
                        hasSimCard = false;
                        break;
                    default:
                        hasSimCard = true;
                        break;
                }
                return EagleJsonTool.newObject().put("has_sim_card", hasSimCard).build();
            }
            case "sim_operator": {
                TelephonyManager tm = (TelephonyManager) EagleManager.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                return EagleJsonTool.newObject().put("sim_operator", tm.getSimOperator()).build();
            }
            case "sim_operator_name": {
                TelephonyManager tm = (TelephonyManager) EagleManager.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                return EagleJsonTool.newObject().put("sim_operator_name", tm.getSimOperatorName()).build();
            }
            case "network_operator": {
                TelephonyManager tm = (TelephonyManager) EagleManager.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                return EagleJsonTool.newObject().put("network_operator", tm.getNetworkOperator()).build();
            }
            case "network_operator_name": {
                TelephonyManager tm = (TelephonyManager) EagleManager.getApplicationContext().getSystemService(Context.TELEPHONY_SERVICE);
                return EagleJsonTool.newObject().put("network_operator_name", tm.getNetworkOperatorName()).build();
            }
        }
        return super.run(requestModel);
    }
}
