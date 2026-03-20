package com.nenawapiswcorp.realsatellitespeed;

import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.viewpager.widget.ViewPager;

import com.google.android.gms.ads.MobileAds;
import com.google.android.gms.ads.RequestConfiguration;
import com.google.android.gms.common.ConnectionResult;
import com.google.android.gms.common.GoogleApiAvailability;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.nenawapiswcorp.realsatellitespeed.Tools.ConsentManager;

import java.util.Arrays;

public class MainActivity extends AppCompatActivity {

    // MARK: - UI Components
    private ViewPager viewPager;
    private BottomNavigationView bottomNav;

    // MARK: - Constants
    private static final String TAG = "RealSpeed - Main";
    private static final int SPEED_TAB_INDEX = 0;
    private static final int ALARM_TAB_INDEX = 1;
    private static final int ABOUT_TAB_INDEX = 2;
    private static final int NUM_TABS = 3;

    // Same test device ID shown in logcat by the Ads SDK
    private static final String TEST_DEVICE_ID = "3EE3963960EB8A740AEC9D77DFF5D7ED";

    /**
     * Total bottom offset for content that must sit above the bottom nav + gesture bar.
     * Set once when insets are resolved; fragments read this to position their ad banners.
     */
    private static int bottomNavTotalHeight = 0;

    public static int getBottomNavTotalHeight() { return bottomNavTotalHeight; }

    // MARK: - Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        // Enable edge-to-edge so content draws behind system bars
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        setContentView(R.layout.activity_main);

        if (isPlayServicesAvailable()) {
            setupTestDeviceConfig();
        } else {
            Log.w(TAG, "Google Play Services not available — ads disabled");
        }
        setupViewPager();
        setupBottomNav();
        applyWindowInsets();
    }

    // MARK: - Window Insets

    /**
     * Applies WindowInsets so:
     * - BottomNavigationView sits above the gesture bar / home indicator
     * - ViewPager top padding respects the display cutout (camera punch-hole)
     */
    private void applyWindowInsets() {
        View rootView = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(rootView, (v, insets) -> {
            Insets systemBars = insets.getInsets(
                    WindowInsetsCompat.Type.systemBars() |
                    WindowInsetsCompat.Type.displayCutout());

            // Bottom nav grows to cover the navigation gesture bar
            bottomNav.setPadding(
                    bottomNav.getPaddingLeft(),
                    bottomNav.getPaddingTop(),
                    bottomNav.getPaddingRight(),
                    systemBars.bottom);

            // Total height fragments should offset their banners by:
            // measured bottom nav height (after padding) + gesture bar inset
            bottomNav.post(() -> {
                bottomNavTotalHeight = bottomNav.getHeight();
                Log.d(TAG, "bottomNavTotalHeight=" + bottomNavTotalHeight);
            });

            // ViewPager top padding = status bar + cutout (camera)
            viewPager.setPadding(0, systemBars.top, 0, 0);
            viewPager.setClipToPadding(false);

            return WindowInsetsCompat.CONSUMED;
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Request GDPR consent once per session — MobileAds is initialized inside ConsentManager
        // after the user resolves the consent form (equivalent to iOS ConsentManager.swift)
        if (isPlayServicesAvailable()) {
            ConsentManager.getInstance().requestConsentAndStartAdsOnce(this);
        }
    }

    // MARK: - Setup Methods

    /** Returns true only if Google Play Services are installed and up-to-date. */
    private boolean isPlayServicesAvailable() {
        int result = GoogleApiAvailability.getInstance()
                .isGooglePlayServicesAvailable(this);
        return result == ConnectionResult.SUCCESS;
    }

    /** Configure test device BEFORE consent/ads initialise so the SDK picks it up immediately. */
    private void setupTestDeviceConfig() {
        MobileAds.setRequestConfiguration(
                new RequestConfiguration.Builder()
                        .setTestDeviceIds(Arrays.asList(TEST_DEVICE_ID))
                        .build()
        );
    }

    private void setupViewPager() {
        viewPager = findViewById(R.id.viewPager);
        viewPager.setAdapter(new TabPagerAdapter(getSupportFragmentManager(), NUM_TABS));
        viewPager.setCurrentItem(SPEED_TAB_INDEX);

        // Keep bottom nav in sync when user swipes the ViewPager
        viewPager.addOnPageChangeListener(new ViewPager.SimpleOnPageChangeListener() {
            @Override
            public void onPageSelected(int position) {
                bottomNav.getMenu().getItem(position).setChecked(true);
            }
        });
    }

    private void setupBottomNav() {
        bottomNav = findViewById(R.id.bottomNav);

        // Select Speed item by default
        bottomNav.getMenu().getItem(SPEED_TAB_INDEX).setChecked(true);

        bottomNav.setOnItemSelectedListener(item -> {
            int id = item.getItemId();
            if (id == R.id.nav_speed) {
                viewPager.setCurrentItem(SPEED_TAB_INDEX);
                return true;
            } else if (id == R.id.nav_alarm) {
                viewPager.setCurrentItem(ALARM_TAB_INDEX);
                return true;
            } else if (id == R.id.nav_about) {
                viewPager.setCurrentItem(ABOUT_TAB_INDEX);
                return true;
            }
            return false;
        });
    }

    // MARK: - Options Menu (empty — privacy moved to About tab)

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // No items needed — Privacy Settings is now inside the About tab
        return false;
    }
}
