package com.example.klog;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;

public class BootReceiver extends BroadcastReceiver {
    @Override
    public void onReceive(Context c, Intent i) {
        Alarm.schedule(c);
        final Context app = c.getApplicationContext();
        new Thread(() -> Uploader.run(app)).start();
    }
}