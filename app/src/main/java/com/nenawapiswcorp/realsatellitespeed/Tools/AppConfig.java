package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.app.Application;
import android.content.Context;
import android.content.SharedPreferences;

import com.nenawapiswcorp.realsatellitespeed.BuildConfig;

public class AppConfig extends Application {
    private static AppConfig mInstance;
    private SharedPreferences sharedPreferences;

    public static synchronized AppConfig getInstance() {
        return mInstance;
    }

    // MARK: - Constants
    private static final String TAG = "RealSatSpeed - AppConfig";
    private static final String APP_VERSION = "Version 1.0.0";
    private static final String PREFS_NAME = "RealSatSpeedPrefs";

    // MARK: - SharedPreferences Keys
    private static class Keys {
        static final String UNIT_SELECTED = "unitSelected";
        static final String ALARM_SET = "alarmSet";
        static final String ALARM_MAX_SPEED = "alarmMaxSpeed";
        static final String SHOW_ADDS = "showAdds";
        static final String IS_DEBUG_APP = "isDebugApp";
    }

    // MARK: - Properties
    // Automatically true in release builds, false in debug builds
    private boolean productionMode = !BuildConfig.DEBUG;


    // MARK: - Lifecycle
    @Override
    public void onCreate() {
        super.onCreate();
        mInstance = this;
        sharedPreferences = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE);
    }

    public static Context getContext() {
        return mInstance.getApplicationContext();
    }

    // MARK: - Getters

    /**
     * Unit selected on the control: 0 = km/h, 1 = miles/h, 2 = m/s
     */
    public int getSpeedUnit() {
        return sharedPreferences.getInt(Keys.UNIT_SELECTED, 0);
    }

    public int getAlarmMaxSpeed() {
        return sharedPreferences.getInt(Keys.ALARM_MAX_SPEED, 100);
    }

    public boolean isAlarmSet() {
        return sharedPreferences.getBoolean(Keys.ALARM_SET, false);
    }

    public boolean getShowAdds() {
        return sharedPreferences.getBoolean(Keys.SHOW_ADDS, true);
    }

    public boolean isDebugApp() {
        return sharedPreferences.getBoolean(Keys.IS_DEBUG_APP, false);
    }

    public boolean isProductionMode() {
        return productionMode;
    }

    public void setProductionMode(boolean productionMode) {
        this.productionMode = productionMode;
    }

    /**
     * Unit selected on the control: 0 = km/h, 1 = miles/h, 2 = m/s
     */
    public void setSpeedUnit(int speedUnit) {
        sharedPreferences.edit().putInt(Keys.UNIT_SELECTED, speedUnit).apply();
    }

    public void setAlarmMaxSpeed(int maxSpeed) {
        sharedPreferences.edit().putInt(Keys.ALARM_MAX_SPEED, maxSpeed).apply();
    }

    public void setAlarmSet(boolean alarmSet) {
        sharedPreferences.edit().putBoolean(Keys.ALARM_SET, alarmSet).apply();
    }

    public void setShowAdds(boolean showAdds) {
        sharedPreferences.edit().putBoolean(Keys.SHOW_ADDS, showAdds).apply();
    }


    /**
     * Saves the current configuration (no-op — SharedPreferences.apply() persists automatically)
     */
    public void saveConfig() {
        // SharedPreferences is persisted automatically through apply()
    }
}
