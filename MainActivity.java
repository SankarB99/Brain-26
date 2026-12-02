package com.brainreasoning.master;

import android.app.Activity;
import android.os.Bundle;
import android.webkit.JavascriptInterface;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.view.ViewGroup;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.LoadAdError;
import com.google.android.gms.ads.interstitial.InterstitialAd;
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback;
import com.google.android.gms.ads.rewarded.RewardedAd;
import com.google.android.gms.ads.rewarded.RewardedAdLoadCallback;
import com.google.android.gms.ads.FullScreenContentCallback;
import com.google.android.gms.ads.AdError;
import com.google.android.gms.ads.OnUserEarnedRewardListener;

public class MainActivity extends Activity {
    private WebView web;
    private InterstitialAd interstitial;
    private RewardedAd rewarded;
    private int completedLevels = 0;

    private static final String BANNER_TEST = "ca-app-pub-3940256099942544/9214589741";
    private static final String INTERSTITIAL_TEST = "ca-app-pub-3940256099942544/1033173712";
    private static final String REWARDED_TEST = "ca-app-pub-3940256099942544/5224354917";

    @Override public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MobileAds.initialize(this, status -> {});
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        web = new WebView(this);
        web.getSettings().setJavaScriptEnabled(true);
        web.getSettings().setDomStorageEnabled(true);
        web.setWebChromeClient(new WebChromeClient());
        web.setWebViewClient(new WebViewClient());
        web.addJavascriptInterface(new GameAdsBridge(), "GameAds");
        root.addView(web, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        AdView banner = new AdView(this);
        banner.setAdUnitId(BANNER_TEST);
        banner.setAdSize(AdSize.BANNER);
        root.addView(banner, new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        setContentView(root);
        banner.loadAd(new AdRequest.Builder().build());

        web.loadUrl("file:///android_asset/index.html");
        loadInterstitial();
        loadRewarded();
    }

    private void loadInterstitial() {
        InterstitialAd.load(this, INTERSTITIAL_TEST, new AdRequest.Builder().build(),
            new InterstitialAdLoadCallback() {
                @Override public void onAdLoaded(InterstitialAd ad) { interstitial = ad; }
                @Override public void onAdFailedToLoad(LoadAdError error) { interstitial = null; }
            });
    }

    private void loadRewarded() {
        RewardedAd.load(this, REWARDED_TEST, new AdRequest.Builder().build(),
            new RewardedAdLoadCallback() {
                @Override public void onAdLoaded(RewardedAd ad) { rewarded = ad; }
                @Override public void onAdFailedToLoad(LoadAdError error) { rewarded = null; }
            });
    }

    private class GameAdsBridge {
        @JavascriptInterface public void levelCompleted() {
            runOnUiThread(() -> {
                completedLevels++;
                if (completedLevels % 3 == 0 && interstitial != null) {
                    interstitial.show(MainActivity.this);
                    interstitial = null;
                    loadInterstitial();
                }
            });
        }
        @JavascriptInterface public void showRewarded() {
            runOnUiThread(() -> {
                if (rewarded != null) {
                    rewarded.show(MainActivity.this, rewardItem -> web.evaluateJavascript(
                        "window.onRewardEarned && window.onRewardEarned()", null));
                    rewarded = null;
                    loadRewarded();
                } else {
                    web.evaluateJavascript("window.onRewardUnavailable && window.onRewardUnavailable()", null);
                    loadRewarded();
                }
            });
        }
    }

    @Override public void onBackPressed() {
        if (web != null && web.canGoBack()) web.goBack();
        else super.onBackPressed();
    }
}
