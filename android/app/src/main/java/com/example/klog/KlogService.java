package com.example.klog;

import android.accessibilityservice.AccessibilityService;
import android.view.accessibility.AccessibilityEvent;
import android.view.accessibility.AccessibilityNodeInfo;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class KlogService extends AccessibilityService {

    private String lastKey = "";
    private final SimpleDateFormat ts = new SimpleDateFormat("HH:mm:ss", Locale.US);

    @Override
    protected void onServiceConnected() { Alarm.schedule(this); }

    @Override
    public void onAccessibilityEvent(AccessibilityEvent e) {
        if (!Prefs.capture(this)) return;
        if (e.getEventType() != AccessibilityEvent.TYPE_VIEW_TEXT_CHANGED) return;

        String pkg = e.getPackageName() == null ? "?" : e.getPackageName().toString();
        if (Prefs.blocked(this, pkg)) return;

        AccessibilityNodeInfo src = e.getSource();
        if (src != null && isPassword(src)) return;

        CharSequence text = (e.getText() != null && e.getText().size() > 0) ? e.getText().get(0) : null;
        if (text == null) return;

        String t = text.toString().trim();
        String key = pkg + "|" + t;
        if (t.isEmpty() || t.equals(lastKey)) return;
        lastKey = key;

        String cls = e.getClassName() == null ? "field" : e.getClassName().toString();
        cls = cls.substring(cls.lastIndexOf('.') + 1);

        LogStore.append(this, ts.format(new Date()) + " | " + pkg + " | " + cls + " | " + t);
    }

    private boolean isPassword(AccessibilityNodeInfo n) {
        for (int d = 0; n != null && d < 5; d++) {
            if (n.isPassword()) return true;
            int cls = n.getInputType() & 0x0000000f;
            if (cls == 0x00000080 || cls == 0x00000090 || cls == 0x000000e0) return true;
            n = n.getParent();
        }
        return false;
    }

    @Override
    public void onInterrupt() { }
}