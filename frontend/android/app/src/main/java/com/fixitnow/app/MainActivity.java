package com.fixitnow.app;

import android.os.Bundle;
import android.os.Build;
import android.content.pm.PackageManager;
import android.webkit.WebSettings;
import android.webkit.WebView;

import com.getcapacitor.BridgeActivity;

public class MainActivity extends BridgeActivity {

    private static final int LOCAL_NETWORK_PERMISSION_CODE = 1001;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Allow HTTP requests from the WebView.
        WebView webView = getBridge().getWebView();

        if (webView != null) {
            WebSettings settings = webView.getSettings();
            settings.setMixedContentMode(
                WebSettings.MIXED_CONTENT_ALWAYS_ALLOW
            );
        }

        // Request local network permission on Android 17+.
        if (Build.VERSION.SDK_INT >= 37) {
            if (checkSelfPermission(
                    "android.permission.ACCESS_LOCAL_NETWORK"
                ) != PackageManager.PERMISSION_GRANTED) {

                requestPermissions(
                    new String[]{
                        "android.permission.ACCESS_LOCAL_NETWORK"
                    },
                    LOCAL_NETWORK_PERMISSION_CODE
                );
            }
        }
    }
}
