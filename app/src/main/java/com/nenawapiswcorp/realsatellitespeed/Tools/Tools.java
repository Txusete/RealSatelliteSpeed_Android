package com.nenawapiswcorp.realsatellitespeed.Tools;

import android.content.res.Resources;
import android.support.constraint.ConstraintLayout;
import android.util.TypedValue;

import com.google.android.gms.ads.AdRequest;
import com.google.android.gms.ads.AdSize;
import com.google.android.gms.ads.AdView;

public class Tools {
    private static final Tools ourInstance = new Tools();

    public static Tools getInstance() {
        return ourInstance;
    }

    private Tools() {
    }

    public void loadGoogleBanner(ConstraintLayout layout, String strBannerID,int iBottomMargin) {
        AdView adView;
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT);
        params.bottomToBottom = layout.getId();
        params.leftToLeft = layout.getId();
        params.rightToRight = layout.getId();
        params.bottomMargin = Tools.convertInt2DP(iBottomMargin);
        // Create a banner ad
        adView = new AdView(layout.getContext());
        adView.setAdSize(AdSize.BANNER);
        adView.setAdUnitId(this.getGoogleBannerID(strBannerID));

        // Add the AdView to the view hierarchy.
        if(AppConfig.getInstance().getShowAdds()) {
            layout.addView(adView, params);
        }

        AdRequest adRequest = new AdRequest.Builder().addTestDevice("0F90CBFDCEF6A5847AB395CF0D4ECF09").build();

        // Start loading the ad.
        adView.loadAd(adRequest);
    }

    public String getGoogleBannerID(String strBannerID) {
        if (AppConfig.getInstance().isDebugApp()) {
            return "ca-app-pub-3940256099942544/6300978111";
        } else {
            return strBannerID;
        }
    }

    /**
     *Transforma un valor (int) en el equivalente a dp
     * @param iValue2Convert Valor a convertir
     * @return valor en dp
     */
    public static int convertInt2DP(int iValue2Convert){
        Resources r = AppConfig.getContext().getResources();
        return (int) TypedValue.applyDimension(
                TypedValue.COMPLEX_UNIT_DIP,
                iValue2Convert,
                r.getDisplayMetrics()
        );
    }

}
