package com.brainreasoning.master;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.*;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import com.google.android.gms.ads.*;
import com.google.android.gms.ads.interstitial.*;
import com.google.android.gms.ads.rewarded.*;

public class MainActivity extends Activity {
    WebView web;
    InterstitialAd interstitial;
    RewardedAd rewarded;

    @Override
    public void onCreate(Bundle b) {
        super.onCreate(b);
        MobileAds.initialize(this, status -> {});

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(1);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.addJavascriptInterface(this, "GameAds");

        root.addView(web, new LinearLayout.LayoutParams(
            -1, 0, 1f));

        AdView banner = new AdView(this);
        banner.setAdUnitId("ca-app-pub-3940256099942544/9214589741");
        banner.setAdSize(AdSize.BANNER);
        root.addView(banner);
        banner.loadAd(new AdRequest.Builder().build());

        setContentView(root);
        web.loadUrl("file:///android_asset/index.html");

        loadAds();
    }

    void loadAds() {
        InterstitialAd.load(this,
            "ca-app-pub-3940256099942544/1033173712",
            new AdRequest.Builder().build(),
            new InterstitialAdLoadCallback() {
                public void onAdLoaded(InterstitialAd ad) {
                    interstitial = ad;
                }
            });

        RewardedAd.load(this,
            "ca-app-pub-3940256099942544/5224354917",
            new AdRequest.Builder().build(),
            new RewardedAdLoadCallback() {
                public void onAdLoaded(RewardedAd ad) {
                    rewarded = ad;
                }
            });
    }

    @JavascriptInterface
    public void showRewarded() {
        runOnUiThread(() -> {
            if (rewarded != null) {
                rewarded.show(this, reward -> {
                    web.evaluateJavascript(
                        "window.onRewardEarned()", null);
                });
                rewarded = null;
                loadAds();
            }
        });
    }
}
