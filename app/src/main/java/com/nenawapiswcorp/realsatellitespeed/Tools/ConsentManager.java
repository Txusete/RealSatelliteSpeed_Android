package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.app.Activity;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.google.android.gms.ads.MobileAds;
import com.google.android.ump.ConsentDebugSettings;
import com.google.android.ump.ConsentInformation;
import com.google.android.ump.ConsentRequestParameters;
import com.google.android.ump.UserMessagingPlatform;
import com.nenawapiswcorp.realsatellitespeed.BuildConfig;

/**
 * Manages GDPR consent via Google UMP (User Messaging Platform).
 * Equivalent to iOS ConsentManager.swift — request consent once per session,
 * then initialize MobileAds only after consent is resolved.
 */
public class ConsentManager {

    // MARK: - Singleton
    private static final ConsentManager instance = new ConsentManager();
    public static ConsentManager getInstance() { return instance; }
    private ConsentManager() {}

    // MARK: - Constants
    private static final String TAG = "RealSpeed - Consent";

    // MARK: - State
    private boolean consentRequested = false;

    // MARK: - Public API

    /**
     * Request GDPR consent once per session and initialize MobileAds afterwards.
     * Call this from MainActivity.onResume() or equivalent.
     */
    public void requestConsentAndStartAdsOnce(Activity activity) {
        if (consentRequested) return;
        consentRequested = true;
        requestConsentAndStartAds(activity);
    }

    /**
     * Show the UMP privacy options form (for "Manage privacy" button).
     * Only call when isPrivacyOptionsRequired() returns true.
     */
    public void presentPrivacyForm(Activity activity, Runnable completion) {
        UserMessagingPlatform.showPrivacyOptionsForm(activity, formError -> {
            if (formError != null) {
                Log.e(TAG, "Privacy form error: " + formError.getMessage());
            }
            if (completion != null) completion.run();
        });
    }

    /**
     * Returns true if the privacy options button should be shown
     * (user is in GDPR zone or consent is pending).
     */
    public boolean isPrivacyOptionsRequired() {
        return UserMessagingPlatform.getConsentInformation(AppConfig.getContext())
                .getPrivacyOptionsRequirementStatus()
                == ConsentInformation.PrivacyOptionsRequirementStatus.REQUIRED;
    }

    // MARK: - Private helpers

    private void requestConsentAndStartAds(Activity activity) {
        ConsentRequestParameters.Builder paramsBuilder = new ConsentRequestParameters.Builder()
                .setTagForUnderAgeOfConsent(false);

        // In debug builds, force EEA geography so the GDPR dialog always shows
        // regardless of SIM card or device location — remove this for production
        if (BuildConfig.DEBUG) {
            ConsentDebugSettings debugSettings = new ConsentDebugSettings.Builder(activity)
                    .setDebugGeography(ConsentDebugSettings.DebugGeography.DEBUG_GEOGRAPHY_EEA)
                    .addTestDeviceHashedId("TEST-DEVICE-HASHED-ID") // replaced automatically by logcat
                    .build();
            paramsBuilder.setConsentDebugSettings(debugSettings);
            Log.d(TAG, "UMP debug mode: forcing EEA geography");
        }

        ConsentRequestParameters params = paramsBuilder.build();

        ConsentInformation consentInfo =
                UserMessagingPlatform.getConsentInformation(activity);

        consentInfo.requestConsentInfoUpdate(activity, params,
                // On success — load & present the form if required
                () -> UserMessagingPlatform.loadAndShowConsentFormIfRequired(
                        activity,
                        formError -> {
                            if (formError != null) {
                                Log.e(TAG, "UMP form error: " + formError.getMessage());
                            }
                            // Start ads regardless — if consent was denied, non-personalised ads load
                            startAdsIfPossible();
                        }),
                // On request error — start ads anyway (non-personalised)
                requestError -> {
                    Log.e(TAG, "UMP info update error: " + requestError.getMessage());
                    startAdsIfPossible();
                });
    }

    private void startAdsIfPossible() {
        new Handler(Looper.getMainLooper()).post(() ->
                MobileAds.initialize(AppConfig.getContext(), initStatus ->
                        Log.i(TAG, "MobileAds initialized after consent")));
    }
}
