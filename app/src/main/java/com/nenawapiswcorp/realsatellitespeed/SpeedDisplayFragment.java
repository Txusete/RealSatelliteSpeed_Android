package com.nenawapiswcorp.realsatellitespeed;

import android.Manifest;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.google.android.gms.ads.AdView;
import com.google.android.material.tabs.TabLayout;

import android.app.AlertDialog;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.TextView;

import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;

import java.util.Locale;

/**
 * Fragment for speed display using GPS satellite data.
 * Shows real-time speed and altitude, with optional alarm when speed exceeds threshold.
 */
public class SpeedDisplayFragment extends Fragment implements LocationListener {

    // MARK: - Constants
    private static final String TAG = "RealSpeed - Speed";
    private static final int PERMISSION_REQUEST_CODE = 1234;
    private static final int GPS_UPDATE_INTERVAL_MS = 1000;
    private static final int GPS_UPDATE_DISTANCE_M = 0;
    private static final String PRODUCTION_AD_UNIT_ID = "ca-app-pub-2234749939542398/2559642008";

    // MARK: - Speed Unit Conversion Factors
    private static final double KMH_FACTOR = 3.6;
    private static final double MPH_FACTOR = 2.236936;

    // MARK: - UI Components
    private TextView speedView;
    private TextView unitView;
    private TextView altitudeView;
    private TextView maxSpeedView;
    private TextView statusView;
    private TabLayout unitTabLayout;

    // MARK: - Services & State
    private LocationManager locationManager;
    private MediaPlayer mediaPlayer;
    private AdView adView;
    private double maxSpeed = 0;
    private final String[] unitNames = {"km/h", "mph", "m/s"};

    // MARK: - Lifecycle

    public SpeedDisplayFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_speed_display, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        setupUI();
        setupLocationServices();
        setupAudio();
        setupBanner();
        applyWindowInsets();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh banner ad each time the fragment becomes visible
        if (adView != null) {
            adView.resume();
            adView.loadAd(new com.google.android.gms.ads.AdRequest.Builder().build());
        }
        // Sync unit selector with saved config
        int savedUnit = AppConfig.getInstance().getSpeedUnit();
        if (unitTabLayout != null && unitTabLayout.getSelectedTabPosition() != savedUnit) {
            TabLayout.Tab tab = unitTabLayout.getTabAt(savedUnit);
            if (tab != null) tab.select();
        }
        if (unitView != null) unitView.setText(unitNames[savedUnit]);
        requestLocationUpdatesIfPermitted();
    }

    @Override
    public void onPause() {
        if (adView != null) adView.pause();
        super.onPause();
        stopLocationUpdates();
    }

    @Override
    public void onDestroyView() {
        if (adView != null) {
            adView.destroy();
            adView = null;
        }
        super.onDestroyView();
    }

    // MARK: - Setup Methods

    private void setupUI() {
        speedView     = requireActivity().findViewById(R.id.textViewSpeed);
        unitView      = requireActivity().findViewById(R.id.textViewUnit);
        altitudeView  = requireActivity().findViewById(R.id.textViewAltitude);
        maxSpeedView  = requireActivity().findViewById(R.id.textViewMaxSpeed);
        statusView    = requireActivity().findViewById(R.id.textViewStatus);
        unitTabLayout = requireActivity().findViewById(R.id.tabLayoutUnits);

        speedView.setText("0.0");
        altitudeView.setText("— m");
        maxSpeedView.setText("Max: —");

        int savedUnit = AppConfig.getInstance().getSpeedUnit();
        unitView.setText(unitNames[savedUnit]);

        String[] tabs = {"km/h", "mph", "m/s"};
        for (String t : tabs) unitTabLayout.addTab(unitTabLayout.newTab().setText(t));
        TabLayout.Tab selected = unitTabLayout.getTabAt(savedUnit);
        if (selected != null) selected.select();

        unitTabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                int pos = tab.getPosition();
                AppConfig.getInstance().setSpeedUnit(pos);
                AppConfig.getInstance().saveConfig();
                unitView.setText(unitNames[pos]);
                maxSpeed = 0;
                maxSpeedView.setText("Max: —");
            }
            @Override public void onTabUnselected(TabLayout.Tab tab) {}
            @Override public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void setupLocationServices() {
        locationManager = (LocationManager) requireActivity().getSystemService(Context.LOCATION_SERVICE);
    }

    private void setupAudio() {
        mediaPlayer = MediaPlayer.create(getContext(), R.raw.incorrect);
    }

    private void setupBanner() {
        FrameLayout adContainer = requireActivity().findViewById(R.id.adContainerSpeed);
        adView = Tools.getInstance().loadGoogleBanner(adContainer, PRODUCTION_AD_UNIT_ID, 0);
    }

    /**
     * Dynamically sets the banner bottom margin to sit above the bottom nav + gesture bar.
     * Reads the total height from MainActivity after layout, avoiding the consumed-insets problem.
     */
    private void applyWindowInsets() {
        View spacer = requireActivity().findViewById(R.id.adSpeedSpacer);
        // Use post() to wait until MainActivity has resolved and stored bottomNavTotalHeight
        spacer.post(() -> {
            int offset = MainActivity.getBottomNavTotalHeight();
            if (offset > 0) {
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams lp =
                        (androidx.constraintlayout.widget.ConstraintLayout.LayoutParams) spacer.getLayoutParams();
                lp.bottomMargin = offset;
                spacer.setLayoutParams(lp);
                Log.d(TAG, "Ad spacer bottomMargin=" + offset);
            }
        });
    }

    // MARK: - Permission Handling

    private void requestLocationUpdatesIfPermitted() {
        if (!hasLocationPermissions()) {
            requestPermissions(new String[]{
                    Manifest.permission.ACCESS_COARSE_LOCATION,
                    Manifest.permission.ACCESS_FINE_LOCATION
            }, PERMISSION_REQUEST_CODE);
        } else {
            startLocationUpdates();
        }
    }

    private boolean hasLocationPermissions() {
        return ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = grantResults.length > 0;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) { allGranted = false; break; }
            }
            if (allGranted) {
                startLocationUpdates();
            } else {
                // Show a friendly explanation instead of abruptly closing the app
                if (statusView != null) {
                    statusView.setVisibility(View.VISIBLE);
                    statusView.setText(getString(R.string.location_permission_denied));
                }
                new AlertDialog.Builder(requireContext())
                        .setTitle(getString(R.string.permission_required_title))
                        .setMessage(getString(R.string.permission_required_message))
                        .setPositiveButton(android.R.string.ok, null)
                        .show();
            }
        }
    }

    // MARK: - Location Updates

    @SuppressLint("MissingPermission")
    private void startLocationUpdates() {
        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, GPS_UPDATE_INTERVAL_MS, GPS_UPDATE_DISTANCE_M, this);
        this.onLocationChanged((Location) null);
    }

    private void stopLocationUpdates() {
        if (locationManager != null) locationManager.removeUpdates(this);
    }

    // MARK: - LocationListener

    @Override
    public void onLocationChanged(Location location) {
        if (location == null) {
            displayWaitingForSatellites();
        } else {
            displayLocationData(location);
        }
    }

    @Override public void onStatusChanged(String provider, int status, Bundle extras) {}
    @Override public void onProviderEnabled(@NonNull String provider) {}
    @Override public void onProviderDisabled(@NonNull String provider) {}

    // MARK: - Display Logic

    private void displayWaitingForSatellites() {
        statusView.setVisibility(View.VISIBLE);
        statusView.setText(getString(R.string.waiting_for_satellites));
        speedView.setText("0.0");
    }

    private void displayLocationData(Location location) {
        statusView.setVisibility(View.GONE);
        double rawSpeed    = Math.max(location.getSpeed(), 0);
        double displaySpeed = convertSpeedToSelectedUnit(rawSpeed);
        double altitude    = location.getAltitude();

        if (displaySpeed > maxSpeed) {
            maxSpeed = displaySpeed;
            maxSpeedView.setText("Max: " + formatSpeed(maxSpeed));
            pulseSpeedLabel();
        }

        speedView.setText(rawSpeed > 0 ? formatSpeed(displaySpeed) : "0.0");
        altitudeView.setText(String.format(Locale.getDefault(), "%d m", (int) altitude));
        checkAlarmThreshold(displaySpeed);
    }

    // MARK: - Speed Conversion

    private double convertSpeedToSelectedUnit(double speedMs) {
        switch (AppConfig.getInstance().getSpeedUnit()) {
            case 0: return speedMs * KMH_FACTOR;
            case 1: return speedMs * MPH_FACTOR;
            default: return speedMs;
        }
    }

    private String formatSpeed(double value) {
        return value >= 10
                ? String.format(Locale.getDefault(), "%.1f", value)
                : String.format(Locale.getDefault(), "%.2f", value);
    }

    // MARK: - Alarm

    private void checkAlarmThreshold(double currentSpeed) {
        if (!AppConfig.getInstance().isAlarmSet()) return;
        if (currentSpeed >= AppConfig.getInstance().getAlarmMaxSpeed()) playAlarmSound();
    }

    private void playAlarmSound() {
        try {
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) mediaPlayer.start();
        } catch (Exception e) {
            Log.e(TAG, "Error playing alarm sound", e);
        }
    }

    // MARK: - Animations

    /** Subtle pulse on the speed label when a new max is reached */
    private void pulseSpeedLabel() {
        ObjectAnimator su_x = ObjectAnimator.ofFloat(speedView, "scaleX", 1f, 1.06f);
        ObjectAnimator su_y = ObjectAnimator.ofFloat(speedView, "scaleY", 1f, 1.06f);
        ObjectAnimator sd_x = ObjectAnimator.ofFloat(speedView, "scaleX", 1.06f, 1f);
        ObjectAnimator sd_y = ObjectAnimator.ofFloat(speedView, "scaleY", 1.06f, 1f);
        AnimatorSet up   = new AnimatorSet(); up.playTogether(su_x, su_y); up.setDuration(150);
        AnimatorSet down = new AnimatorSet(); down.playTogether(sd_x, sd_y); down.setDuration(150);
        AnimatorSet pulse = new AnimatorSet(); pulse.playSequentially(up, down); pulse.start();
    }
}
