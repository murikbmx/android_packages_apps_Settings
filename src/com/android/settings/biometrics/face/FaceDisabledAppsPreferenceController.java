/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.biometrics.face;

import android.content.Context;

import com.android.settings.core.BasePreferenceController;

/** Opens the list of apps that must not use face authentication. */
public class FaceDisabledAppsPreferenceController extends BasePreferenceController {

    public static final String KEY = "security_settings_face_disabled_apps";

    public FaceDisabledAppsPreferenceController(Context context, String key) {
        super(context, key);
    }

    @Override
    public int getAvailabilityStatus() {
        return FaceSettings.isFaceHardwareDetected(mContext) ? AVAILABLE : UNSUPPORTED_ON_DEVICE;
    }
}
