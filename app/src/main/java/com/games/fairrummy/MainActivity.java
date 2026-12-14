
package com.games.fairrummy;

import android.Manifest;
import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Intent;
import android.content.ActivityNotFoundException;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.webkit.PermissionRequest;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.util.Log;

public class MainActivity extends Activity {

    private static final String START_URL =
            "https://onlineexamvzm25.github.io/fairgamesind/";

    private static final int MICROPHONE_PERMISSION_CODE = 1001;

    private static final String TRUSTED_HOST =
            "onlineexamvzm25.github.io";

    private WebView webView;

    private PermissionRequest pendingPermissionRequest;


    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        getWindow().setStatusBarColor(Color.rgb(0, 43, 41));
        getWindow().setNavigationBarColor(Color.rgb(0, 43, 41));

        getWindow().getDecorView().setSystemUiVisibility(
                View.SYSTEM_UI_FLAG_FULLSCREEN
        );

        webView = new WebView(this);
        webView.setBackgroundColor(Color.rgb(0, 43, 41));

        setContentView(webView);

        WebSettings settings = webView.getSettings();

        settings.setJavaScriptEnabled(true);
        settings.setDomStorageEnabled(true);
        settings.setDatabaseEnabled(true);
        settings.setAllowFileAccess(true);
        settings.setAllowContentAccess(true);
        settings.setBuiltInZoomControls(false);
        settings.setDisplayZoomControls(false);
        settings.setMediaPlaybackRequiresUserGesture(false);
        settings.setSupportMultipleWindows(false);
        settings.setLoadWithOverviewMode(false);
        settings.setUseWideViewPort(false);


        // ==========================================
        // WEBVIEW PERMISSION HANDLING
        // ==========================================

        webView.setWebChromeClient(new WebChromeClient() {

            @Override
            public void onPermissionRequest(
                    PermissionRequest request
            ) {

                runOnUiThread(() -> {

                    Uri origin = request.getOrigin();

                    boolean trustedOrigin =
                            origin != null &&
                            "https".equalsIgnoreCase(origin.getScheme()) &&
                            TRUSTED_HOST.equalsIgnoreCase(origin.getHost());

                    if (!trustedOrigin) {
                        request.deny();
                        return;
                    }

                    boolean microphoneRequested = false;

                    for (String resource : request.getResources()) {

                        if (PermissionRequest.RESOURCE_AUDIO_CAPTURE.equals(resource)) {
                            microphoneRequested = true;
                            break;
                        }
                    }

                    if (!microphoneRequested) {
                        request.deny();
                        return;
                    }

                    if (checkSelfPermission(Manifest.permission.RECORD_AUDIO)
                            == PackageManager.PERMISSION_GRANTED) {

                        grantMicrophonePermission(request);
                        return;
                    }

                    if (pendingPermissionRequest != null) {
                        pendingPermissionRequest.deny();
                    }

                    pendingPermissionRequest = request;

                    requestPermissions(
                            new String[]{
                                    Manifest.permission.RECORD_AUDIO
                            },
                            MICROPHONE_PERMISSION_CODE
                    );
                });
            }

            @Override
            public void onPermissionRequestCanceled(
                    PermissionRequest request
            ) {
                if (pendingPermissionRequest == request) {
                    pendingPermissionRequest = null;
                }
            }
        });


        // ==========================================
        // WEBVIEW NAVIGATION + WHATSAPP HANDLING
        // ==========================================

        webView.setWebViewClient(new WebViewClient() {

            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    WebResourceRequest request
            ) {

                String url = request.getUrl().toString();

                // Open WhatsApp outside WebView.
                if (isWhatsAppUrl(request.getUrl())) {
                    openWhatsApp(url);
                    return true;
                }

                // Keep normal application navigation in WebView.
                return false;
            }

            // Compatibility for older Android versions.
            @Override
            public boolean shouldOverrideUrlLoading(
                    WebView view,
                    String url
            ) {

                Uri uri = Uri.parse(url);

                if (isWhatsAppUrl(uri)) {
                    openWhatsApp(url);
                    return true;
                }

                return false;
            }
        });


        if (savedInstanceState == null) {
            webView.loadUrl(START_URL);
        } else {
            webView.restoreState(savedInstanceState);
        }
    }


    // ==========================================
    // IDENTIFY WHATSAPP LINKS
    // ==========================================

    private boolean isWhatsAppUrl(Uri uri) {

        if (uri == null) {
            return false;
        }

        String scheme = uri.getScheme();
        String host = uri.getHost();

        if ("whatsapp".equalsIgnoreCase(scheme)) {
            return true;
        }

        if (host == null) {
            return false;
        }

        return host.equalsIgnoreCase("wa.me") ||
               host.equalsIgnoreCase("api.whatsapp.com") ||
               host.equalsIgnoreCase("www.whatsapp.com") ||
               host.equalsIgnoreCase("whatsapp.com") ||
               host.equalsIgnoreCase("web.whatsapp.com");
    }


    // ==========================================
    // OPEN WHATSAPP APPLICATION
    // ==========================================

    private void openWhatsApp(String url) {

        Uri uri = Uri.parse(url);

        Intent intent = new Intent(
                Intent.ACTION_VIEW,
                uri
        );

        // First try normal WhatsApp.
        intent.setPackage("com.whatsapp");

        try {

            startActivity(intent);

            Log.d("FairRummy", "Opened WhatsApp");

            return;

        } catch (ActivityNotFoundException e) {

            Log.d("FairRummy", "WhatsApp not installed");
        }


        // Try WhatsApp Business.
        intent.setPackage("com.whatsapp.w4b");

        try {

            startActivity(intent);

            Log.d("FairRummy", "Opened WhatsApp Business");

            return;

        } catch (ActivityNotFoundException e) {

            Log.d("FairRummy", "WhatsApp Business not installed");
        }


        // Final fallback: open the link externally.
        try {

            intent.setPackage(null);

            startActivity(intent);

        } catch (Exception e) {

            Log.e(
                    "FairRummy",
                    "Unable to open WhatsApp link",
                    e
            );
        }
    }


    // ==========================================
    // GRANT MICROPHONE TO WEBVIEW
    // ==========================================

    private void grantMicrophonePermission(
            PermissionRequest request
    ) {

        try {
            request.grant(
                    new String[]{
                            PermissionRequest.RESOURCE_AUDIO_CAPTURE
                    }
            );

        } catch (Exception e) {
            Log.e(
                    "FairRummy",
                    "Unable to grant WebView microphone permission",
                    e
            );
        }
    }


    // ==========================================
    // ANDROID RUNTIME PERMISSION RESULT
    // ==========================================

    @Override
    public void onRequestPermissionsResult(
            int requestCode,
            String[] permissions,
            int[] grantResults
    ) {

        super.onRequestPermissionsResult(
                requestCode,
                permissions,
                grantResults
        );

        if (requestCode != MICROPHONE_PERMISSION_CODE) {
            return;
        }

        PermissionRequest request = pendingPermissionRequest;
        pendingPermissionRequest = null;

        if (request == null) {
            return;
        }

        if (grantResults.length > 0 &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED) {

            grantMicrophonePermission(request);

        } else {

            request.deny();

            Log.w(
                    "FairRummy",
                    "Android microphone permission denied"
            );
        }
    }


    // ==========================================
    // BACK BUTTON
    // ==========================================

    @Override
    public void onBackPressed() {

        if (webView != null && webView.canGoBack()) {
            webView.goBack();
        } else {
            super.onBackPressed();
        }
    }


    // ==========================================
    // STATE SAVE
    // ==========================================

    @Override
    protected void onSaveInstanceState(Bundle outState) {

        if (webView != null) {
            webView.saveState(outState);
        }

        super.onSaveInstanceState(outState);
    }


    // ==========================================
    // CLEANUP
    // ==========================================

    @Override
    protected void onDestroy() {

        if (pendingPermissionRequest != null) {
            pendingPermissionRequest.deny();
            pendingPermissionRequest = null;
        }

        if (webView != null) {
            webView.stopLoading();
            webView.destroy();
            webView = null;
        }

        super.onDestroy();
    }
}
