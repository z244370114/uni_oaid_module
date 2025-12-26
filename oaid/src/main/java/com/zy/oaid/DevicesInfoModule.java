package com.zy.oaid;

import android.content.Context;
import android.provider.Settings;
import android.util.Log;

import com.bun.miitmdid.core.InfoCode;
import com.bun.miitmdid.core.MdidSdkHelper;

import org.json.JSONException;
import org.json.JSONObject;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import io.dcloud.feature.uniapp.annotation.UniJSMethod;
import io.dcloud.feature.uniapp.bridge.UniJSCallback;
import io.dcloud.feature.uniapp.common.UniModule;

public class DevicesInfoModule extends UniModule {
    String TAG = "DevicesInfoModule";
    public static String oaid = "";

    @UniJSMethod(uiThread = true)
    public void getOAID(JSONObject options, UniJSCallback callback) {
        String certInit = null;
        try {
            certInit = options.getString("certInit");
            boolean result = MdidSdkHelper.InitCert(mUniSDKInstance.getContext(), certInit);
            MdidSdkHelper.setGlobalTimeout(5000);
            int code = MdidSdkHelper.InitSdk(mUniSDKInstance.getContext(), true, idSupplier -> {
                Log.e(TAG, "getOAID--" + idSupplier.getOAID());
                oaid = idSupplier.getOAID();
                callback.invoke(oaid);
            });
            if (code != InfoCode.INIT_INFO_RESULT_OK && code != InfoCode.INIT_INFO_RESULT_DELAY) {
                Log.d("AOID NOT Ok", String.valueOf(code));
                String androidId = getAndroidId(mUniSDKInstance.getContext());
                if (androidId.isEmpty()) {
                    oaid = UUID.randomUUID().toString();
                } else {
                    oaid = androidId;
                }
                callback.invoke(oaid);
            }
        } catch (JSONException e) {
            callback.invoke(e.getMessage());
            throw new RuntimeException(e);
        }
    }

    public String getAndroidId(Context context) {
        return Settings.Secure.getString(context.getContentResolver(), Settings.Secure.ANDROID_ID);
    }
}