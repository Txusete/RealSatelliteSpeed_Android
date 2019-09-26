package com.nenawapiswcorp.realsatellitespeed;


import android.Manifest;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.pm.PackageManager;
import android.location.GnssStatus;
import android.location.GpsSatellite;
import android.location.GpsStatus;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.media.MediaPlayer;
import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.v4.app.Fragment;
import android.support.v4.content.ContextCompat;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;

import java.util.Calendar;

import co.ceryle.radiorealbutton.RadioRealButton;
import co.ceryle.radiorealbutton.RadioRealButtonGroup;


/**
 * A simple {@link Fragment} subclass.
 */
public class SpeedDisplayFragment extends Fragment implements LocationListener, GpsStatus.Listener {

    final private String TAG = "RealSpeed - SpeedDisp";
    final private int PERMISSION_REQUEST_RESULT = 1234; //a constant for permission request popup
    LocationManager locationManager;
    TextView textViewSpeed;
    TextView textViewAltitude;
    RadioRealButtonGroup radioRealButtonGroup;
    GpsStatus lastGpsStatus;
    MediaPlayer mp;

    public SpeedDisplayFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View view = inflater.inflate(R.layout.fragment_speed_display, container, false);

        return view;
    }

    @Override
    public void onPause() {
        super.onPause();

        if (locationManager != null) {
            locationManager.removeGpsStatusListener(this);
            locationManager.removeUpdates(this);
        }
    }

    @Override
    public void onResume() {
        super.onResume();

        if (ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED ||
                ContextCompat.checkSelfPermission(getContext(), Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(new String[]{
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.ACCESS_FINE_LOCATION
                    },
                    PERMISSION_REQUEST_RESULT);
        } else {
            locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this);
            locationManager.addGpsStatusListener(this);
            onLocationChanged(null);
        }
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Tools.getInstance().loadGoogleBanner((ConstraintLayout) getActivity().findViewById(R.id.constraintLayoutSpeed), "ca-app-pub-2234749939542398/3057192424", 36);

        textViewSpeed = getActivity().findViewById(R.id.textViewSpeed);
        textViewAltitude = getActivity().findViewById(R.id.textViewAltitude);
        radioRealButtonGroup = (RadioRealButtonGroup) getActivity().findViewById(R.id.radioRealButtonGroup);
        textViewSpeed.setText("0.00");
        textViewAltitude.setText("Altitude: -");
        locationManager = (LocationManager) getActivity().getSystemService(Context.LOCATION_SERVICE);

        mp = MediaPlayer.create(getContext(), R.raw.incorrect);

        radioRealButtonGroup.setOnClickedButtonListener(new RadioRealButtonGroup.OnClickedButtonListener() {
            @Override
            public void onClickedButton(RadioRealButton button, int position) {
                AppConfig.getInstance().setSpeedUnit(position);
            }
        });
    }

    @SuppressLint("MissingPermission")
    @Override
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        switch (requestCode) {
            case PERMISSION_REQUEST_RESULT: {
                for (int grantResult : grantResults) {
                    if (grantResult != PackageManager.PERMISSION_GRANTED) {
                        getActivity().finish();
                    } else {
                        locationManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 1000, 0, this);
                        locationManager.addGpsStatusListener(this);
                        this.onLocationChanged(null);
                    }
                }
            }
        }
    }

    //region Listeners
    @Override
    public void onLocationChanged(Location location) {

        if (location == null) {
            // if you can't get speed because reasons :)
            textViewAltitude.setTextColor(AppConfig.getContext().getResources().getColor(R.color.Red));
            textViewAltitude.setText("Waiting for Satellites...");
        } else {
            //int speed=(int) ((location.getSpeed()) is the standard which returns meters per second.
            double speed = 0.0;
            double altitude = location.getAltitude();

            switch (AppConfig.getInstance().getSpeedUnit()) {
                case 0: //km/h
                    speed = (double) (location.getSpeed() * 3.6);
                    break;
                case 1: //Miles / h
                    speed = (double) (location.getSpeed() * 2.236936);
                    break;
                case 2: //m/s
                    speed = (double) location.getSpeed();
                    break;
            }

            if(AppConfig.getInstance().isAlarmSet() && speed >= AppConfig.getInstance().getAlarmMaxSpeed()){
                try {
                    if (!mp.isPlaying()) {
                        mp.stop();
                        mp.release();
                        mp = MediaPlayer.create(getContext(), R.raw.incorrect);
                    }
                    mp.start();
                } catch(Exception e) { e.printStackTrace(); }
            }

            textViewAltitude.setTextColor(AppConfig.getContext().getResources().getColor(R.color.White));
            textViewSpeed.setText(String.format("%.2f", speed));
            textViewAltitude.setText("Altitude: " + String.format("%.0f", altitude) + " m");
        }
    }

    @Override
    public void onStatusChanged(String provider, int status, Bundle extras) {


    }

    @Override
    public void onProviderEnabled(String provider) {

    }

    @Override
    public void onProviderDisabled(String provider) {

    }

    @SuppressLint("MissingPermission")
    @Override
    public void onGpsStatusChanged(int event) {
        switch (event) {
            case GpsStatus.GPS_EVENT_STARTED:
                Log.i(TAG, "event started");
            case GpsStatus.GPS_EVENT_STOPPED:
                Log.i(TAG, "event stopped");
            case GpsStatus.GPS_EVENT_FIRST_FIX:
                Log.i(TAG, "first fix");
            case GpsStatus.GPS_EVENT_SATELLITE_STATUS:
                Log.i(TAG, "sat status");
                this.lastGpsStatus = locationManager.getGpsStatus(this.lastGpsStatus);

                if (lastGpsStatus != null) {
//                    for (GpsSatellite sat: lastGpsStatus.getSatellites()) {
//                        Log.i(TAG, "Sat: " + sat.usedInFix());
//                    }

                } else {
                    Log.e(TAG, "GPS Status es null");
                }

                Location location = locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER);
                this.onLocationChanged(location);
        }

    }
    //endregion
}
