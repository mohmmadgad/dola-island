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
    private Button tile(String text, View.OnClickListener click) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(15);
        b.setAllCaps(false);
        b.setBackground(rounded(Color.argb(110, 40, 40, 50), 28));
        b.setOnClickListener(click);
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(72), 1f);
        p.setMargins(dp(6), dp(6), dp(6), dp(6));
        b.setLayoutParams(p);
        return b;
    }
    private LinearLayout row() {
        LinearLayout r = new LinearLayout(this);
        r.setOrientation(LinearLayout.HORIZONTAL);
        return r;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(54), dp(18), dp(18));
        root.setBackgroundColor(Color.argb(190, 15, 15, 22)); root.setOnClickListener(v -> finish());
        TextView title = new TextView(this);
        title.setText("Control Center");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        LinearLayout r1 = row();
        r1.addView(tile("Wi-Fi\nON", v -> startActivity(new Intent(Settings.Panel.ACTION_WIFI))));
        r1.addView(tile("Bluetooth", v -> startActivity(new Intent(Settings.ACTION_BLUETOOTH_SETTINGS))));
        root.addView(r1);
        LinearLayout r2 = row();
        r2.addView(tile("Airplane", v -> startActivity(new Intent(Settings.ACTION_AIRPLANE_MODE_SETTINGS))));
        r2.addView(tile("Flashlight", v -> toggleTorch()));
        root.addView(r2);
        LinearLayout r3 = row();
        r3.addView(tile("Camera", v -> {
            Intent i = getPackageManager().getLaunchIntentForPackage("com.oplus.camera");
            if (i == null) i = new Intent(android.provider.MediaStore.ACTION_IMAGE_CAPTURE);
            startActivity(i);
        }));
        r3.addView(tile("Music Play/Pause", v -> {
            AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
            am.dispatchMediaKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_DOWN, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
            am.dispatchMediaKeyEvent(new android.view.KeyEvent(
                android.view.KeyEvent.ACTION_UP, android.view.KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE));
        }));
        root.addView(r3);
        addSliders(root);
        setContentView(root);
    }
    private void addSliders(LinearLayout root) {
        TextView brightLabel = new TextView(this);
        brightLabel.setText("Brightness");
        brightLabel.setTextColor(Color.WHITE);
        root.addView(brightLabel);
        SeekBar bright = new SeekBar(this);
        bright.setMax(100); bright.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.WHITE)); bright.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.WHITE));
        bright.setProgress(70);
        bright.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                WindowManager.LayoutParams p = getWindow().getAttributes();
                p.screenBrightness = Math.max(0.05f, progress / 100f);
                getWindow().setAttributes(p);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(bright);
        TextView volLabel = new TextView(this);
        volLabel.setText("Volume");
        volLabel.setTextColor(Color.WHITE);
        root.addView(volLabel);
        AudioManager am = (AudioManager) getSystemService(Context.AUDIO_SERVICE);
        SeekBar vol = new SeekBar(this);
        vol.setProgressTintList(android.content.res.ColorStateList.valueOf(Color.WHITE)); vol.setThumbTintList(android.content.res.ColorStateList.valueOf(Color.WHITE)); vol.setMax(am.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        vol.setProgress(am.getStreamVolume(AudioManager.STREAM_MUSIC));
        vol.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            public void onProgressChanged(SeekBar s, int progress, boolean fromUser) {
                am.setStreamVolume(AudioManager.STREAM_MUSIC, progress, 0);
            }
            public void onStartTrackingTouch(SeekBar s) {}
            public void onStopTrackingTouch(SeekBar s) {}
        });
        root.addView(vol);
    }
    private void toggleTorch() {
        try {
            CameraManager cm = (CameraManager) getSystemService(Context.CAMERA_SERVICE);
            String id = cm.getCameraIdList()[0];
            torchOn = !torchOn;
            cm.setTorchMode(id, torchOn);
        } catch (Throwable ignored) {}
    }
}
