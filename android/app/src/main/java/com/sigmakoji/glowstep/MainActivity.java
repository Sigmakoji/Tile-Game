package com.sigmakoji.glowstep;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.Insets;
import android.graphics.Rect;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.Display;
import android.view.DisplayCutout;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.WindowInsetsController;
import android.view.WindowManager;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.FrameLayout;
import android.widget.TextView;

import java.util.ArrayList;
import java.util.List;

/**
 * Full-screen, edge-to-edge host for the Glowstep web build.
 * The WebView loads file:///android_asset/www/index.html (no query string: WebView's asset handler
 * treats "?..." as part of the file name and returns ERR_FILE_NOT_FOUND). The page detects the app
 * through the injected GlowstepAndroid bridge, fills the whole display, and receives the device
 * safe-area insets (notches / cutouts / gesture bar) in CSS pixels through
 * window.__setSafeArea(top,right,bottom,left).
 */
public class MainActivity extends Activity {
    private WebView web;
    private FrameLayout root;
    private volatile boolean playing = false;
    private int lastTop = -1, lastRight = -1, lastBottom = -1, lastLeft = -1;
    private int gestureW = -1, gestureH = -1;

    @SuppressWarnings("deprecation")
    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window window = getWindow();
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        if (Build.VERSION.SDK_INT >= 28) {
            WindowManager.LayoutParams lp = window.getAttributes();
            lp.layoutInDisplayCutoutMode = WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(lp);
        }
        preferHighRefreshDisplay(window);

        root = new FrameLayout(this);
        root.setBackgroundColor(Color.parseColor("#03081a"));
        root.setLayoutParams(new ViewGroup.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        web = new WebView(this);
        web.setBackgroundColor(Color.parseColor("#03081a"));
        web.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false);
        s.setSupportZoom(false);
        s.setBuiltInZoomControls(false);
        s.setDisplayZoomControls(false);
        s.setUseWideViewPort(true);
        s.setLoadWithOverviewMode(false);
        s.setTextZoom(100);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(false);
        s.setCacheMode(WebSettings.LOAD_NO_CACHE);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_NEVER_ALLOW);
        if (Build.VERSION.SDK_INT >= 29 && Build.VERSION.SDK_INT < 33) {
            s.setForceDark(WebSettings.FORCE_DARK_OFF);
        }
        if (Build.VERSION.SDK_INT >= 33) {
            s.setAlgorithmicDarkeningAllowed(false);
        }

        web.setVerticalScrollBarEnabled(false);
        web.setHorizontalScrollBarEnabled(false);
        web.setOverScrollMode(View.OVER_SCROLL_NEVER);
        web.setHapticFeedbackEnabled(false);
        web.setLongClickable(false);
        web.setOnLongClickListener(v -> true);
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(android.webkit.ConsoleMessage m) {
                Log.i("GlowstepWeb", m.message() + " (" + m.sourceId() + ":" + m.lineNumber() + ")");
                return true;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                return !isLocal(request.getUrl());
            }

            @Override
            public void onPageFinished(WebView view, String url) {
                // Re-send the safe-area insets once the page script is ready.
                lastTop = lastRight = lastBottom = lastLeft = -1;
                view.requestApplyInsets();
            }

            @Override
            public void onReceivedError(WebView view, WebResourceRequest request, WebResourceError error) {
                if (request != null && request.isForMainFrame()) {
                    String desc = String.valueOf(error != null ? error.getDescription() : "load failed");
                    Log.e("Glowstep", "Main page failed to load: " + request.getUrl() + " (" + desc + ")");
                    showLoadError(desc);
                }
            }
        });
        web.addJavascriptInterface(new HostBridge(), "GlowstepAndroid");

        root.addView(web);
        // Refresh the side-edge gesture exclusion zone whenever the WebView changes size (rotation, split screen).
        web.addOnLayoutChangeListener((v, left, top, right, bottom, oldLeft, oldTop, oldRight, oldBottom) -> updateGestureExclusion());
        root.setOnApplyWindowInsetsListener((v, insets) -> {
            computeSafeArea(insets);
            return insets;
        });
        setContentView(root);
        enterImmersive();
        // Never append "?..." or "#..." to an asset URL: WebView's asset protocol opens the exact file path only.
        web.loadUrl("file:///android_asset/www/index.html");
    }

    /**
     * Keep Android 10+ edge back-gestures from cancelling a touch hold that starts in the bottom corners of
     * the display (where thumbs naturally rest while steering). The system honours up to 200dp of exclusion
     * along each side edge; the zone is refreshed when the view size changes.
     */
    @SuppressWarnings("NewApi")
    private void updateGestureExclusion() {
        if (Build.VERSION.SDK_INT < 29 || web == null) return;
        int w = web.getWidth(), h = web.getHeight();
        if (w <= 0 || h <= 0 || (w == gestureW && h == gestureH)) return;
        gestureW = w;
        gestureH = h;
        float d = getResources().getDisplayMetrics().density;
        int band = Math.min(w / 2, Math.round(72 * d));
        int tall = Math.min(h, Math.round(200 * d));
        List<Rect> rects = new ArrayList<>();
        rects.add(new Rect(0, h - tall, band, h));
        rects.add(new Rect(w - band, h - tall, w, h));
        web.setSystemGestureExclusionRects(rects);
    }

    /** Visible native fallback when the bundled page cannot be opened (instead of an invisible dark page). */
    private void showLoadError(String description) {
        if (root == null) return;
        TextView tv = new TextView(this);
        tv.setText("Glowstep could not load the game page.\n\n" + description);
        tv.setTextColor(Color.parseColor("#eaf8ff"));
        tv.setTextSize(16f);
        tv.setPadding(64, 160, 64, 64);
        tv.setBackgroundColor(Color.parseColor("#03081a"));
        root.removeAllViews();
        root.addView(tv, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    private boolean isLocal(Uri uri) {
        if (uri == null) return false;
        String u = uri.toString();
        return u.startsWith("file:///android_asset/www/");
    }

    /** Pick the highest refresh rate mode at the display's native resolution so motion stays smooth. */
    private void preferHighRefreshDisplay(Window window) {
        try {
            Display display = window.getWindowManager().getDefaultDisplay();
            Display.Mode current = display.getMode();
            Display.Mode best = current;
            float bestRate = current.getRefreshRate();
            for (Display.Mode m : display.getSupportedModes()) {
                if (m.getPhysicalWidth() == current.getPhysicalWidth()
                        && m.getPhysicalHeight() == current.getPhysicalHeight()
                        && m.getRefreshRate() > bestRate + 0.5f) {
                    best = m;
                    bestRate = m.getRefreshRate();
                }
            }
            WindowManager.LayoutParams lp = window.getAttributes();
            boolean changed = false;
            if (lp.preferredDisplayModeId != best.getModeId()) {
                lp.preferredDisplayModeId = best.getModeId();
                changed = true;
            }
            if (lp.preferredRefreshRate != bestRate) {
                lp.preferredRefreshRate = bestRate;
                changed = true;
            }
            if (changed) {
                window.setAttributes(lp);
            }
        } catch (Throwable ignored) {
        }
    }

    @SuppressWarnings("deprecation")
    private void enterImmersive() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= 30) {
            window.setDecorFitsSystemWindows(false);
            WindowInsetsController c = window.getInsetsController();
            if (c != null) {
                c.setSystemBarsBehavior(WindowInsetsController.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
                c.hide(WindowInsets.Type.systemBars());
            }
        } else {
            View decor = window.getDecorView();
            decor.setSystemUiVisibility(
                    View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY
                            | View.SYSTEM_UI_FLAG_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_HIDE_NAVIGATION
                            | View.SYSTEM_UI_FLAG_LAYOUT_STABLE
                            | View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN
                            | View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION);
        }
    }

    private void computeSafeArea(WindowInsets insets) {
        int top, left, right, bottom;
        if (Build.VERSION.SDK_INT >= 30) {
            Insets i = insets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
            top = i.top;
            left = i.left;
            right = i.right;
            bottom = i.bottom;
        } else {
            top = insets.getSystemWindowInsetTop();
            left = insets.getSystemWindowInsetLeft();
            right = insets.getSystemWindowInsetRight();
            bottom = insets.getSystemWindowInsetBottom();
            if (Build.VERSION.SDK_INT >= 28) {
                DisplayCutout dc = insets.getDisplayCutout();
                if (dc != null) {
                    top = Math.max(top, dc.getSafeInsetTop());
                    left = Math.max(left, dc.getSafeInsetLeft());
                    right = Math.max(right, dc.getSafeInsetRight());
                    bottom = Math.max(bottom, dc.getSafeInsetBottom());
                }
            }
        }
        float d = getResources().getDisplayMetrics().density;
        int t = Math.round(top / d);
        int l = Math.round(left / d);
        int b = Math.round(bottom / d);
        int r = Math.round(right / d);
        if (t == lastTop && l == lastLeft && b == lastBottom && r == lastRight) return;
        lastTop = t;
        lastLeft = l;
        lastBottom = b;
        lastRight = r;
        sendSafeArea(Math.max(0, t), Math.max(0, r), Math.max(0, b), Math.max(0, l));
    }

    private void sendSafeArea(int top, int right, int bottom, int left) {
        if (web == null) return;
        String js = "window.__setSafeArea&&window.__setSafeArea(" + top + "," + right + "," + bottom + "," + left + ")";
        web.evaluateJavascript(js, null);
    }

    private void pauseGame() {
        if (web != null) {
            web.evaluateJavascript("window.__glowstepHost&&window.__glowstepHost.pause()", null);
        }
    }

    private class HostBridge {
        @JavascriptInterface
        public void setPlaying(boolean value) {
            playing = value;
            Log.i("Glowstep", "playing=" + value);
        }

        /** Called by the game's Exit button on the pause menu; finish() must run on the UI thread. */
        @JavascriptInterface
        public void exitApp() {
            playing = false;
            if (web != null) {
                web.post(new Runnable() {
                    @Override
                    public void run() {
                        finish();
                    }
                });
            }
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            enterImmersive();
        } else {
            // System shade, dialogs or notifications steal focus: pause so the run is never lost.
            pauseGame();
        }
    }

    @Override
    public void onBackPressed() {
        if (playing && web != null) {
            pauseGame();
            return;
        }
        super.onBackPressed();
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (web != null) {
            web.resumeTimers();
            web.onResume();
        }
        enterImmersive();
    }

    @Override
    protected void onPause() {
        if (web != null) {
            pauseGame();
            web.onPause();
            web.pauseTimers();
        }
        super.onPause();
    }

    @Override
    protected void onDestroy() {
        if (web != null) {
            root.removeView(web);
            web.destroy();
            web = null;
        }
        super.onDestroy();
    }
}
