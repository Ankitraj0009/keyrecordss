package com.example.klog;

import android.content.ComponentName;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.os.Bundle;
import android.provider.Settings;
import android.widget.*;
import androidx.appcompat.app.AppCompatActivity;
import java.io.FileReader;

public class MainActivity extends AppCompatActivity {

    private EditText token, chat, interval, block;
    private CheckBox consent;
    private TextView status, logs;

    @Override
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        setContentView(R.layout.activity_main);

        token    = findViewById(R.id.token);
        chat     = findViewById(R.id.chat);
        interval = findViewById(R.id.interval);
        block    = findViewById(R.id.block);
        consent  = findViewById(R.id.consent);
        status   = findViewById(R.id.status);
        logs     = findViewById(R.id.logs);

        token.setText(Prefs.token(this));
        chat.setText(Prefs.chat(this));
        interval.setText(String.valueOf(Prefs.interval(this)));
        block.setText(Prefs.block(this));
        consent.setChecked(Prefs.consent(this));

        findViewById(R.id.save).setOnClickListener(v -> {
            Prefs.setConsent(this, consent.isChecked());
            int min = 30;
            try { min = Integer.parseInt(interval.getText().toString()); } catch (Exception ignored) { }
            Prefs.save(this, token.getText().toString(), chat.getText().toString(), min,
                       block.getText().toString());
            Alarm.schedule(this);
            toast("Saved");
            refresh();
        });

        findViewById(R.id.test).setOnClickListener(v -> new Thread(() -> {
            Uploader.run(getApplicationContext());
            runOnUiThread(() -> toast("Test bheja (agar file thi)"));
        }).start());

        findViewById(R.id.access).setOnClickListener(v ->
                startActivity(new Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS)));

        findViewById(R.id.hide).setOnClickListener(v -> toggleIcon(false));
        findViewById(R.id.show).setOnClickListener(v -> toggleIcon(true));
        findViewById(R.id.reload).setOnClickListener(v -> refresh());

        refresh();
    }

    private void toggleIcon(boolean visible) {
        getPackageManager().setComponentEnabledSetting(
                new ComponentName(this, "com.example.klog.Launcher"),
                visible ? PackageManager.COMPONENT_ENABLED_STATE_ENABLED
                        : PackageManager.COMPONENT_ENABLED_STATE_DISABLED,
                PackageManager.DONT_KILL_APP);
        toast(visible ? "Icon dikh raha hai" : "Icon hide ho gaya");
    }

    private void refresh() {
        status.setText("Accessibility: " + (isBound() ? "ON" : "OFF")
                + "  |  Consent: " + (Prefs.consent(this) ? "yes" : "no")
                + "  |  Bot: " + (Prefs.token(this).isEmpty() ? "not set" : "set"));
        try (FileReader r = new FileReader(LogStore.today(this))) {
            char[] buf = new char[20000];
            int n = r.read(buf);
            logs.setText(n > 0 ? new String(buf, 0, n) : "(aaj koi log nahi)");
        } catch (Exception e) {
            logs.setText("(aaj koi log nahi)");
        }
    }

    private boolean isBound() {
        String s = Settings.Secure.getString(getContentResolver(),
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
        return s != null && s.contains(getPackageName() + "/" + KlogService.class.getName());
    }

    private void toast(String m) { Toast.makeText(this, m, Toast.LENGTH_SHORT).show(); }
}