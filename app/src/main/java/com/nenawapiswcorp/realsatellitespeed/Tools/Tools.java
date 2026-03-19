package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.content.res.Resources;
import android.util.TypedValue;

import androidx.constraintlayout.widget.ConstraintLayout;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;
import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;

import java.util.Arrays;
import java.util.List;

public class Tools {
    // MARK: - Singleton
    private static final Tools ourInstance = new Tools();

    public static Tools getInstance() {
        return ourInstance;
    }

    private Tools() {
    }

    // MARK: - Constants
    private static final String TEST_DEVICE_ID = "0F90CBFDCEF6A5847AB395CF0D4ECF09";
    private static final String DEBUG_BANNER_ID = "ca-app-pub-3940256099942544/6300978111";

    // MARK: - Google Ads

    /**
     * Loads a Google Mobile Ads banner into the specified layout.
     * The banner is positioned at the bottom with custom margins.
     *
     * @param layout the ConstraintLayout to add the banner to
     * @param adUnitID the ad unit ID for production
     * @param bottomMarginDp bottom margin in density-independent pixels
     */
    public void loadGoogleBanner(ConstraintLayout layout, String adUnitID, int bottomMarginDp) {
        if (!AppConfig.getInstance().getShowAdds()) {
            return;
        }

        // Configure test devices for debug builds
        if (AppConfig.getInstance().isDebugApp()) {
            RequestConfiguration requestConfiguration = new RequestConfiguration.Builder()
                    .setTestDeviceIds(Arrays.asList(TEST_DEVICE_ID))
                    .build();
            MobileAds.setRequestConfiguration(requestConfiguration);
        }

        AdView adView = new AdView(layout.getContext());
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId(getGoogleBannerID(adUnitID));

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        params.bottomToBottom = layout.getId();
        params.leftToLeft = layout.getId();
        params.rightToRight = layout.getId();
        params.bottomMargin = convertIntToDp(bottomMarginDp);

        layout.addView(adView, params);

        AdRequest adRequest = new AdRequest.Builder().build();
        adView.loadAd(adRequest);
    }

    /**
     * Returns the appropriate Google ads banner ID based on debug mode.
     * In debug mode, returns a test ad unit ID.
     *
     * @param productionAdUnitID the production ad unit ID
     * @return debug or production ad unit ID
     */
    private String getGoogleBannerID(String productionAdUnitID) {
        return AppConfig.getInstance().isDebugApp() ? DEBUG_BANNER_ID : productionAdUnitID;
    }

    // MARK: - UI Utilities

    /**
     * Converts a density-independent pixel (dp) value to actual pixels.
     *
     * @param dpValue the value in density-independent pixels
     * @return the value converted to actual pixels
     */
    public static int convertIntToDp(int dpValue) {
        Resources resources = AppConfig.getContext().getResources();
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                dpValue,
                resources.getDisplayMetrics()
        );
    }

}
