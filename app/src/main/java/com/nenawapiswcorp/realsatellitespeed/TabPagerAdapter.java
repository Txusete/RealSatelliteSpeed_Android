package com.nenawapiswcorp.realsatellitespeed;

import androidx.fragment.app.Fragment;
import androidx.fragment.app.FragmentManager;
import androidx.fragment.app.FragmentPagerAdapter;

/**
 * Adapter that manages the three main fragments: Speed, Alarm and About views
 */
public class TabPagerAdapter extends FragmentPagerAdapter {
    // MARK: - Constants
    private static final int TAB_SPEED = 0;
    private static final int TAB_ALARM = 1;
    private static final int TAB_ABOUT = 2;

    // MARK: - Properties
    private final int tabCount;

    // MARK: - Lifecycle

    public TabPagerAdapter(FragmentManager fragmentManager, int numberOfTabs) {
        super(fragmentManager, BEHAVIOR_RESUME_ONLY_CURRENT_FRAGMENT);
        this.tabCount = numberOfTabs;
    }

    // MARK: - FragmentPagerAdapter Implementation

    @Override
    public Fragment getItem(int position) {
        switch (position) {
            case TAB_SPEED: return new SpeedDisplayFragment();
            case TAB_ALARM: return new AlarmFragment();
            case TAB_ABOUT: return new AboutFragment();
            default:        return null;
        }
    }

    @Override
    public int getCount() {
        return tabCount;
    }
}
