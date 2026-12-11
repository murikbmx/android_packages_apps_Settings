/*
 * SPDX-FileCopyrightText: The LineageOS Project
 * SPDX-License-Identifier: Apache-2.0
 */

package com.android.settings.sound.qstile;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.drawable.Icon;
import android.media.AudioAttributes;
import android.media.AudioManager;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.service.quicksettings.Tile;
import android.service.quicksettings.TileService;

import com.android.settings.R;

/**
 * Cycles the ringer mode: sound → silent → vibrate → sound, vibrating on
 * the switch to vibrate. Uses the
 * internal ringer mode, as the volume panel does, so silent does not turn on
 * Do Not Disturb.
 */
public class RingerModeTile extends TileService {

    private static final AudioAttributes VIBRATION_ATTRIBUTES = new AudioAttributes.Builder()
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
            .build();

    private AudioManager mAudioManager;
    private Vibrator mVibrator;
    private boolean mListening;

    private final BroadcastReceiver mReceiver = new BroadcastReceiver() {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateTile();
        }
    };

    @Override
    public void onCreate() {
        super.onCreate();
        mAudioManager = getSystemService(AudioManager.class);
        mVibrator = getSystemService(Vibrator.class);
    }

    @Override
    public void onStartListening() {
        super.onStartListening();
        if (!mListening) {
            registerReceiver(mReceiver,
                    new IntentFilter(AudioManager.INTERNAL_RINGER_MODE_CHANGED_ACTION),
                    Context.RECEIVER_NOT_EXPORTED);
            mListening = true;
        }
        updateTile();
    }

    @Override
    public void onStopListening() {
        if (mListening) {
            unregisterReceiver(mReceiver);
            mListening = false;
        }
        super.onStopListening();
    }

    @Override
    public void onClick() {
        boolean hasVibrator = mVibrator != null && mVibrator.hasVibrator();
        int next;
        switch (mAudioManager.getRingerModeInternal()) {
            case AudioManager.RINGER_MODE_NORMAL:
                next = AudioManager.RINGER_MODE_SILENT;
                break;
            case AudioManager.RINGER_MODE_SILENT:
                next = hasVibrator ? AudioManager.RINGER_MODE_VIBRATE
                        : AudioManager.RINGER_MODE_NORMAL;
                break;
            default:
                next = AudioManager.RINGER_MODE_NORMAL;
                break;
        }
        mAudioManager.setRingerModeInternal(next);
        if (next == AudioManager.RINGER_MODE_VIBRATE) {
            mVibrator.vibrate(VibrationEffect.get(VibrationEffect.EFFECT_DOUBLE_CLICK),
                    VIBRATION_ATTRIBUTES);
        }
        updateTile();
    }

    private void updateTile() {
        Tile tile = getQsTile();
        if (tile == null) {
            return;
        }
        int icon;
        int subtitle;
        switch (mAudioManager.getRingerModeInternal()) {
            case AudioManager.RINGER_MODE_VIBRATE:
                icon = R.drawable.ic_qs_ringer_vibrate;
                subtitle = R.string.ringer_mode_tile_vibrate;
                break;
            case AudioManager.RINGER_MODE_SILENT:
                icon = R.drawable.ic_qs_ringer_silent;
                subtitle = R.string.ringer_mode_tile_silent;
                break;
            default:
                icon = R.drawable.ic_qs_ringer_normal;
                subtitle = R.string.ringer_mode_tile_sound;
                break;
        }
        tile.setLabel(getString(R.string.ringer_mode_tile_label));
        tile.setSubtitle(getString(subtitle));
        tile.setStateDescription(getString(subtitle));
        tile.setIcon(Icon.createWithResource(this, icon));
        tile.setState(Tile.STATE_ACTIVE);
        tile.updateTile();
    }
}
