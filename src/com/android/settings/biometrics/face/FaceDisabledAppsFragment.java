/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.biometrics.face;

import android.app.settings.SettingsEnums;
import android.content.Context;
import android.content.pm.LauncherActivityInfo;
import android.content.pm.LauncherApps;
import android.content.pm.UserInfo;
import android.os.Bundle;
import android.os.UserHandle;
import android.os.UserManager;
import android.provider.Settings;
import android.text.TextUtils;

import androidx.preference.PreferenceCategory;
import androidx.preference.PreferenceGroup;
import androidx.preference.SwitchPreferenceCompat;

import com.android.settings.R;
import com.android.settings.SettingsPreferenceFragment;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Lists launchable apps and lets the user turn off face authentication for each. */
public class FaceDisabledAppsFragment extends SettingsPreferenceFragment {

    @Override
    public int getMetricsCategory() {
        return SettingsEnums.FACE;
    }

    @Override
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        addPreferencesFromResource(R.xml.placeholder_preference_screen);
        getActivity().setTitle(R.string.face_disabled_apps_title);
    }

    @Override
    public void onResume() {
        super.onResume();
        final PreferenceGroup screen = getPreferenceScreen();
        screen.removeAll();

        final int userId = UserHandle.myUserId();
        addApps(screen, userId);

        // The private space is listed only while it is unlocked, so its apps stay hidden.
        final UserManager userManager = getActivity().getSystemService(UserManager.class);
        for (UserInfo profile : userManager.getProfiles(userId)) {
            if (profile.id == userId || !profile.isPrivateProfile()
                    || profile.isQuietModeEnabled()) {
                continue;
            }
            final PreferenceCategory category = new PreferenceCategory(getPrefContext());
            category.setKey("private_space");
            category.setTitle(R.string.private_space_title);
            screen.addPreference(category);
            addApps(category, profile.id);
        }
    }

    private void addApps(PreferenceGroup group, int userId) {
        final Context context = getActivity();
        final Set<String> disabled = readPackages(userId);
        final List<LauncherActivityInfo> apps = new ArrayList<>(
                context.getSystemService(LauncherApps.class)
                        .getActivityList(null, UserHandle.of(userId)));
        final Collator collator = Collator.getInstance();
        apps.sort((a, b) -> collator.compare(a.getLabel().toString(), b.getLabel().toString()));

        final Set<String> added = new HashSet<>();
        for (LauncherActivityInfo app : apps) {
            final String packageName = app.getComponentName().getPackageName();
            if (!added.add(packageName)) {
                continue;
            }
            final SwitchPreferenceCompat p = new SwitchPreferenceCompat(getPrefContext());
            p.setKey(userId + ":" + packageName);
            p.setPersistent(false);
            p.setTitle(app.getLabel());
            p.setIcon(app.getBadgedIcon(0));
            p.setChecked(disabled.contains(packageName));
            p.setOnPreferenceChangeListener((preference, newValue) -> {
                final Set<String> packages = readPackages(userId);
                if ((Boolean) newValue) {
                    packages.add(packageName);
                } else {
                    packages.remove(packageName);
                }
                return Settings.Secure.putStringForUser(getContentResolver(),
                        Settings.Secure.FACE_DISABLED_APPS, TextUtils.join(",", packages), userId);
            });
            group.addPreference(p);
        }
    }

    private Set<String> readPackages(int userId) {
        final String value = Settings.Secure.getStringForUser(getContentResolver(),
                Settings.Secure.FACE_DISABLED_APPS, userId);
        return TextUtils.isEmpty(value) ? new LinkedHashSet<>()
                : new LinkedHashSet<>(Arrays.asList(value.split(",")));
    }
}
