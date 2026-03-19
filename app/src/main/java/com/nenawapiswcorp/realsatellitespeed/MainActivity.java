package com.nenawapiswcorp.realsatellitespeed;

import android.graphics.drawable.Drawable;
import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;
import androidx.core.graphics.drawable.DrawableCompat;
import androidx.viewpager.widget.PagerAdapter;
import androidx.viewpager.widget.ViewPager;

import android.view.Menu;
import android.view.MenuItem;

import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {

    // MARK: - UI Components
    private ViewPager viewPager;

    // MARK: - Constants
    private static final String GOOGLE_ADS_APP_ID = "ca-app-pub-2234749939542398~2127254139";
    private static final int NUM_TABS = 2;
    private static final int SPEED_TAB_INDEX = 0;
    private static final int ALARM_TAB_INDEX = 1;

    // MARK: - Lifecycle

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        setupGoogleAds();
        setupToolbar();
        setupViewPager();
    }

    // MARK: - Setup Methods

    private void setupGoogleAds() {
        MobileAds.initialize(this);
    }

    private void setupToolbar() {
        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.logo_29x29);
        setSupportActionBar(toolbar);
    }

    private void setupViewPager() {
        viewPager = findViewById(R.id.viewPager);
        PagerAdapter pagerAdapter = new TabPagerAdapter(getSupportFragmentManager(), NUM_TABS);
        viewPager.setAdapter(pagerAdapter);
        viewPager.setCurrentItem(SPEED_TAB_INDEX);
    }

    // MARK: - Menu Management

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        styleMenuIcons(menu);
        return true;
    }

    private void styleMenuIcons(Menu menu) {
        Drawable drawableAlarm = menu.findItem(R.id.action_alarm).getIcon();
        Drawable drawableSpeed = menu.findItem(R.id.action_speed).getIcon();

        drawableAlarm = DrawableCompat.wrap(drawableAlarm);
        DrawableCompat.setTint(drawableAlarm, ContextCompat.getColor(this, R.color.Red));
        menu.findItem(R.id.action_alarm).setIcon(drawableAlarm);

        drawableSpeed = DrawableCompat.wrap(drawableSpeed);
        DrawableCompat.setTint(drawableSpeed, ContextCompat.getColor(this, R.color.White));
        menu.findItem(R.id.action_speed).setIcon(drawableSpeed);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();

        if (id == R.id.action_speed) {
            viewPager.setCurrentItem(SPEED_TAB_INDEX);
            return true;
        } else if (id == R.id.action_alarm) {
            viewPager.setCurrentItem(ALARM_TAB_INDEX);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
