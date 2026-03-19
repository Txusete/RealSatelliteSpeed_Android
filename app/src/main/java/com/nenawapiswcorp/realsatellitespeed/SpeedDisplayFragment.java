package com.nenawapiswcorp.realsatellitespeed;

import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;

import co.ceryle.radiorealbutton.RadioRealButton;
import co.ceryle.radiorealbutton.RadioRealButtonGroup;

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
    private static final String PRODUCTION_AD_UNIT_ID = "ca-app-pub-2234749939542398/3057192424";
    private static final int BANNER_BOTTOM_MARGIN_DP = 36;

    // MARK: - Speed Unit Conversion Factors
    private static final double KMH_FACTOR = 3.6;           // m/s to km/h
    private static final double MPH_FACTOR = 2.236936;      // m/s to mph

    // MARK: - UI Components
    private TextView speedView;
    private TextView altitudeView;
    private RadioRealButtonGroup unitButtonGroup;

    // MARK: - Location Services
    private LocationManager locationManager;
    private MediaPlayer mediaPlayer;

    // MARK: - Lifecycle

    public SpeedDisplayFragment() {
        // Required empty public constructor
    }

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
        loadGoogleBanner();
    }

    @Override
    public void onResume() {
        super.onResume();
        requestLocationUpdatesIfPermitted();
    }

    @Override
    public void onPause() {
        super.onPause();
        stopLocationUpdates();
    }

    // MARK: - Setup Methods

    private void setupUI() {
        speedView = getActivity().findViewById(R.id.textViewSpeed);
        altitudeView = getActivity().findViewById(R.id.textViewAltitude);
        unitButtonGroup = getActivity().findViewById(R.id.radioRealButtonGroup);

        speedView.setText("0.00");
        altitudeView.setText("Altitude: -");

        unitButtonGroup.setOnClickedButtonListener(new RadioRealButtonGroup.OnClickedButtonListener() {
            @Override
            public void onClickedButton(RadioRealButton button, int position) {
                AppConfig.getInstance().setSpeedUnit(position);
                AppConfig.getInstance().saveConfig();
            }
        });
    }

    private void setupLocationServices() {
        locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);
    }

    private void setupAudio() {
        mediaPlayer = MediaPlayer.create(getContext(), R.raw.incorrect);
    }

    private void loadGoogleBanner() {
        if (AppConfig.getInstance().isProductionMode()) {
            ConstraintLayout bannerContainer = getActivity().findViewById(R.id.constraintLayoutSpeed);
            Tools.getInstance().loadGoogleBanner(
                    bannerContainer,
                    PRODUCTION_AD_UNIT_ID,
                    BANNER_BOTTOM_MARGIN_DP
            );
        }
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
        return ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED;
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        if (requestCode == PERMISSION_REQUEST_CODE) {
            boolean allGranted = true;
            for (int result : grantResults) {
                if (result != PackageManager.PERMISSION_GRANTED) {
                    allGranted = false;
                    break;
                }
            }
            if (allGranted) {
                startLocationUpdates();
            } else {
                getActivity().finish();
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
        if (locationManager != null) {
            locationManager.removeUpdates(this);
        }
    }

    // MARK: - LocationListener Implementation

    @Override
    public void onLocationChanged(Location location) {
        if (location == null) {
            displayWaitingForSatellites();
        } else {
            displayLocationData(location);
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {
        // GPS status changed - can be used for debugging
    }

    @Override
    public void onProviderEnabled(String provider) {
        // GPS provider enabled
    }

    @Override
    public void onProviderDisabled(String provider) {
        // GPS provider disabled
    }

    // MARK: - Display Logic

    private void displayWaitingForSatellites() {
        altitudeView.setTextColor(getResources().getColor(R.color.Red));
        altitudeView.setText("Waiting for Satellites...");
    }

    private void displayLocationData(Location location) {
        double speed = convertSpeedToSelectedUnit(location.getSpeed());
        double altitude = location.getAltitude();

        checkAlarmThreshold(speed);
        updateSpeedDisplay(speed);
        updateAltitudeDisplay(altitude);
    }

    private void updateSpeedDisplay(double speed) {
        speedView.setText(String.format("%.2f", speed));
    }

    private void updateAltitudeDisplay(double altitude) {
        altitudeView.setTextColor(getResources().getColor(R.color.White));
        altitudeView.setText("Altitude: " + String.format("%.0f", altitude) + " m");
    }

    // MARK: - Speed Conversion

    /**
     * Converts speed from meters per second to the selected unit.
     * 0 = km/h, 1 = mph, 2 = m/s
     */
    private double convertSpeedToSelectedUnit(double speedMs) {
        int unit = AppConfig.getInstance().getSpeedUnit();
        switch (unit) {
            case 0: // km/h
                return speedMs * KMH_FACTOR;
            case 1: // mph
                return speedMs * MPH_FACTOR;
            case 2: // m/s
            default:
                return speedMs;
        }
    }

    // MARK: - Alarm

    private void checkAlarmThreshold(double currentSpeed) {
        if (!AppConfig.getInstance().isAlarmSet()) {
            return;
        }

        int maxSpeed = AppConfig.getInstance().getAlarmMaxSpeed();
        if (currentSpeed >= maxSpeed) {
            playAlarmSound();
        }
    }

    private void playAlarmSound() {
        try {
            if (mediaPlayer != null && !mediaPlayer.isPlaying()) {
                mediaPlayer.start();
            }
        } catch (Exception e) {
            Log.e(TAG, "Error playing alarm sound", e);
        }
    }
}
