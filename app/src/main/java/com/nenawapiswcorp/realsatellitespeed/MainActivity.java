package com.nenawapiswcorp.realsatellitespeed;

import android.graphics.drawable.Drawable;
import android.os.Bundle;
import android.support.annotation.NonNull;
import android.support.design.widget.FloatingActionButton;
import android.support.design.widget.Snackbar;
import android.support.design.widget.TabLayout;
import android.support.v4.content.ContextCompat;
import android.support.v4.graphics.drawable.DrawableCompat;
import android.support.v4.view.PagerAdapter;
import android.support.v4.view.ViewPager;
import android.support.v7.app.AppCompatActivity;
import android.support.v7.widget.Toolbar;
import android.view.View;
import android.view.Menu;
import android.view.MenuItem;

import com.google.android.gms.ads.MobileAds;

public class MainActivity extends AppCompatActivity {

    ViewPager viewPager;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        MobileAds.initialize(this, "ca-app-pub-2234749939542398~2127254139");

        Toolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setLogo(R.drawable.logo_29x29);
        setSupportActionBar(toolbar);



        configureTabLayout();
    }

    private void configureTabLayout() {
        // to work with a tablayout
//        TabLayout tabLayout = findViewById(R.id.tab_layout);
//
//        tabLayout.addTab(tabLayout.newTab().setText("Speed"));
//        tabLayout.addTab(tabLayout.newTab().setText("Alarm"));
//
//        final ViewPager viewPager = findViewById(R.id.viewPager);
//        final PagerAdapter pagerAdapter = new TabPagerAdapter(getSupportFragmentManager(),tabLayout.getTabCount());
//
//        viewPager.setAdapter(pagerAdapter);
//        viewPager.addOnPageChangeListener(new TabLayout.TabLayoutOnPageChangeListener(tabLayout));
//        tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
//            @Override
//            public void onTabSelected(TabLayout.Tab tab) {
//                viewPager.setCurrentItem(tab.getPosition());
//            }
//
//            @Override
//            public void onTabUnselected(TabLayout.Tab tab) {
//
//            }
//
//            @Override
//            public void onTabReselected(TabLayout.Tab tab) {
//
//            }
//        });

//        TabLayout tabLayout = findViewById(R.id.tab_layout);
//
//        tabLayout.addTab(tabLayout.newTab().setText("Speed"));
//        tabLayout.addTab(tabLayout.newTab().setText("Alarm"));

        //to work with the menu toolbar
        viewPager = findViewById(R.id.viewPager);
        final PagerAdapter pagerAdapter = new TabPagerAdapter(getSupportFragmentManager(),2);

        viewPager.setAdapter(pagerAdapter);
        viewPager.setCurrentItem(0);


    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        // Inflate the menu; this adds items to the action bar if it is present.
        getMenuInflater().inflate(R.menu.menu_main, menu);

        Drawable drawableAlarm = menu.findItem(R.id.action_alarm).getIcon();
        Drawable drawableSpeed = menu.findItem(R.id.action_speed).getIcon();

        drawableAlarm = DrawableCompat.wrap(drawableAlarm);
        DrawableCompat.setTint(drawableAlarm, ContextCompat.getColor(this,R.color.Red));
        menu.findItem(R.id.action_alarm).setIcon(drawableAlarm);

        drawableSpeed = DrawableCompat.wrap(drawableSpeed);
        DrawableCompat.setTint(drawableSpeed, ContextCompat.getColor(this,R.color.White));
        menu.findItem(R.id.action_speed).setIcon(drawableSpeed);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        // Handle action bar item clicks here. The action bar will
        // automatically handle clicks on the Home/Up button, so long
        // as you specify a parent activity in AndroidManifest.xml.
        int id = item.getItemId();

        //noinspection SimplifiableIfStatement
        if (id == R.id.action_speed) {
            viewPager.setCurrentItem(0);
            return true;
        } else if (id == R.id.action_alarm) {
            viewPager.setCurrentItem(1);
            return true;
        }

        return super.onOptionsItemSelected(item);
    }
}
