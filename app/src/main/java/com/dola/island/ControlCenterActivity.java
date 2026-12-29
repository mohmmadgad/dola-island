// File: app/src/main/java/com/dola/island/ControlCenterActivity.java
package com.dola.island;
import android.app.Activity;
import android.content.Context;
import android.content.Intent;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.hardware.camera2.CameraManager;
import android.media.AudioManager;
import android.os.Bundle;
import android.provider.Settings;
import android.view.Gravity;
import android.view.View;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.SeekBar;
import android.widget.TextView;
public class ControlCenterActivity extends Activity {
    private boolean torchOn = false;
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }
    private Button tile(String text, int color, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(13); b.setMinWidth(0); b.setMinimumWidth(0); b.setPadding(dp(2), dp(2), dp(2), dp(2));
        b.setAllCaps(false);
        b.setBackgroundTintList(null);
        b.setBackground(rounded(color, 26));
        b.setOnClickListener(click);
        return b;
    }
    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }
    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(10), dp(10), dp(10), dp(10));
        c.setBackground(rounded(Color.argb(160, 60, 60, 80), 30));
        return c;
    }
    private LinearLayout.LayoutParams weight(int h) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, h, 1f);
        p.setMargins(dp(5), dp(5), dp(5), dp(5));
        return p;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(48), dp(16), dp(16));
        root.setBackgroundColor(Color.argb(235, 25, 28, 45)); root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        LinearLayout top = row();
        LinearLayout connect = card();
        LinearLayout cr1 = row();
        cr1.addView(tile("Plane", Color.argb(255, 255, 149, 0),
            v -> startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))), weight(dp(62)));
        cr1.addView(tile("Data", Color.argb(255, 52, 199, 89),
            v -> startActivity(new Intent(Settings.ACTION_DATA_ROAMING_SETTINGS))), weight(dp(62)));
        connect.addView(cr1);
        LinearLayout cr2 = row();
        cr2.addView(tile("WiFi", Color.argb(255, 0, 122, 255),
            v -> startActivity(new Intent(Settings.Panel.ACTION_WIFI))), weight(dp(62)));
        cr2.addView(tile("BT", Color.argb(255, 0, 122, 255),
            v -> startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))), weight(dp(62)));
        connect.addView(cr2);
        top.addView(connect, weight(-2));
        LinearLayout music = card();
        TextView song = new TextView(this);
        song.setText("Music\nDola Island");
        song.setTextColor(Color.WHITE);
        song.setTextSize(15);
        song.setGravity(Gravity.CENTER);
        music.addView(song);
        LinearLayout mr = row();
        mr.addView(tile("<<", Color.argb(90, 255, 255, 255), v -> mediaKey(88)), weight(dp(54)));
        mr.addView(tile("Play", Color.argb(90, 255, 255, 255), v -> mediaKey(85)), weight(dp(54)));
        mr.addView(tile(">>", Color.argb(90, 255, 255, 255), v -> mediaKey(87)), weight(dp(54)));
        music.addView(mr);
        top.addView(music, weight(-2));
        root.addView(top);
        addMiddle(root);
        addBottom(root);
        setContentView(root);
    }
    private void mediaKey(int code) {
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        am.dispatchMediaKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_DOWN, code));
        am.dispatchMediaKeyEvent(new android.view.KeyEvent(android.view.KeyEvent.ACTION_UP, code));
    }
    private View verticalSlider(String label, int max, int progress,
            SeekBar.OnSeekBarChangeListener listener) {
        LinearLayout box = card();
        box.setGravity(Gravity.CENTER);
        TextView t = new TextView(this);
        t.setText(label);
        t.setTextColor(Color.WHITE);
        t.setGravity(Gravity.CENTER);
        box.addView(t);
        FrameLayout frame = new FrameLayout(this);
        SeekBar s = new SeekBar(this);
        s.setMax(max);
        s.setProgress(progress);
        s.setSplitTrack(false);
        s.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        s.setProgressBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.argb(80, 255, 255, 255)));
        s.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        s.setRotation(270);
        s.setOnSeekBarChangeListener(listener);
        frame.addView(s, new FrameLayout.LayoutParams(dp(150), dp(48), Gravity.CENTER));
        box.addView(frame, new LinearLayout.LayoutParams(-1, dp(160)));
        return box;
    }
    private void addMiddle(LinearLayout root) {
        LinearLayout mid = row();
        mid.addView(verticalSlider("Brightness", 100, 70, new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int p, boolean u) {
                WindowManager.LayoutParams lp = getWindow().getAttributes();
                lp.screenBrightness = Math.max(0.05f, p / 100f);
                getWindow().setAttributes(lp);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        }), weight(-2));
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        mid.addView(verticalSlider("Volume",
            am.getStreamMaxVolume(AudioManager.STREAM_MUSIC),
            am.getStreamVolume(AudioManager.STREAM_MUSIC),
            new SeekBar.OnSeekBarChangeListener() {
                public void onProgressChanged(SeekBar s, int p, boolean u) {
                    am.setStreamVolume(AudioManager.STREAM_MUSIC, p, 0);
                }
                public void onStartTrackingTouch(SeekBar s) {}
                public void onStopTrackingTouch(SeekBar s) {}
            }), weight(-2));
        LinearLayout side = new LinearLayout(this);
        side.setOrientation(LinearLayout.VERTICAL);
        side.addView(tile("Screen\nMirroring", Color.argb(160, 60, 60, 80),
            v -> startActivity(new Intent(Settings.ACTION_CAST_SETTINGS))), weight(dp(84)));
        LinearLayout sr = row();
        sr.addView(tile("Torch", Color.argb(160, 60, 60, 80), v -> toggleTorch()), weight(dp(72)));
        sr.addView(tile("Cam", Color.argb(160, 60, 60, 80), v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.oplus.camera");
            if (i == null) i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivity(i);
        }), weight(dp(72)));
        side.addView(sr);
        mid.addView(side, weight(-2));
        root.addView(mid);
    }
    private void addBottom(LinearLayout root) {
        LinearLayout r = row();
        r.addView(tile("Focus", Color.argb(160, 60, 60, 80),
            v -> startActivity(new Intent(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS))), weight(dp(64)));
        r.addView(tile("Timer", Color.argb(160, 60, 60, 80), v -> {
            Intent i = new Intent(android.provider.AlarmClock.ACTION_SET_TIMER);
            i.putExtra(android.provider.AlarmClock.EXTRA_LENGTH, 300);
            try { startActivity(i); } catch (Throwable ignored) {}
        }), weight(dp(64)));
        r.addView(tile("Calc", Color.argb(160, 60, 60, 80), v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.coloros.calculator");
            if (i != null) startActivity(i);
        }), weight(dp(64)));
        root.addView(r);
    }
    private void toggleTorch() {
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            torchOn = !torchOn;
            cm.setTorchMode(cm.getCameraIdList()[0], torchOn);
        } catch (Throwable ignored) {}
    }
}
