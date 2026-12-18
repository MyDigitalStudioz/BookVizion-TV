package com.digitalstudioz.bookvizion;

import android.app.Dialog;
import android.content.ClipData;
import android.content.ComponentName;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageInfo;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.provider.Settings;
import android.util.Log;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Button;
import android.widget.ProgressBar;
import android.widget.RadioButton;
import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.widget.TextView;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;

public class MainActivity extends android.app.Activity {
    private static final String TAG = "BookVizion";
    private static final String PREFS = "bookvizion";
    private static final String KEY_CHANNEL = "channel";
    private static final String KEY_SEEN_CODE = "seenVersionCode";
    private static final String STABLE = "https://mydigitalstudioz.github.io/3D-Flip-BookVizon/";
    /* ?app=<versionCode> splits the WebView HTTP cache from the previous build. GitHub Pages' CDN ignores the query string, so this does not refresh the edge cache. The first launch after a versionCode change clears the WebView cache once before this load. */
    private static final String FULL = "https://mydigitalstudioz.github.io/BookVizion-Library/?app=16";
    private static final String VERSION_URL = "https://raw.githubusercontent.com/MyDigitalStudioz/BookVizion-TV/main/version.json";
    private static final String INSTALLER_PACKAGE = "com.android.packageinstaller";

    private static final String HEADER_SETTINGS =
            "(function(){var b=document.getElementById('tvSettingsBtn');"
                    + "if(!b||!b.classList.contains('tv-focus'))return 'no';"
                    + "if(!document.body.classList.contains('shelf-open'))return 'no';"
                    + "var root=document.documentElement;"
                    + "if(root.classList.contains('tv-panel')||root.classList.contains('tv-exit'))return 'no';"
                    + "return 'settings';})()";

    private static final String EXIT_BRIDGE =
            "(function(){"
                    + "if(window.__bvExitBridge)return;"
                    + "window.__bvExitBridge=1;"
                    + "window.addEventListener('message',function(ev){"
                    + "var d=ev&&ev.data;"
                    + "if(!d||d.source!=='bookvizion-library'||d.type!=='bookvizion-exit')return;"
                    + "try{if(window.BookVizionAndroid)window.BookVizionAndroid.exit();}catch(e){}"
                    + "});"
                    + "})();";

    private WebView webView;
    private View gear;
    private View loadingVeil;
    private View loadStack;
    private ProgressBar loadBar;
    private TextView loadPercent;
    private int shownProgress;
    private long loadStartedAt;
    private View offline;
    private View offlineRetry;
    private String remoteJs = "";
    private Dialog settingsDialog;
    private boolean coverLoad;
    private int paintTries;
    private int paintedSeen;
    private String pendingApkUrl = "";
    private File pendingApkFile;
    private TextView updateStatusView;
    private boolean downloading;
    private boolean resumeInstall;
    private boolean mainFrameFailed;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable paintPoll = new Runnable() {
        @Override
        public void run() {
            if (!coverLoad) return;
            act("painted", value -> {
                boolean painted = "yes".equals(unquote(value));
                if (isFullChannel()) {
                    /* Full: the page tells us when the shelf and its covers are up (shelfReady). The poll is only a safety net:
                       hide once the shelf has been painted for ~14 s with no signal (an older cached page), or after 60 s regardless. */
                    if (painted) paintedSeen++;
                    boolean give = paintedSeen > 56 || paintTries++ > 240;
                    if (give) hideVeil();
                    else handler.postDelayed(paintPoll, 250);
                    return;
                }
                if (painted) {
                    hideVeil();
                } else if (paintTries++ < 40) {
                    handler.postDelayed(paintPoll, 250);
                } else {
                    hideVeil();
                }
            });
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);
        hideSystemUi();
        webView = findViewById(R.id.web);
        gear = findViewById(R.id.gear);
        loadingVeil = findViewById(R.id.loadingVeil);
        loadStack = findViewById(R.id.loadStack);
        loadBar = findViewById(R.id.loadBar);
        loadPercent = findViewById(R.id.loadPercent);
        placeLoader();
        offline = findViewById(R.id.offline);
        offlineRetry = findViewById(R.id.offlineRetry);
        remoteJs = readAsset("remote.js");
        configureWebView();
        clearWebViewCacheOnVersionChange();
        offlineRetry.setOnClickListener(v -> retryChannel());
        gear.setOnClickListener(v -> openSettings());
        gear.setOnFocusChangeListener((v, hasFocus) -> {
            v.setAlpha(hasFocus ? 1f : 0.72f);
            v.setScaleX(hasFocus ? 1.12f : 1f);
            v.setScaleY(hasFocus ? 1.12f : 1f);
        });
        beginCoveredLoad(this::loadChannel);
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
        webView.addJavascriptInterface(new PageBridge(), "BookVizionAndroid");
        webView.setWebChromeClient(new WebChromeClient() {
            @Override
            public void onProgressChanged(WebView view, int newProgress) {
                if (coverLoad) setLoadProgress(newProgress);
            }

            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage message) {
                if (message != null && message.message() != null && message.message().startsWith("BVFOLD ")) {
                    Log.i(TAG, message.message());
                }
                return super.onConsoleMessage(message);
            }
        });
        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String scheme = uri.getScheme();
                return scheme == null || (!"https".equalsIgnoreCase(scheme) && !"http".equalsIgnoreCase(scheme));
            }

            @Override
            public void onPageStarted(WebView view, String url, android.graphics.Bitmap favicon) {
                Log.i(TAG, "page " + url);
                mainFrameFailed = false;
                injectAppVersion();
                if (coverLoad) {
                    veilOn();
                    resetLoadProgress();
                    handler.removeCallbacks(paintPoll);
                }
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, android.webkit.WebResourceError error) {
                if (request == null || !request.isForMainFrame()) return;
                mainFrameFailed = true;
                showOffline();
            }

            @Override
            public void onReceivedHttpError(WebView view, WebResourceRequest request, android.webkit.WebResourceResponse errorResponse) {
                if (request == null || !request.isForMainFrame() || errorResponse == null) return;
                if (errorResponse.getStatusCode() < 400) return;
                mainFrameFailed = true;
                showOffline();
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                view.getSettings().setCacheMode(WebSettings.LOAD_DEFAULT);
                installExitBridge();
                if (mainFrameFailed) {
                    coverLoad = false;
                    handler.removeCallbacks(paintPoll);
                    veilOff(false);
                    return;
                }
                if (offline.getVisibility() == View.VISIBLE) hideOffline();
                if (url != null && url.contains("bv=")) {
                    view.evaluateJavascript(
                            "(function(){try{var n=performance.getEntriesByType('navigation')[0];return n?JSON.stringify({name:n.name,type:n.type,transferSize:n.transferSize,encodedBodySize:n.encodedBodySize,decodedBodySize:n.decodedBodySize,duration:Math.round(n.duration)}):'none';}catch(e){return 'err';}})()",
                            val -> Log.i(TAG, "refresh-nav " + unquote(val)));
                }
                act("mode", value -> Log.i(TAG, "reader " + unquote(value)));
                if (coverLoad) schedulePaintPoll();
                else if (!gear.hasFocus() && (settingsDialog == null || !settingsDialog.isShowing())) {
                    webView.requestFocus();
                }
            }
        });
    }

    private String channelUrl() {
        return isFullChannel() ? FULL : STABLE;
    }

    private boolean isFullChannel() {
        return "full".equals(prefs().getString(KEY_CHANNEL, "full"));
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

    /* Once per versionCode, before the first load. Later launches in this version keep the WebView cache. Does not clear DOM storage, so a saved channel and reading place stay. */
    private void clearWebViewCacheOnVersionChange() {
        int now = versionCode();
        int seen = prefs().getInt(KEY_SEEN_CODE, -1);
        if (seen == now) {
            Log.i(TAG, "WebView cache kept; seen versionCode " + now);
            return;
        }
        webView.clearCache(true);
        prefs().edit().putInt(KEY_SEEN_CODE, now).apply();
        Log.i(TAG, "cleared WebView cache once; versionCode " + seen + " -> " + now);
    }

    private void loadChannel() {
        webView.loadUrl(channelUrl());
    }

    private void chooseChannel(String next) {
        prefs().edit().putString(KEY_CHANNEL, next).apply();
        if (settingsDialog != null) settingsDialog.dismiss();
        beginCoveredLoad(this::loadChannel);
    }

    private void act(String name, android.webkit.ValueCallback<String> callback) {
        webView.evaluateJavascript(remoteJs + ";window.__bvAct('" + name + "')", callback);
    }

    private void showVeil() {
        coverLoad = true;
        paintTries = 0;
        paintedSeen = 0;
        loadStartedAt = SystemClock.elapsedRealtime();
        resetLoadProgress();
        veilOn();
        loadingVeil.bringToFront();
        Log.i(TAG, "BVLOAD start");
    }

    /* The mock's bar is 41.1% of the width and sits just above the bottom edge. Fractions, so a 1080p stick and a 720p stick match the plate. */
    private void placeLoader() {
        android.util.DisplayMetrics dm = getResources().getDisplayMetrics();
        int w = dm.widthPixels;
        int h = dm.heightPixels;
        android.view.ViewGroup.MarginLayoutParams bar = (android.view.ViewGroup.MarginLayoutParams) loadBar.getLayoutParams();
        bar.width = Math.round(w * 0.411f);
        bar.topMargin = Math.round(h * 0.016f);
        loadBar.setLayoutParams(bar);
        View caption = findViewById(R.id.loadCaption);
        android.view.ViewGroup.MarginLayoutParams cap = (android.view.ViewGroup.MarginLayoutParams) caption.getLayoutParams();
        cap.topMargin = Math.round(h * 0.018f);
        caption.setLayoutParams(cap);
        loadStack.setPadding(0, 0, 0, Math.round(h * 0.042f));
    }

    private void resetLoadProgress() {
        shownProgress = 0;
        if (loadBar != null) loadBar.setProgress(0);
        if (loadPercent != null) loadPercent.setText("LOADING... 0%");
    }

    /* WebView progress fills the bar up to 92. 100 is only the shelf-ready handoff, so a finished document is not treated as a painted shelf. */
    private void setLoadProgress(int pct) {
        int next = Math.max(0, Math.min(pct, 100));
        if (coverLoad) next = Math.min(next, 92);
        if (next < shownProgress) return;
        shownProgress = next;
        if (loadBar != null) loadBar.setProgress(shownProgress);
        if (loadPercent != null) loadPercent.setText("LOADING... " + shownProgress + "%");
    }

    private void veilOn() {
        loadingVeil.animate().cancel();
        loadingVeil.setAlpha(1f);
        loadingVeil.setVisibility(View.VISIBLE);
    }

    private void veilOff(boolean fade) {
        loadingVeil.animate().cancel();
        if (!fade || loadingVeil.getVisibility() != View.VISIBLE) {
            loadingVeil.setVisibility(View.GONE);
            loadingVeil.setAlpha(1f);
            return;
        }
        loadingVeil.animate().alpha(0f).setDuration(420).setListener(new AnimatorListenerAdapter() {
            private boolean cancelled;

            @Override
            public void onAnimationCancel(Animator animation) {
                cancelled = true;
            }

            @Override
            public void onAnimationEnd(Animator animation) {
                loadingVeil.animate().setListener(null);
                if (cancelled) return;
                loadingVeil.setVisibility(View.GONE);
                loadingVeil.setAlpha(1f);
            }
        });
    }

    private void hideVeil() {
        if (!coverLoad) return;
        coverLoad = false;
        handler.removeCallbacks(paintPoll);
        setLoadProgress(100);
        Log.i(TAG, "BVLOAD ready " + (SystemClock.elapsedRealtime() - loadStartedAt) + "ms");
        veilOff(true);
        if (offline.getVisibility() == View.VISIBLE) return;
        if (!gear.hasFocus() && (settingsDialog == null || !settingsDialog.isShowing())) {
            webView.requestFocus();
        }
    }

    private void schedulePaintPoll() {
        handler.removeCallbacks(paintPoll);
        handler.post(paintPoll);
    }

    private void beginCoveredLoad(Runnable load) {
        showVeil();
        handler.removeCallbacks(paintPoll);
        load.run();
    }

    private boolean isSelectKey(int code) {
        return code == KeyEvent.KEYCODE_DPAD_CENTER
                || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BUTTON_SELECT;
    }

    @Override
    public boolean dispatchKeyEvent(KeyEvent event) {
        int code = event.getKeyCode();
        if (code == KeyEvent.KEYCODE_MENU) {
            if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return true;
            if (offline.getVisibility() != View.VISIBLE && libraryPage()) openPageSettings();
            else openSettings();
            return true;
        }
        if (offline.getVisibility() == View.VISIBLE) {
            if (code == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getRepeatCount() == 0) {
                finish();
                return true;
            }
            return super.dispatchKeyEvent(event);
        }
        if (settingsDialog != null && settingsDialog.isShowing()) {
            if (settingsDialog.dispatchKeyEvent(event)) return true;
            return super.dispatchKeyEvent(event);
        }
        if (coverLoad && loadingVeil.getVisibility() == View.VISIBLE) {
            if (code == KeyEvent.KEYCODE_BACK
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getRepeatCount() == 0) {
                finish();
            }
            return true;
        }
        boolean remote = code == KeyEvent.KEYCODE_DPAD_LEFT
                || code == KeyEvent.KEYCODE_DPAD_RIGHT
                || code == KeyEvent.KEYCODE_DPAD_UP
                || code == KeyEvent.KEYCODE_DPAD_DOWN
                || code == KeyEvent.KEYCODE_DPAD_CENTER
                || code == KeyEvent.KEYCODE_ENTER
                || code == KeyEvent.KEYCODE_NUMPAD_ENTER
                || code == KeyEvent.KEYCODE_BUTTON_A
                || code == KeyEvent.KEYCODE_BUTTON_SELECT
                || code == KeyEvent.KEYCODE_BACK;
        if (!remote) return super.dispatchKeyEvent(event);
        if (libraryPage() && !gear.hasFocus() && pageKeyName(code) != null) {
            if (code == KeyEvent.KEYCODE_DPAD_RIGHT
                    && event.getAction() == KeyEvent.ACTION_DOWN
                    && event.getRepeatCount() == 0) {
                webView.evaluateJavascript(HEADER_SETTINGS, value -> {
                    if ("settings".equals(unquote(value))) runOnUiThread(this::focusGear);
                });
            }
            if (event.getAction() == KeyEvent.ACTION_DOWN || event.getAction() == KeyEvent.ACTION_UP) {
                dispatchPageKey(event);
            }
            return true;
        }
        if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return true;
        if (gear.hasFocus()) {
            if (isSelectKey(code)) {
                openSettings();
                return true;
            }
            if (libraryPage() && (code == KeyEvent.KEYCODE_DPAD_LEFT || code == KeyEvent.KEYCODE_BACK
                    || code == KeyEvent.KEYCODE_DPAD_DOWN)) {
                gearLeave(code);
                return true;
            }
            if (code == KeyEvent.KEYCODE_DPAD_DOWN || code == KeyEvent.KEYCODE_BACK) {
                webView.requestFocus();
                act("paint", value -> Log.i(TAG, "shelf " + unquote(value)));
                return true;
            }
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_UP) {
            act("up", value -> {
                if ("edge-up".equals(unquote(value))) gear.requestFocus();
            });
            return true;
        }
        if (code == KeyEvent.KEYCODE_DPAD_DOWN) {
            act("down", value -> Log.i(TAG, "key down " + unquote(value)));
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
        if (isSelectKey(code)) {
            act("select", value -> Log.i(TAG, "key select " + unquote(value)));
            return true;
        }
        if (code == KeyEvent.KEYCODE_BACK) {
            onRemoteBack();
            return true;
        }
        return super.dispatchKeyEvent(event);
    }

    private boolean libraryPage() {
        String url = webView.getUrl();
        if (url == null) return false;
        Uri here = Uri.parse(url);
        Uri home = Uri.parse(FULL);
        if (here.getHost() == null || home.getHost() == null) return false;
        return here.getHost().equalsIgnoreCase(home.getHost())
                && normPath(here.getPath()).equals(normPath(home.getPath()));
    }

    private static String pageKeyName(int code) {
        switch (code) {
            case KeyEvent.KEYCODE_DPAD_UP:
                return "ArrowUp";
            case KeyEvent.KEYCODE_DPAD_DOWN:
                return "ArrowDown";
            case KeyEvent.KEYCODE_DPAD_LEFT:
                return "ArrowLeft";
            case KeyEvent.KEYCODE_DPAD_RIGHT:
                return "ArrowRight";
            case KeyEvent.KEYCODE_DPAD_CENTER:
            case KeyEvent.KEYCODE_ENTER:
            case KeyEvent.KEYCODE_NUMPAD_ENTER:
            case KeyEvent.KEYCODE_BUTTON_A:
            case KeyEvent.KEYCODE_BUTTON_SELECT:
                return "Enter";
            default:
                return null;
        }
    }

    /* Focus is on the native gear and the Library page is up. In the reader the page owns the return path (its chrome ring);
       on the shelf (or an older page) fall back to the original behaviour. */
    private void gearLeave(int code) {
        String how = code == KeyEvent.KEYCODE_DPAD_LEFT ? "left" : code == KeyEvent.KEYCODE_BACK ? "back" : "down";
        webView.requestFocus();
        webView.evaluateJavascript(
                "(function(){try{return window.__bvGearReturn?window.__bvGearReturn('" + how + "'):'no';}catch(e){return 'no';}})()",
                value -> {
                    if ("yes".equals(unquote(value))) return;
                    if (code == KeyEvent.KEYCODE_DPAD_DOWN) {
                        dispatchPageKeyName("ArrowDown", false, false);
                    } else {
                        restorePageSettings();
                    }
                });
    }

    private void focusGear() {
        webView.evaluateJavascript(
                "(function(){var b=document.getElementById('tvSettingsBtn');if(b)b.classList.remove('tv-focus');})()",
                value -> gear.requestFocus());
    }

    private void restorePageSettings() {
        webView.requestFocus();
        webView.evaluateJavascript(
                "(function(){var b=document.getElementById('tvSettingsBtn');if(b)b.classList.add('tv-focus');})()",
                null);
    }

    private void dispatchPageKey(KeyEvent event) {
        String key = pageKeyName(event.getKeyCode());
        if (key == null) return;
        dispatchPageKeyName(key, event.getAction() == KeyEvent.ACTION_UP, event.getRepeatCount() > 0);
    }

    private void dispatchPageKeyName(String key, boolean up, boolean repeat) {
        String type = up ? "keyup" : "keydown";
        webView.evaluateJavascript(
                "(function(){var ev;try{ev=new KeyboardEvent('" + type + "',{key:'" + key
                        + "',bubbles:true,cancelable:true,repeat:" + repeat + "});}"
                        + "catch(e){ev=new KeyboardEvent('" + type + "',{key:'" + key
                        + "',bubbles:true,cancelable:true});}"
                        + "document.dispatchEvent(ev);})()",
                null);
    }

    private void openPageSettings() {
        webView.requestFocus();
        webView.evaluateJavascript("window.dispatchEvent(new Event('bookvizion-menu'))", null);
    }

    private void injectAppVersion() {
        String ver = versionName().replace("\\", "\\\\").replace("'", "\\'");
        webView.evaluateJavascript("window.__bvAppVersion='" + ver + "';", null);
    }

    private void installExitBridge() {
        injectAppVersion();
        webView.evaluateJavascript(EXIT_BRIDGE, null);
    }

    private void showOffline() {
        coverLoad = false;
        handler.removeCallbacks(paintPoll);
        veilOff(false);
        offline.setVisibility(View.VISIBLE);
        offline.bringToFront();
        gear.bringToFront();
        offlineRetry.requestFocus();
    }

    private void hideOffline() {
        offline.setVisibility(View.GONE);
    }

    private void retryChannel() {
        hideOffline();
        beginCoveredLoad(this::loadChannel);
    }

    private void logModeSoon() {
        handler.postDelayed(() -> act("mode", value -> Log.i(TAG, "reader " + unquote(value))), 700);
    }

    private void onRemoteBack() {
        if (!isOnChannel()) {
            beginCoveredLoad(this::loadChannel);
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
        RadioButton stable = dialog.findViewById(R.id.channelStable);
        RadioButton full = dialog.findViewById(R.id.channelFull);
        Button refresh = dialog.findViewById(R.id.refreshBtn);
        Button update = dialog.findViewById(R.id.updateBtn);
        TextView status = dialog.findViewById(R.id.updateStatus);
        TextView about = dialog.findViewById(R.id.aboutText);
        Button download = dialog.findViewById(R.id.downloadBtn);
        about.setText("BookVizion " + versionName());
        if ("full".equals(prefs().getString(KEY_CHANNEL, "full"))) full.setChecked(true);
        else stable.setChecked(true);
        View.OnKeyListener moveFocus = (v, keyCode, event) -> {
            if (event.getAction() != KeyEvent.ACTION_DOWN || event.getRepeatCount() > 0) return false;
            int dir = 0;
            if (keyCode == KeyEvent.KEYCODE_DPAD_DOWN) dir = View.FOCUS_DOWN;
            else if (keyCode == KeyEvent.KEYCODE_DPAD_UP) dir = View.FOCUS_UP;
            else if (keyCode == KeyEvent.KEYCODE_DPAD_LEFT || keyCode == KeyEvent.KEYCODE_DPAD_RIGHT) return true;
            else return false;
            View next = v.focusSearch(dir);
            if (next != null && next != v) next.requestFocus();
            return true;
        };
        stable.setOnKeyListener(moveFocus);
        full.setOnKeyListener(moveFocus);
        refresh.setOnKeyListener(moveFocus);
        update.setOnKeyListener(moveFocus);
        download.setOnKeyListener(moveFocus);
        stable.setOnClickListener(v -> chooseChannel("stable"));
        full.setOnClickListener(v -> chooseChannel("full"));
        refresh.setOnClickListener(v -> {
            dialog.dismiss();
            beginCoveredLoad(() -> {
                /* reload() can repaint the page already in memory before clearCache finishes, so a newer Library never arrives. Load the channel URL with the cache bypassed for this one navigation, then onPageFinished puts the cache back. */
                webView.clearCache(true);
                webView.getSettings().setCacheMode(WebSettings.LOAD_NO_CACHE);
                /* A new query misses the WebView cache even if clearCache has not finished. Pages ignores the query, so this is the edge's current Library. */
                String base = channelUrl();
                String bust = base + (base.contains("?") ? "&bv=" : "?bv=") + System.currentTimeMillis();
                Log.i(TAG, "refresh " + bust);
                webView.post(() -> webView.loadUrl(bust));
            });
        });
        update.setOnClickListener(v -> checkForUpdates(status, download));
        updateStatusView = status;
        download.setOnClickListener(v -> startUpdateDownload(status, download));
        settingsDialog = dialog;
        dialog.setOnDismissListener(d -> {
            settingsDialog = null;
            if (libraryPage()) restorePageSettings();
        });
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
                connection.setUseCaches(false);
                connection.setConnectTimeout(8000);
                connection.setReadTimeout(8000);
                connection.setRequestProperty("Accept", "application/json");
                connection.setRequestProperty("Cache-Control", "no-cache");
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

    private void startUpdateDownload(TextView status, Button download) {
        if (pendingApkUrl == null || pendingApkUrl.isEmpty() || downloading) return;
        downloading = true;
        download.setEnabled(false);
        status.setText("Downloading…");
        String url = pendingApkUrl;
        new Thread(() -> {
            HttpURLConnection connection = null;
            try {
                File apk = UpdateFileProvider.file(this);
                File parent = apk.getParentFile();
                if (parent != null && !parent.exists() && !parent.mkdirs()) {
                    throw new IllegalStateException("no update folder");
                }
                connection = (HttpURLConnection) new URL(url).openConnection();
                connection.setInstanceFollowRedirects(true);
                connection.setConnectTimeout(15000);
                connection.setReadTimeout(30000);
                connection.setRequestProperty("User-Agent", "BookVizion-TV");
                connection.setRequestProperty("Accept", "application/vnd.android.package-archive,*/*");
                int code = connection.getResponseCode();
                if (code < 200 || code >= 300) throw new IllegalStateException("HTTP " + code);
                try (InputStream in = connection.getInputStream(); OutputStream out = new FileOutputStream(apk)) {
                    byte[] buf = new byte[8192];
                    int n;
                    while ((n = in.read(buf)) >= 0) out.write(buf, 0, n);
                }
                if (apk.length() < 100000) throw new IllegalStateException("download too small");
                runOnUiThread(() -> {
                    downloading = false;
                    download.setEnabled(true);
                    pendingApkFile = apk;
                    handToInstaller(apk, status);
                });
            } catch (Exception err) {
                Log.w(TAG, "update download failed", err);
                runOnUiThread(() -> {
                    downloading = false;
                    download.setEnabled(true);
                    status.setText("Couldn't download the update.");
                });
            } finally {
                if (connection != null) connection.disconnect();
            }
        }).start();
    }

    private boolean needsInstallPermission() {
        return Build.VERSION.SDK_INT >= Build.VERSION_CODES.O
                && !getPackageManager().canRequestPackageInstalls();
    }

    private void handToInstaller(File apk, TextView status) {
        pendingApkFile = apk;
        if (needsInstallPermission()) {
            resumeInstall = true;
            if (status != null) status.setText("Allow BookVizion to install updates, then come back.");
            try {
                Intent settings = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.parse("package:" + getPackageName()));
                settings.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(settings);
            } catch (Exception err) {
                resumeInstall = false;
                Log.w(TAG, "install permission screen failed", err);
                if (status != null) status.setText("Couldn't open install permission.");
            }
            return;
        }
        launchInstaller(apk, status);
    }

    private void launchInstaller(File apk, TextView status) {
        try {
            Uri uri = UpdateFileProvider.uri();
            Intent install = new Intent(Intent.ACTION_VIEW);
            install.setDataAndType(uri, "application/vnd.android.package-archive");
            install.addCategory(Intent.CATEGORY_DEFAULT);
            install.setClipData(ClipData.newRawUri("", uri));
            install.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_ACTIVITY_NEW_TASK);
            install.setPackage(INSTALLER_PACKAGE);
            ResolveInfo info = getPackageManager().resolveActivity(install, 0);
            if (info != null && info.activityInfo != null
                    && INSTALLER_PACKAGE.equals(info.activityInfo.packageName)) {
                install.setComponent(new ComponentName(info.activityInfo.packageName, info.activityInfo.name));
            } else {
                install.setComponent(new ComponentName(INSTALLER_PACKAGE, INSTALLER_PACKAGE + ".InstallStart"));
            }
            grantUriPermission(INSTALLER_PACKAGE, uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(install);
            if (status != null) status.setText("Confirm the install on the next screen.");
        } catch (Exception err) {
            Log.w(TAG, "installer failed", err);
            if (status != null) status.setText("Couldn't open the installer.");
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (!resumeInstall || pendingApkFile == null || !pendingApkFile.isFile()) return;
        if (needsInstallPermission()) return;
        resumeInstall = false;
        launchInstaller(pendingApkFile, updateStatusView);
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

    private final class PageBridge {
        /* Library 2026-12-08+: the shelf and its covers are on screen. Ends the native loading screen on the Full channel. */
        @android.webkit.JavascriptInterface
        public void shelfReady() {
            runOnUiThread(() -> {
                if (isFinishing() || !coverLoad || !isFullChannel()) return;
                hideVeil();
            });
        }

        /* Library tv.js: the gear (channel, refresh, updates) is on the shelf only. The reader hides it. */
        @android.webkit.JavascriptInterface
        public void setOnShelf(boolean onShelf) {
            runOnUiThread(() -> {
                if (isFinishing()) return;
                gear.setVisibility(onShelf ? View.VISIBLE : View.GONE);
                if (!onShelf && gear.hasFocus()) webView.requestFocus();
            });
        }

        /* The shelf header walks Right from SETTINGS to the native gear. The reader bar does not. */
        @android.webkit.JavascriptInterface
        public void focusGear() {
            runOnUiThread(() -> {
                if (!isFinishing()) gear.requestFocus();
            });
        }

        @android.webkit.JavascriptInterface
        public String getVersionName() {
            return versionName();
        }

        @android.webkit.JavascriptInterface
        public void exit() {
            runOnUiThread(() -> {
                if (!isFinishing()) finish();
            });
        }
    }
}
