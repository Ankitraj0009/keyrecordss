package com.example.klog;

import android.content.Context;
import java.io.File;
import java.io.FileWriter;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.Date;
import java.util.Locale;

public final class LogStore {
    public static File dir(Context c) {
        File d = c.getExternalFilesDir(null);
        if (d == null) d = c.getFilesDir();
        if (!d.exists()) d.mkdirs();
        return d;
    }
    public static File today(Context c) {
        String n = new SimpleDateFormat("yyyyMMdd", Locale.US).format(new Date());
        return new File(dir(c), "keylog_" + n + ".txt");
    }
    public static synchronized void append(Context c, String line) {
        try (FileWriter w = new FileWriter(today(c), true)) { w.write(line + "\n"); }
        catch (Exception ignored) { }
    }
    public static File[] pending(Context c) {
        File[] f = dir(c).listFiles((d, n) -> n.startsWith("keylog_"));
        if (f == null) return new File[0];
        Arrays.sort(f);
        return f;
    }
}