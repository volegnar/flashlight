package com.volegnar.flashlight;

import android.app.Service;
import android.appwidget.AppWidgetManager;
import android.content.ComponentName;
import android.content.Intent;
import android.hardware.Camera;
import android.os.IBinder;

public class FlashlightService extends Service {

    public static final String ACTION_TOGGLE = "com.volegnar.flashlight.action.TOGGLE";
    public static final String ACTION_ON = "com.volegnar.flashlight.action.ON";
    public static final String ACTION_OFF = "com.volegnar.flashlight.action.OFF";
    public static final String ACTION_STATE_CHANGED = "com.volegnar.flashlight.action.STATE_CHANGED";
    public static final String EXTRA_ON = "com.volegnar.flashlight.extra.ON";

    // Static so the activity and widget can read the state without
    // binding. Safe: the camera cannot survive process death, so if
    // the process is gone the light really is off.
    private static volatile boolean sIsOn = false;

    private Camera camera;

    public static boolean isFlashlightOn() {
        return sIsOn;
    }

    @Override
    public void onCreate() {
        super.onCreate();
    }

    @Override
    public int onStartCommand(Intent intent, int flags, int startId) {
        if (intent != null) {
            String action = intent.getAction();
            if (ACTION_ON.equals(action)) {
                turnOn();
            } else if (ACTION_OFF.equals(action)) {
                turnOff();
            } else {
                // TOGGLE (or no action)
                if (sIsOn) {
                    turnOff();
                } else {
                    turnOn();
                }
            }
        }
        return START_STICKY;
    }

    @Override
    public IBinder onBind(Intent intent) {
        return null;
    }

    @Override
    public void onDestroy() {
        turnOff();
        super.onDestroy();
    }

    private synchronized void turnOn() {
        if (sIsOn) {
            return;
        }
        try {
            camera = Camera.open();
            Camera.Parameters params = camera.getParameters();
            params.setFlashMode(Camera.Parameters.FLASH_MODE_TORCH);
            camera.setParameters(params);
            camera.startPreview();
            sIsOn = true;
        } catch (Exception e) {
            releaseCamera();
            sIsOn = false;
        }
        notifyStateChange();
        updateWidget();
    }

    private synchronized void turnOff() {
        releaseCamera();
        sIsOn = false;
        notifyStateChange();
        updateWidget();
    }

    private void releaseCamera() {
        try {
            if (camera != null) {
                camera.stopPreview();
                camera.release();
            }
        } catch (Exception e) {
            // ignore
        }
        camera = null;
    }

    private void notifyStateChange() {
        Intent changed = new Intent(ACTION_STATE_CHANGED);
        changed.setPackage(getPackageName());
        changed.putExtra(EXTRA_ON, sIsOn);
        sendBroadcast(changed);
    }

    private void updateWidget() {
        try {
            AppWidgetManager manager = AppWidgetManager.getInstance(this);
            int[] ids = manager.getAppWidgetIds(
                new ComponentName(this, FlashlightWidgetProvider.class));
            if (ids.length == 0) {
                return;
            }
            FlashlightWidgetProvider.updateAll(this, manager, ids);
        } catch (Exception e) {
            // ignore
        }
    }
}

