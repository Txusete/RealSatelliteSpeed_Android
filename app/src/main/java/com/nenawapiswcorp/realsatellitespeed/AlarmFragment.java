package com.nenawapiswcorp.realsatellitespeed;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.NumberPicker;
import android.widget.Switch;

import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;

/**
 * Fragment for alarm configuration.
 * Allows users to enable/disable speed alarm and set maximum speed threshold.
 */
public class AlarmFragment extends Fragment {

    // MARK: - UI Components
    private NumberPicker speedPicker;
    private Switch alarmSwitch;

    // MARK: - Constants
    private static final int MIN_SPEED = 1;
    private static final int MAX_SPEED = 300;
    private static final String PRODUCTION_AD_UNIT_ID = "ca-app-pub-2234749939542398/4748358675";
    private static final int BANNER_BOTTOM_MARGIN_DP = 0;

    // MARK: - Lifecycle

    public AlarmFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container, Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_alarm, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);

        setupUI();
        setupListeners();
        loadValuesFromConfig();
        loadGoogleBanner();
    }

    // MARK: - Setup Methods

    private void setupUI() {
        speedPicker = getActivity().findViewById(R.id.numberPickerMaxSpeed);
        alarmSwitch = getActivity().findViewById(R.id.switch1);

        speedPicker.setMinValue(MIN_SPEED);
        speedPicker.setMaxValue(MAX_SPEED);
    }

    private void setupListeners() {
        alarmSwitch.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                onAlarmSwitchChanged(isChecked);
            }
        });

        speedPicker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
                onSpeedValueChanged(newVal);
            }
        });
    }

    private void loadValuesFromConfig() {
        int currentMaxSpeed = AppConfig.getInstance().getAlarmMaxSpeed();
        boolean alarmEnabled = AppConfig.getInstance().isAlarmSet();

        speedPicker.setValue(currentMaxSpeed);
        speedPicker.setEnabled(alarmEnabled);
        alarmSwitch.setChecked(alarmEnabled);
    }

    private void loadGoogleBanner() {
        if (AppConfig.getInstance().isProductionMode()) {
            ConstraintLayout bannerContainer = getActivity().findViewById(R.id.constraintLayoutAlarm);
            Tools.getInstance().loadGoogleBanner(
                    bannerContainer,
                    PRODUCTION_AD_UNIT_ID,
                    BANNER_BOTTOM_MARGIN_DP
            );
        }
    }

    // MARK: - Event Handlers

    private void onAlarmSwitchChanged(boolean isChecked) {
        AppConfig.getInstance().setAlarmSet(isChecked);
        AppConfig.getInstance().saveConfig();
        speedPicker.setEnabled(isChecked);
    }

    private void onSpeedValueChanged(int newSpeed) {
        AppConfig.getInstance().setAlarmMaxSpeed(newSpeed);
        AppConfig.getInstance().saveConfig();
    }

}
