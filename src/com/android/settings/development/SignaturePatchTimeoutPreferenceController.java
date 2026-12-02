/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.android.settings.development;

import android.content.Context;
import android.provider.Settings;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.core.PreferenceControllerMixin;
import com.android.settingslib.development.DeveloperOptionsPreferenceController;

/**
 * Auto-disable timeout for the signature patches feature. Options are
 * 1 / 5 / 15 minutes, or "until turned off" (value 0, which still resets at reboot).
 */
public class SignaturePatchTimeoutPreferenceController extends DeveloperOptionsPreferenceController
        implements Preference.OnPreferenceChangeListener, PreferenceControllerMixin {

    private static final String KEY = "signature_patch_timeout";
    private static final String GLOBAL_KEY = "signature_patch_timeout_ms";

    private static final long DEFAULT_TIMEOUT_MS = 5 * 60 * 1000L;

    public SignaturePatchTimeoutPreferenceController(Context context) {
        super(context);
    }

    @Override
    public String getPreferenceKey() {
        return KEY;
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        final long value = Long.parseLong((String) newValue);
        Settings.Global.putLong(mContext.getContentResolver(), GLOBAL_KEY, value);
        updateSummary((ListPreference) preference, value);
        return true;
    }

    @Override
    public void updateState(Preference preference) {
        final ListPreference listPreference = (ListPreference) preference;
        final long value = Settings.Global.getLong(mContext.getContentResolver(), GLOBAL_KEY,
                DEFAULT_TIMEOUT_MS);
        listPreference.setValue(Long.toString(value));
        updateSummary(listPreference, value);
    }

    private void updateSummary(ListPreference listPreference, long value) {
        final int index = listPreference.findIndexOfValue(Long.toString(value));
        if (index >= 0) {
            listPreference.setSummary(listPreference.getEntries()[index]);
        }
    }

    @Override
    protected void onDeveloperOptionsSwitchDisabled() {
        super.onDeveloperOptionsSwitchDisabled();
        Settings.Global.putLong(mContext.getContentResolver(), GLOBAL_KEY, DEFAULT_TIMEOUT_MS);
    }
}
