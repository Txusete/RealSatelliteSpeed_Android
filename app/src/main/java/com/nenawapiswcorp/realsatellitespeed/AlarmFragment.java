package com.nenawapiswcorp.realsatellitespeed;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.NumberPicker;
import android.widget.TextView;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdView;
import com.google.android.material.switchmaterial.SwitchMaterial;
import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;

/**
 * Fragment for alarm configuration.
 * Mirrors iOS AlarmViewController: card layout, +/- buttons, alarm switch.
 */
public class AlarmFragment extends Fragment {

    // MARK: - UI Components
    private TextView speedValueView;
    private TextView unitLabelView;
    private ImageButton btnPlus;
    private ImageButton btnMinus;
    private SwitchMaterial alarmSwitch;
    private ImageView bellIcon;
    private NumberPicker speedPicker;
    private AdView adView;

    // MARK: - Constants
    private static final int MIN_SPEED = 1;
    private static final int MAX_SPEED = 500;
    private static final String PRODUCTION_AD_UNIT_ID = "ca-app-pub-2234749939542398/3373763327";
    private static final String[] UNIT_NAMES = {"km/h", "mph", "m/s"};

    // MARK: - Lifecycle

    public AlarmFragment() {}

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
        setupBanner();
        applyWindowInsets();
    }

    @Override
    public void onResume() {
        super.onResume();
        // Refresh banner ad each time the fragment becomes visible
        if (adView != null) {
            adView.resume();
            adView.loadAd(new AdRequest.Builder().build());
        }
        // Keep unit label in sync if user changed unit in speed tab
        if (unitLabelView != null) {
            unitLabelView.setText(UNIT_NAMES[AppConfig.getInstance().getSpeedUnit()]);
        }
    }

    @Override
    public void onPause() {
        if (adView != null) adView.pause();
        super.onPause();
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
        speedValueView = requireActivity().findViewById(R.id.textViewAlarmSpeed);
        unitLabelView  = requireActivity().findViewById(R.id.textViewAlarmUnit);
        btnPlus        = requireActivity().findViewById(R.id.btnPlus);
        btnMinus       = requireActivity().findViewById(R.id.btnMinus);
        alarmSwitch    = requireActivity().findViewById(R.id.switch1);
        bellIcon       = requireActivity().findViewById(R.id.bellIcon);
        speedPicker    = requireActivity().findViewById(R.id.numberPickerMaxSpeed);

        speedPicker.setMinValue(MIN_SPEED);
        speedPicker.setMaxValue(MAX_SPEED);
    }

    private void setupListeners() {
        alarmSwitch.setOnCheckedChangeListener((buttonView, isChecked) -> onAlarmSwitchChanged(isChecked));
        btnPlus.setOnClickListener(v  -> commitSpeedValue(AppConfig.getInstance().getAlarmMaxSpeed() + 1));
        btnMinus.setOnClickListener(v -> commitSpeedValue(AppConfig.getInstance().getAlarmMaxSpeed() - 1));
    }

    private void loadValuesFromConfig() {
        int currentSpeed = AppConfig.getInstance().getAlarmMaxSpeed();
        boolean alarmOn  = AppConfig.getInstance().isAlarmSet();
        speedPicker.setValue(currentSpeed);
        speedValueView.setText(String.valueOf(currentSpeed));
        alarmSwitch.setChecked(alarmOn);
        unitLabelView.setText(UNIT_NAMES[AppConfig.getInstance().getSpeedUnit()]);
    }

    private void setupBanner() {
        FrameLayout adContainer = requireActivity().findViewById(R.id.adContainerAlarm);
        adView = Tools.getInstance().loadGoogleBanner(adContainer, PRODUCTION_AD_UNIT_ID, 0);
    }

    private void applyWindowInsets() {
        View spacer = requireActivity().findViewById(R.id.adAlarmSpacer);
        spacer.post(() -> {
            int offset = MainActivity.getBottomNavTotalHeight();
            if (offset > 0) {
                androidx.constraintlayout.widget.ConstraintLayout.LayoutParams lp =
                        (androidx.constraintlayout.widget.ConstraintLayout.LayoutParams) spacer.getLayoutParams();
                lp.bottomMargin = offset;
                spacer.setLayoutParams(lp);
            }
        });
    }

    // MARK: - Event Handlers

    private void onAlarmSwitchChanged(boolean isChecked) {
        AppConfig.getInstance().setAlarmSet(isChecked);
        AppConfig.getInstance().saveConfig();
        animateBellIcon(isChecked);
    }

    /** Clamps and persists the new speed value, then animates — mirrors iOS commitSpeedValue() */
    private void commitSpeedValue(int newSpeed) {
        int safe = Math.max(MIN_SPEED, Math.min(MAX_SPEED, newSpeed));
        AppConfig.getInstance().setAlarmMaxSpeed(safe);
        AppConfig.getInstance().saveConfig();
        speedPicker.setValue(safe);
        speedValueView.setText(String.valueOf(safe));
        animateValueChange();
    }

    // MARK: - Animations

    private void animateValueChange() {
        ObjectAnimator su_x = ObjectAnimator.ofFloat(speedValueView, "scaleX", 1f, 1.08f);
        ObjectAnimator su_y = ObjectAnimator.ofFloat(speedValueView, "scaleY", 1f, 1.08f);
        ObjectAnimator sd_x = ObjectAnimator.ofFloat(speedValueView, "scaleX", 1.08f, 1f);
        ObjectAnimator sd_y = ObjectAnimator.ofFloat(speedValueView, "scaleY", 1.08f, 1f);
        AnimatorSet up   = new AnimatorSet(); up.playTogether(su_x, su_y); up.setDuration(125);
        AnimatorSet down = new AnimatorSet(); down.playTogether(sd_x, sd_y); down.setDuration(125);
        AnimatorSet pulse = new AnimatorSet(); pulse.playSequentially(up, down); pulse.start();
    }

    private void animateBellIcon(boolean alarmOn) {
        int color = alarmOn ? 0xFF3399FF : 0xFFFFFFFF;
        ObjectAnimator su_x = ObjectAnimator.ofFloat(bellIcon, "scaleX", 1f, 1.25f);
        ObjectAnimator su_y = ObjectAnimator.ofFloat(bellIcon, "scaleY", 1f, 1.25f);
        ObjectAnimator sd_x = ObjectAnimator.ofFloat(bellIcon, "scaleX", 1.25f, 1f);
        ObjectAnimator sd_y = ObjectAnimator.ofFloat(bellIcon, "scaleY", 1.25f, 1f);
        AnimatorSet up   = new AnimatorSet(); up.playTogether(su_x, su_y); up.setDuration(150);
        AnimatorSet down = new AnimatorSet(); down.playTogether(sd_x, sd_y); down.setDuration(150);
        AnimatorSet pulse = new AnimatorSet(); pulse.playSequentially(up, down); pulse.start();
        bellIcon.setColorFilter(color);
    }
}
