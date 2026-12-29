// File: app/src/main/java/com/dola/island/MainHook.java
package com.dola.island;
import android.animation.ValueAnimator;
import android.app.Application;
import android.content.Context;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.TextView;
import io.github.libxposed.api.XposedModule;
public class MainHook extends XposedModule {
    private static boolean added = false;
    private boolean expanded = false;
    @Override public void onPackageLoaded(PackageLoadedParam param) {
        if (!"com.android.systemui".equals(param.getPackageName())) return;
        try {
            hook(Application.class.getDeclaredMethod("onCreate")).intercept(chain -> {
                Object result = chain.proceed();
                Context ctx = (Context) chain.getThisObject();
                new Handler(Looper.getMainLooper()).postDelayed(() -> addIsland(ctx), 2000);
                return result;
            });
        } catch (Throwable t) { Log.e("DolaIsland", "hook failed", t); }
    }
    private int dp(Context c, int v) {
        return (int) (v * c.getResources().getDisplayMetrics().density);
    }
    private void addIsland(Context ctx) {
        if (added) return;
        try {
            WindowManager wm = (WindowManager) ctx.getSystemService(Context.WINDOW_SERVICE);
            TextView island = new TextView(ctx);
            island.setText("●  Dola");
            island.setTextColor(Color.WHITE);
            island.setTextSize(14);
            island.setGravity(Gravity.CENTER);
            GradientDrawable bg = new GradientDrawable();
            bg.setColor(Color.BLACK);
            bg.setCornerRadius(dp(ctx, 50));
            island.setBackground(bg);
            WindowManager.LayoutParams p = new WindowManager.LayoutParams(
                dp(ctx, 130), dp(ctx, 36),
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
                PixelFormat.TRANSLUCENT);
            p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
            p.y = dp(ctx, 6);
            island.setOnClickListener(v -> {
                expanded = !expanded;
                island.setText(expanded ? "🎵  Dola Island\nدوس تاني عشان تصغر" : "●  Dola");
                int fromW = p.width, toW = dp(ctx, expanded ? 300 : 130);
                int fromH = p.height, toH = dp(ctx, expanded ? 84 : 36);
                ValueAnimator a = ValueAnimator.ofFloat(0f, 1f);
                a.setDuration(350);
                a.addUpdateListener(an -> {
                    float f = (float) an.getAnimatedValue();
                    p.width = (int) (fromW + (toW - fromW) * f);
                    p.height = (int) (fromH + (toH - fromH) * f);
                    try { wm.updateViewLayout(island, p); } catch (Throwable ignored) {}
                });
                a.start();
            });
            wm.addView(island, p);
            added = true;
            Log.i("DolaIsland", "Island added");
        } catch (Throwable t) { Log.e("DolaIsland", "addIsland failed", t); }
    }
}
