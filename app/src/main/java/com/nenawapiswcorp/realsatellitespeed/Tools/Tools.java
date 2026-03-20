package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.content.res.Resources;
import android.util.Log;
import android.util.TypedValue;
import android.view.ViewGroup;

import com.google.android.gms.ads.AdListener;
import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.LoadAdError;

public class Tools {

    // MARK: - Singleton
    private static final Tools ourInstance = new Tools();
    public static Tools getInstance() { return ourInstance; }
    private Tools() {}

    // MARK: - Constants
    private static final String TAG = "RealSpeed - Tools";

    // Set to true to hide ads for Play Store screenshots, then back to false before release
    private static final boolean SCREENSHOT_MODE = false;

    // Test device ID shown in logcat: "Use RequestConfiguration.Builder()..."
    private static final String TEST_DEVICE_ID = "3EE3963960EB8A740AEC9D77DFF5D7ED";

    // Google-provided test banner unit ID (always returns a test ad)
    private static final String TEST_BANNER_ID = "ca-app-pub-3940256099942544/6300978111";

    // MARK: - Google Ads

    /**
     * Creates and loads a banner ad into the given container.
     * Returns the AdView so the caller can call resume/pause/destroy on lifecycle events.
     *
     * @param container    ViewGroup to attach the banner to (FrameLayout recommended)
     * @param prodAdUnitId production ad unit ID (used only when productionMode = true)
     * @param ignoredMargin kept for API compatibility
     * @return the AdView — caller must forward onResume/onPause/onDestroyView to it
     */
    public AdView loadGoogleBanner(ViewGroup container, String prodAdUnitId, int ignoredMargin) {

        // Hide ads completely in screenshot mode
        if (SCREENSHOT_MODE) {
            container.setVisibility(android.view.View.GONE);
            Log.d(TAG, "loadGoogleBanner skipped — screenshot mode active");
            return null;
        }

        try {
            // Use test unit ID unless explicitly in production mode
            String adUnitId = AppConfig.getInstance().isProductionMode() ? prodAdUnitId : TEST_BANNER_ID;

            AdView adView = new AdView(container.getContext());
            adView.setAdSize(AdSize.BANNER);
            adView.setAdUnitId(adUnitId);

            adView.setAdListener(new AdListener() {
                @Override public void onAdLoaded() { Log.i(TAG, "Ad loaded ✓ unit=" + adUnitId); }
                @Override public void onAdFailedToLoad(LoadAdError e) {
                    Log.e(TAG, "Ad failed code=" + e.getCode() + " msg=" + e.getMessage());
                }
            });

            container.addView(adView);
            adView.loadAd(new AdRequest.Builder().build());
            Log.d(TAG, "loadGoogleBanner → unit=" + adUnitId);
            return adView;
        } catch (Exception e) {
            Log.w(TAG, "loadGoogleBanner skipped — Play Services unavailable: " + e.getMessage());
            return null;
        }
    }

    // MARK: - UI Utilities

    /**
     * Converts dp to pixels using the app context display metrics.
     */
    public static int convertIntToDp(int dpValue) {
        Resources resources = AppConfig.getContext().getResources();
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP, dpValue, resources.getDisplayMetrics()
        );
    }
}
