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

package com.android.settings.network;

import android.content.Context;
import android.content.pm.PackageManager;

import com.android.settings.core.BasePreferenceController;

/**
 * Shows a mobile network status bar preference (network type overlay, LTE icon style, VoLTE and
 * VoWiFi icons) only on devices that have a cellular radio.
 */
public class MobileStatusBarPreferenceController extends BasePreferenceController {

    public MobileStatusBarPreferenceController(Context context, String preferenceKey) {
        super(context, preferenceKey);
    }

    static boolean hasTelephony(Context context) {
        return context.getPackageManager().hasSystemFeature(PackageManager.FEATURE_TELEPHONY);
    }

    @Override
    public int getAvailabilityStatus() {
        return hasTelephony(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }
}
