package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.app.Application;
import android.content.Context;

public class AppConfig extends Application {
    private static AppConfig mInstance;

    public static synchronized AppConfig getInstance() {
        return mInstance;
    }

    private static String TAG = "RealSatSpeed - AppConfig";
    private static String APP_VERSION = "Version 1.0.0";

    private Boolean _bIsDebugApp = false;
    private Boolean _bShowAdds = true;

    /**
     * 0 = Km/h, 1 = Miles / h, 2 = m/s
     */
    private int _iSpeedUnit = 0;
    private int _iAlarmMaxSpeed=100;
    private boolean _bAlarmSet=false;


    public void onCreate() {
        super.onCreate();
        mInstance = this;
        // ReadConfig();
    }

    public static Context getContext() {
        return mInstance.getApplicationContext();
    }

    public Boolean isDebugApp(){
        return this._bIsDebugApp;
    }

    //region Setters/getters

    /**
     * 0 = Km/h, 1 = Miles / h, 2 = m/s
     * @return
     */
    public int getSpeedUnit() {
        return _iSpeedUnit;
    }
    /**
     * 0 = Km/h, 1 = Miles / h, 2 = m/s
     * @return
     */
    public void setSpeedUnit(int iSpeedUnit) {
        this._iSpeedUnit = iSpeedUnit;
    }

    public int getAlarmMaxSpeed() {
        return _iAlarmMaxSpeed;
    }

    public void setAlarmMaxSpeed(int iAlarmMaxSpeed) {
        this._iAlarmMaxSpeed = iAlarmMaxSpeed;
    }
    public boolean isAlarmSet() {
        return _bAlarmSet;
    }

    public void setAlarmSet(boolean bAlarmSet) {
        this._bAlarmSet = bAlarmSet;
    }
    public Boolean getShowAdds() {
        return _bShowAdds;
    }
    //endregion
}
