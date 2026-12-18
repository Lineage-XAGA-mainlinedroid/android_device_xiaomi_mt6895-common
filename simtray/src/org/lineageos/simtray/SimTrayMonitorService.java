/*
 * Copyright (C) 2026 The LineageOS Project
 *
 * SPDX-License-Identifier: Apache-2.0
 */

package org.lineageos.simtray;

import android.app.Service;
import android.content.Intent;
import android.os.IBinder;
import android.os.SystemClock;
import android.telephony.TelephonyManager;
import android.util.Log;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;

public class SimTrayMonitorService extends Service {
    private static final String TAG = "SimTrayMonitor";

    /*
     * The Xiaomi simtray driver only exposes the tray detect GPIO (GPIO 42 on
     * xaga) as a sysfs attribute; it has no interrupt, uevent or poll support.
     * Poll it from userspace and ask telephony to re-run SIM card detection
     * when the physical tray state changes.
     */
    private static final String[] STATUS_PATHS = {
        "/sys/devices/platform/soc/soc:odm/soc:odm:simtray/status",
        "/sys/devices/platform/odm/odm:simtray/status",
    };

    private static final long POLL_INTERVAL_MS = 1000;
    private static final long DEBOUNCE_MS = 700;
    private static final long POWER_OFF_DELAY_MS = 500;
    private static final int MAX_SLOTS = 2;

    private volatile boolean mRunning;
    private Thread mMonitorThread;
    private TelephonyManager mTelephonyManager;

    @Override
    public void onCreate() {
        super.onCreate();
        mTelephonyManager = getSystemService(TelephonyManager.class);
        mRunning = true;
        mMonitorThread = new Thread(this::monitorLoop, "SimTrayMonitor");
        mMonitorThread.start();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        return START_STICKY;
    }

    @Override
    public void onDestroy() {
        mRunning = false;
        if (mMonitorThread != null) {
            mMonitorThread.interrupt();
        }
        super.onDestroy();
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    private static String statusPath() {
        for (String path : STATUS_PATHS) {
            if (new File(path).exists()) {
                return path;
            }
        }
        return STATUS_PATHS[0];
    }

    private int readStatus() {
        final String path = statusPath();
        try (FileInputStream in = new FileInputStream(path)) {
            final byte[] buf = new byte[16];
            final int len = in.read(buf);
            if (len <= 0) {
                return -1;
            }
            final String value = new String(buf, 0, len).trim();
            if ("0".equals(value)) {
                return 0;
            }
            if ("1".equals(value)) {
                return 1;
            }
            return -1;
        } catch (IOException e) {
            return -1;
        }
    }

    private void monitorLoop() {
        int stableStatus = -1;
        int candidateStatus = -1;
        long candidateSince = 0;
        boolean readErrorLogged = false;

        while (mRunning) {
            final int status = readStatus();
            final long now = SystemClock.elapsedRealtime();

            if (status < 0) {
                if (!readErrorLogged) {
                    Log.w(TAG, "Unable to read SIM tray status from " + statusPath());
                    readErrorLogged = true;
                }
            } else {
                readErrorLogged = false;
                if (stableStatus < 0) {
                    stableStatus = status;
                    candidateStatus = status;
                    Log.i(TAG, "Initial SIM tray status=" + status);
                } else if (status == stableStatus) {
                    candidateStatus = status;
                } else if (status != candidateStatus) {
                    candidateStatus = status;
                    candidateSince = now;
                } else if (now - candidateSince >= DEBOUNCE_MS) {
                    final int oldStatus = stableStatus;
                    stableStatus = status;
                    Log.i(TAG, "SIM tray status changed " + oldStatus + " -> " + status
                            + ", re-detecting SIM");
                    triggerSimRedetect();
                }
            }

            SystemClock.sleep(POLL_INTERVAL_MS);
        }
    }

    private void triggerSimRedetect() {
        if (mTelephonyManager == null) {
            mTelephonyManager = getSystemService(TelephonyManager.class);
        }
        if (mTelephonyManager == null) {
            Log.e(TAG, "TelephonyManager unavailable, cannot re-detect SIM");
            return;
        }

        // Power-cycle each active SIM slot so the MTK modem re-initialises the
        // card interface and reports the new SIM state to telephony.
        for (int slot = 0; slot < MAX_SLOTS; slot++) {
            try {
                mTelephonyManager.setSimPowerStateForSlot(slot,
                        TelephonyManager.CARD_POWER_DOWN);
                Log.i(TAG, "setSimPowerStateForSlot(" + slot + ", CARD_POWER_DOWN)");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to power down SIM slot " + slot, t);
            }
        }

        SystemClock.sleep(POWER_OFF_DELAY_MS);

        for (int slot = 0; slot < MAX_SLOTS; slot++) {
            try {
                mTelephonyManager.setSimPowerStateForSlot(slot,
                        TelephonyManager.CARD_POWER_UP);
                Log.i(TAG, "setSimPowerStateForSlot(" + slot + ", CARD_POWER_UP)");
            } catch (Throwable t) {
                Log.e(TAG, "Failed to power up SIM slot " + slot, t);
            }
        }
    }
}
