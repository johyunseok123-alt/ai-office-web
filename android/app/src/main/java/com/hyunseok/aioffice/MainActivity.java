package com.hyunseok.aioffice;

import android.app.Activity;
import android.content.Intent;
import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.Window;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private static final String BASE_URL = "https://johyunseok123-alt.github.io/ai-office-web/";
    private WebView webView;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Window w = getWindow();
        w.setStatusBarColor(Color.parseColor("#111827"));
        w.setNavigationBarColor(Color.parseColor("#111827"));

        webView = new WebView(this);
        setContentView(webView);

        WebSettings ws = webView.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setDatabaseEnabled(true);
        ws.setSupportMultipleWindows(false);
        ws.setJavaScriptCanOpenWindowsAutomatically(true);
        String ua = ws.getUserAgentString();
        if (ua != null) {
            ws.setUserAgentString(ua.replace("; wv)", ")").replace("Version/4.0 ", ""));
        }

        webView.setWebViewClient(new WebViewClient() {
            @Override
            public boolean shouldOverrideUrlLoading(WebView view, WebResourceRequest request) {
                Uri uri = request.getUrl();
                String url = uri.toString();
                if (url.startsWith("https://accounts.google.com/")) {
                    Intent browserIntent = new Intent(
                        Intent.ACTION_VIEW,
                        Uri.parse(BASE_URL + "?app_redirect=ai-office://auth")
                    );
                    startActivity(browserIntent);
                    return true;
                }
                if (!url.startsWith("https://johyunseok123-alt.github.io/")) {
                    startActivity(new Intent(Intent.ACTION_VIEW, uri));
                    return true;
                }
                return false;
            }
        });

        handleIntent(getIntent());
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIntent(intent);
    }

    private void handleIntent(Intent intent) {
        Uri data = intent != null ? intent.getData() : null;
        if (data != null && "ai-office".equals(data.getScheme())) {
            String token = data.getQueryParameter("token");
            if (token != null && !token.isEmpty()) {
                webView.loadUrl(BASE_URL + "?token=" + Uri.encode(token));
                return;
            }
        }
        if (webView.getUrl() == null) {
            webView.loadUrl(BASE_URL);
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
