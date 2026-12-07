/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.fuelgauge;

import android.content.Context;
import android.os.SystemProperties;

import androidx.preference.ListPreference;
import androidx.preference.Preference;

import com.android.settings.R;
import com.android.settings.core.BasePreferenceController;

import lineageos.health.HealthInterface;

/**
 * Input current limit used while charging slowly (5V only). Shown only while the
 * charging speed is set to slow; init writes the value to the kernel.
 */
public class SlowChargingCurrentPreferenceController extends BasePreferenceController
        implements Preference.OnPreferenceChangeListener {

    static final String KEY = "slow_charging_current";
    /** vendor.lineage.health.FastChargeMode.NONE */
    static final int FAST_CHARGE_MODE_NONE = 1;

    private static final String PROP_CURRENT_MA = "persist.sys.slow_charge_ma";
    private static final String DEFAULT_CURRENT_MA = "1500";

    private HealthInterface mHealthInterface;

    public SlowChargingCurrentPreferenceController(Context context, String key) {
        super(context, key);

        try {
            mHealthInterface = HealthInterface.getInstance(context);
        } catch (RuntimeException e) {
            // Not supported.
        }
    }

    @Override
    public int getAvailabilityStatus() {
        return mContext.getResources().getBoolean(R.bool.config_show_slow_charging_current)
                && mHealthInterface != null && mHealthInterface.isFastChargeSupported()
                ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }

    @Override
    public void updateState(Preference preference) {
        ListPreference listPreference = (ListPreference) preference;
        int index = listPreference.findIndexOfValue(
                SystemProperties.get(PROP_CURRENT_MA, DEFAULT_CURRENT_MA));
        if (index < 0) {
            index = listPreference.findIndexOfValue(DEFAULT_CURRENT_MA);
        }
        listPreference.setValueIndex(index);
        preference.setVisible(isChargingSlowly());
    }

    @Override
    public boolean onPreferenceChange(Preference preference, Object newValue) {
        SystemProperties.set(PROP_CURRENT_MA, (String) newValue);
        return true;
    }

    private boolean isChargingSlowly() {
        return mHealthInterface.getFastChargeMode() == FAST_CHARGE_MODE_NONE;
    }
}
