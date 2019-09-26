package com.nenawapiswcorp.realsatellitespeed;


import android.os.Bundle;
import android.support.annotation.Nullable;
import android.support.constraint.ConstraintLayout;
import android.support.v4.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CompoundButton;
import android.widget.LinearLayout;
import android.widget.NumberPicker;
import android.widget.Switch;

import com.nenawapiswcorp.realsatellitespeed.Tools.AppConfig;
import com.nenawapiswcorp.realsatellitespeed.Tools.Tools;


/**
 * A simple {@link Fragment} subclass.
 */
public class AlarmFragment extends Fragment {


    public AlarmFragment() {
        // Required empty public constructor
    }


    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        return inflater.inflate(R.layout.fragment_alarm, container, false);
    }

    @Override
    public void onActivityCreated(@Nullable Bundle savedInstanceState) {
        super.onActivityCreated(savedInstanceState);
        Tools.getInstance().loadGoogleBanner((ConstraintLayout) getActivity().findViewById(R.id.constraintLayoutAlarm),"ca-app-pub-2234749939542398/4748358675",0);

        final NumberPicker picker = getActivity().findViewById(R.id.numberPickerMaxSpeed);
        picker.setMinValue(1);
        picker.setMaxValue(300);
        picker.setValue(AppConfig.getInstance().getAlarmMaxSpeed());
        picker.setEnabled(AppConfig.getInstance().isAlarmSet());

        picker.setOnValueChangedListener(new NumberPicker.OnValueChangeListener() {
            @Override
            public void onValueChange(NumberPicker picker, int oldVal, int newVal) {
                AppConfig.getInstance().setAlarmMaxSpeed(newVal);
            }
        });

        Switch switchSpeed = getActivity().findViewById(R.id.switch1);
        switchSpeed.setChecked(AppConfig.getInstance().isAlarmSet());
        switchSpeed.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                AppConfig.getInstance().setAlarmSet(isChecked);
                picker.setEnabled(isChecked);

            }
        });

    }

}
