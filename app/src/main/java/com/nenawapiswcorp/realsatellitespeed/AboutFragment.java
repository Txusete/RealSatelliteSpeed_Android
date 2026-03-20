package com.nenawapiswcorp.realsatellitespeed;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.nenawapiswcorp.realsatellitespeed.Tools.ConsentManager;

/**
 * About screen — equivalent to iOS AboutViewController.
 * Shows app icon, name, version, credits and the GDPR privacy options button.
 */
public class AboutFragment extends Fragment {

    // MARK: - Lifecycle

    public AboutFragment() {}

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_about, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        setupVersion(view);
        setupPrivacyButton(view);
    }

    @Override
    public void onResume() {
        super.onResume();
        View view = getView();
        if (view == null) return;
        Button btn = view.findViewById(R.id.btnPrivacyOptions);
        if (btn != null) {
            btn.setVisibility(
                    ConsentManager.getInstance().isPrivacyOptionsRequired()
                            ? View.VISIBLE : View.GONE);
        }
    }

    // MARK: - Setup

    private void setupVersion(View view) {
        TextView versionView = view.findViewById(R.id.aboutVersion);
        try {
            String versionName = requireContext().getPackageManager()
                    .getPackageInfo(requireContext().getPackageName(), 0).versionName;
            versionView.setText(getString(R.string.about_version, versionName));
        } catch (Exception e) {
            versionView.setText("");
        }
    }

    private void setupPrivacyButton(View view) {
        Button btn = view.findViewById(R.id.btnPrivacyOptions);
        btn.setVisibility(
                ConsentManager.getInstance().isPrivacyOptionsRequired()
                        ? View.VISIBLE : View.GONE);
        btn.setOnClickListener(v ->
                ConsentManager.getInstance().presentPrivacyForm(requireActivity(), null));
    }
}
