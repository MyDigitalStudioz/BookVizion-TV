package com.digitalstudioz.bookvizion;

import android.app.Dialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends android.app.Activity {
    private static final String TAG = "BookVizion";
    private static final String PREFS = "bookvizion";
    private static final String KEY_CHANNEL = "channel";
    private static final String STABLE = "https://mydigitalstudioz.github.io/3D-Flip-BookVizon/";
    private static final String FULL = "https://mydigitalstudioz.github.io/BookVizion-Library/";
    private static final String VERSION_URL = "https://raw.githubusercontent.com/MyDigitalStudioz/BookVizion-TV/main/version.json";

    private WebView webView;
    private View gear;
    private String remoteJs = "";
    private Dialog settingsDialog;
    private boolean applyingChannel;
    private String pendingApkUrl = "";
    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        hideSystemUi();
        webView = findViewById(R.id.web);
        gear = findViewById(R.id.gear);
        remoteJs = readAsset("remote.js");
        configureWebView();
        gear.setOnClickListener(v -> openSettings());
        gear.setOnFocusChangeListener((v, hasFocus) -> v.setAlpha(hasFocus ? 1f : 0.72f));
        webView.loadUrl(channelUrl());
    }

    private void configureWebView() {
        WebSettings settings = webView.getSettings();
        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setCacheMode(WebSettings.LOAD_DEFAULT);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setUseWideViewPort(true);
        settings.setLoadWithOverviewMode(true);
        webView.setBackgroundColor(Color.TRANSPARENT);
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                return scheme == null || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme));
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                act("mode", value -> Log.i(TAG, "reader " + unquote(value)));
                webView.requestFocus();
            }
        });
    }

    private String channelUrl() {
        return "full".equals(prefs().getString(KEY_CHANNEL, "stable")) ? FULL : STABLE;
    }

    private SharedPreferences prefs() {
        return getSharedPreferences(PREFS, MODE_PRIVATE);
    }

    private boolean isOnChannel() {
        String url = webView.getUrl();
        if (url == null) return true;
        Uri here = Uri.parse(url);
        Uri home = Uri.parse(channelUrl());
        if (here.getHost() == null || home.getHost() == null) return false;
        return here.getHost().equalsIgnoreCase(home.getHost())
                && normPath(here.getPath()).equals(normPath(home.getPath()));
    }

    private static String normPath(String path) {
        if (path == null || path.isEmpty()) return "/";
        if (path.endsWith("/index.html")) path = path.substring(0, path.length() - "index.html".length());
        if (!path.endsWith("/")) path = path + "/";
        return path;
    }

    private void loadChannel() {
        webView.loadUrl(channelUrl());
    }

    private void act(String name, android.webkit.ValueCallback<String> callback) {
        webView.evaluateJavascript(remoteJs + ";window.__bvAct('" + name + "')", callback);
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        if (settingsDialog != null && settingsDialog.isShowing()) {
            return super.dispatchKeyEvent(event);
        }
        int code = event.getKeyCode();
        boolean remote = code == KeyEvent.KEYCODE_DPAD_LEFT
                || code == KeyEvent.KEYCODE_DPAD_RIGHT
                || code == KeyEvent.KEYCODE_DPAD_UP
                || code == KeyEvent.KEYCODE_DPAD_CENTER
                || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BUTTON_SELECT
                || code == KeyEvent.KEYCODE_BACK
                || code == KeyEvent.KEYCODE_MENU;
        if (!remote) return super.dispatchKeyEvent(event);
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return true;
        if (gear.hasFocus()) {
            if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                    || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A) {
                openSettings();
                return true;
            }
            if (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_BACK) {
                webView.requestFocus();
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
        if (code == KeyEvent.KEYCODE_DPAD_UP || code == KeyEvent.KEYCODE_MENU) {
            gear.requestFocus();
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_LEFT) {
            act("left", value -> Log.i(TAG, "key left " + unquote(value)));
            logModeSoon();
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_RIGHT) {
            act("right", value -> Log.i(TAG, "key right " + unquote(value)));
            logModeSoon();
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_CENTER || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BUTTON_SELECT) {
            act("select", value -> Log.i(TAG, "key select " + unquote(value)));
            return true;
        }
        if (code == KeyEvent.KEYCODE_BACK) {
            onRemoteBack();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private void logModeSoon() {
        handler.postDelayed(() -> act("mode", value -> Log.i(TAG, "reader " + unquote(value))), 700);
    }

    private void onRemoteBack() {
        if (!isOnChannel()) {
            loadChannel();
            return;
        }
        act("back", value -> {
            String result = unquote(value);
            if ("at-shelf".equals(result) || "no-shelf".equals(result) || result.isEmpty()) {
                runOnUiThread(this::finish);
            }
        });
    }

    private void openSettings() {
        if (settingsDialog != null && settingsDialog.isShowing()) return;
        Dialog dialog = new Dialog(this);
        dialog.setContentView(R.layout.dialog_settings);
        dialog.setCancelable(true);
        RadioGroup group = dialog.findViewById(R.id.channelGroup);
        RadioButton stable = dialog.findViewById(R.id.channelStable);
        RadioButton full = dialog.findViewById(R.id.channelFull);
        TextView status = dialog.findViewById(R.id.updateStatus);
        TextView about = dialog.findViewById(R.id.aboutText);
        Button download = dialog.findViewById(R.id.downloadBtn);
        about.setText("BookVizion " + versionName());
        applyingChannel = true;
        if ("full".equals(prefs().getString(KEY_CHANNEL, "stable"))) full.setChecked(true);
        else stable.setChecked(true);
        applyingChannel = false;
        group.setOnCheckedChangeListener((g, checkedId) -> {
            if (applyingChannel) return;
            String next = checkedId == R.id.channelFull ? "full" : "stable";
            if (next.equals(prefs().getString(KEY_CHANNEL, "stable"))) return;
            prefs().edit().putString(KEY_CHANNEL, next).apply();
            dialog.dismiss();
            loadChannel();
        });
        dialog.findViewById(R.id.refreshBtn).setOnClickListener(v -> {
            webView.clearCache(true);
            webView.reload();
            dialog.dismiss();
        });
        dialog.findViewById(R.id.updateBtn).setOnClickListener(v -> checkForUpdates(status, download));
        download.setOnClickListener(v -> {
            if (pendingApkUrl == null || pendingApkUrl.isEmpty()) return;
            try {
                startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(pendingApkUrl)));
            } catch (Exception err) {
                status.setText("Couldn't open the update.");
            }
        });
        settingsDialog = dialog;
        dialog.setOnDismissListener(d -> settingsDialog = null);
        dialog.show();
        (full.isChecked() ? full : stable).requestFocus();
    }

    private void checkForUpdates(TextView status, Button download) {
        status.setText("Checking…");
        download.setVisibility(View.GONE);
        pendingApkUrl = "";
        int installed = versionCode();
        new Thread(() -> {
            try {
                HttpURLConnection connection = (HttpURLConnection) new URL(VERSION_URL).openConnection();
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Accept", "application/json");
                int code = connection.getResponseCode();
                InputStream stream = code >= 200 && code < 300 ? connection.getInputStream() : connection.getErrorStream();
                String body = readStream(stream);
                if (code < 200 || code >= 300) throw new IllegalStateException("HTTP " + code);
                JSONObject json = new JSONObject(body);
                int latest = json.getInt("latestVersionCode");
                String apkUrl = json.optString("apkUrl", "");
                runOnUiThread(() -> {
                    if (latest > installed && apkUrl.length() > 0) {
                        pendingApkUrl = apkUrl;
                        status.setText("Version " + latest + " is available.");
                        download.setVisibility(View.VISIBLE);
                        download.requestFocus();
                    } else {
                        status.setText("You're up to date.");
                    }
                });
            } catch (Exception err) {
                Log.w(TAG, "update check failed", err);
                runOnUiThread(() -> status.setText("Couldn't check for updates."));
            }
        }).start();
    }

    private int versionCode() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionCode;
        } catch (Exception err) {
            return 1;
        }
    }

    private String versionName() {
        try {
            PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            return info.versionName == null ? "1.0.0" : info.versionName;
        } catch (Exception err) {
            return "1.0.0";
        }
    }

    private String readAsset(String name) {
        try (InputStream in = getAssets().open(name)) {
            return readStream(in);
        } catch (Exception err) {
            Log.e(TAG, "missing " + name, err);
            return "";
        }
    }

    private static String readStream(InputStream in) throws Exception {
        if (in == null) return "";
        BufferedReader reader = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8));
        StringBuilder out = new StringBuilder();
        String line;
        while ((line = reader.readLine()) != null) out.append(line).append('\n');
        return out.toString();
    }

    private static String unquote(String raw) {
        if (raw == null || "null".equals(raw)) return "";
        if (raw.length() >= 2 && raw.charAt(0) == '"') {
            return raw.substring(1, raw.length() - 1);
        }
        return raw;
    }

    private void hideSystemUi() {
        View decor = getWindow().getDecorView();
        decor.setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                        | View.SYSTEM_UI_FLAG_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                        | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION
                        | View.SYSTEM_UI_FLAG_LAYOUT_STABLE);
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) hideSystemUi();
    }
}
