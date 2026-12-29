// File: app/src/main/java/com/dola/island/MainHook.java
package com.dola.island;
import android.animation.ValueAnimator;
import android.app.Application;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioManager;
import android.os.BatteryManager;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;
import io.github.libxposed.api.XposedModule;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
public class MainHook extends XposedModule {
    private static boolean added = false;
    private TextView island;
    private WindowManager wm;
    private WindowManager.LayoutParams p;
    private Context ctx;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private boolean manual = false;
    private boolean chargingShow = false;
    @Override public void onPackageLoaded(PackageLoadedParam param) {
        if (!"com.android.systemui".equals(param.getPackageName())) return;
        try {
            hook(Application.class.getDeclaredMethod("onCreate")).intercept(chain -> {
                Object result = chain.proceed();
                Context c = (Context) chain.getThisObject();
                handler.postDelayed(() -> addIsland(c), 2000);
                return result;
            });
        } catch (Throwable t) { Log.e("DolaIsland", "hook failed", t); }
    }
    private int dp(int v) {
        return (int) (v * ctx.getResources().getDisplayMetrics().density);
    }
    private void resize(int w, int h) {
        int fromW = p.width, fromH = p.height;
        ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
        a.setDuration(350);
        a.addUpdateListener(an -> {
            float f = (float) an.getAnimatedValue();
            p.width = (int) (fromW + (dp(w) - fromW) * f);
            p.height = (int) (fromH + (dp(h) - fromH) * f);
            try { wm.updateViewLayout(island, p); } catch (Throwable ignored) {}
        });
        a.start();
    }
    private String clock() {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }
    private void showSmall() {
        if (chargingShow || manual) return;
        AudioManager am = (AudioManager) ctx.getSystemService(Context.AUDIO_SERVICE);
        if (am != null && am.isMusicActive()) {
            island.setText("Music  " + clock());
            resize(210, 40);
        } else {
            island.setText("Dola  " + clock());
            resize(124, 32);
        }
    }
    private void addIsland(Context c) {
        if (added) return;
        try {
            ctx = c;
            wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            island = new TextView(ctx);
            island.setText("Dola  " + clock());
            island.setTextColor(Color.WHITE);
            island.setTextSize(14);
            island.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.BLACK);
            bg.setCornerRadius(dp(50));
            island.setBackground(bg);
            p = new WindowManager.LayoutParams(
                dp(124), dp(32),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            p.y = 0;
            island.setOnClickListener(v -> {
                manual = !manual;
                if (manual) {
                    island.setText("Dola Island\n" + clock());
                    resize(240, 64); handler.postDelayed(() -> { manual = false; showSmall(); }, 3000);
                } else {
                    showSmall();
                }
            });
            island.setOnLongClickListener(v -> { island.setVisibility(android.view.View.GONE); handler.postDelayed(() -> island.setVisibility(android.view.View.VISIBLE), 30000); return true; }); wm.addView(island, p);
            added = true;
            handler.postDelayed(new Runnable() {
                @Override public void run() {
                    showSmall();
                    handler.postDelayed(this, 2000);
                }
            }, 2000);
            BroadcastReceiver receiver = new BroadcastReceiver() {
                @Override public void onReceive(Context context, Intent intent) {
                    try {
                        Intent battery = context.registerReceiver(null,
                            new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
                        int level = battery.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
                        int scale = battery.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
                        int percent = level * 100 / scale;
                        chargingShow = true;
                        manual = false;
                        island.setText("Charging\n" + percent + "%");
                        resize(240, 64); handler.postDelayed(() -> { manual = false; showSmall(); }, 3000);
                        handler.postDelayed(() -> {
                            chargingShow = false;
                            showSmall();
                        }, 3500);
                    } catch (Throwable t) { Log.e("DolaIsland", "battery failed", t); }
                }
            };
            ctx.registerReceiver(receiver, new IntentFilter(Intent.ACTION_POWER_CONNECTED));
            Log.i("DolaIsland", "Island added v2");
        } catch (Throwable t) { Log.e("DolaIsland", "addIsland failed", t); }
    }
}
