```java
package com.worlddominance.ultimate;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.app.AlertDialog;
import android.bluetooth.BluetoothAdapter;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

public class MainActivity extends Activity {
    private static final String LIVE_URL =
            "https://2012mohamedachour30-code.github.io/WorldDominance/app/src/main/assets/index.html";
    private static final String FALLBACK_URL = "file:///android_asset/index.html";
    private static final int REQ_P2P_PERMS = 2042;

    private WebView webView;
    private boolean fallbackLoaded = false;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        webView = new WebView(this);
        setContentView(webView);

        WebSettings s = webView.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setCacheMode(WebSettings.LOAD_DEFAULT);
        s.setMediaPlaybackRequiresUserGesture(false);

        webView.addJavascriptInterface(new AndroidP2PBridge(), "AndroidP2P");
        webView.setWebChromeClient(new WebChromeClient());
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame() && !fallbackLoaded) {
                    fallbackLoaded = true;
                    view.loadUrl(FALLBACK_URL);
                }
            }
        });

        webView.loadUrl(LIVE_URL);
    }

    private void ensureP2PPermissions() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.M) return;
        List<String> needed = new ArrayList<>();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_CONNECT) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.BLUETOOTH_CONNECT);
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_SCAN) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.BLUETOOTH_SCAN);
            if (checkSelfPermission(Manifest.permission.BLUETOOTH_ADVERTISE) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.BLUETOOTH_ADVERTISE);
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(Manifest.permission.NEARBY_WIFI_DEVICES) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.NEARBY_WIFI_DEVICES);
        } else {
            if (checkSelfPermission(Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED)
                needed.add(Manifest.permission.ACCESS_FINE_LOCATION);
        }
        if (!needed.isEmpty()) {
            requestPermissions(needed.toArray(new String[0]), REQ_P2P_PERMS);
        }
    }

    private class AndroidP2PBridge {
        @JavascriptInterface
        public boolean isOfflineSupported() {
            return true;
        }

        @JavascriptInterface
        public void startOfflineLobby() {
            runOnUiThread(() -> {
                ensureP2PPermissions();
                String[] options = new String[]{
                        "🔵 تفعيل البلوتوث والاكتشاف",
                        "📡 فتح إعدادات Wi‑Fi Direct",
                        "📶 فتح نقطة الاتصال (Hotspot) للعب المحلي"
                };
                new AlertDialog.Builder(MainActivity.this)
                        .setTitle("اللعب المحلي بدون إنترنت")
                        .setItems(options, (d, which) -> {
                            try {
                                if (which == 0) {
                                    Intent bt = new Intent(BluetoothAdapter.ACTION_REQUEST_DISCOVERABLE);
                                    bt.putExtra(BluetoothAdapter.EXTRA_DISCOVERABLE_DURATION, 300);
                                    startActivity(bt);
                                } else if (which == 1) {
                                    startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS));
                                } else {
                                    Intent hs = new Intent(Settings.ACTION_WIRELESS_SETTINGS);
                                    startActivity(hs);
                                }
                            } catch (Exception e) {
                                Toast.makeText(MainActivity.this,
                                        "افتح إعدادات الهاتف يدوياً لتفعيل الاتصال المحلي.",
                                        Toast.LENGTH_SHORT).show();
                            }
                        })
                        .setNegativeButton("إغلاق", null)
                        .show();
            });
        }
    }

    @Override
    public void onBackPressed() {
        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
```
