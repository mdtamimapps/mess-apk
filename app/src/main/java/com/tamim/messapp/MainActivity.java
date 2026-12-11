package com.tamim.messapp;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;

public class MainActivity extends Activity {
    private WebView web;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);

        web = new WebView(this);
        web.setBackgroundColor(0xFF0B1424);
        setContentView(web);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setMediaPlaybackRequiresUserGesture(false); // মিউজিক চালানোর জন্য

        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient()); // লিংকগুলো অ্যাপের ভেতরেই খুলবে

        // তোমার লাইভ ওয়েবসাইটের লিংক
        web.loadUrl("https://mess-app.mdtamimapps.workers.dev/");
    }

    @Override
    public void onBackPressed() {
        if (web.canGoBack()) {
            web.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
