// File: app/src/main/java/com/dola/island/IslandNotificationService.java
package com.dola.island;
import android.app.Notification;
import android.graphics.Color;
import android.graphics.PixelFormat;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.service.notification.NotificationListenerService;
import android.service.notification.StatusBarNotification;
import android.view.Gravity;
import android.view.WindowManager;
import android.widget.LinearLayout;
import android.widget.TextView;
public class IslandNotificationService extends NotificationListenerService {
    private WindowManager wm;
    private LinearLayout banner;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    @Override public void onCreate() {
        super.onCreate();
        wm = (WindowManager) getSystemService(WINDOW_SERVICE);
    }
    @Override public void onNotificationPosted(StatusBarNotification sbn) {
        if (sbn.getPackageName().equals(getPackageName())) return;
        Bundle extras = sbn.getNotification().extras;
        String title = extras.getString(Notification.EXTRA_TITLE, "");
        CharSequence text = extras.getCharSequence(Notification.EXTRA_TEXT, "");
        String app = title;
        try {
            app = getPackageManager().getApplicationLabel(
                getPackageManager().getApplicationInfo(sbn.getPackageName(), 0)).toString();
        } catch (Exception ignored) {}
        String msg = (title.isEmpty() ? app : title)
            + (text.length() > 0 ? "\n" + text : "");
        handler.post(() -> showBanner(msg, sbn));
    }
    private void showBanner(String msg, StatusBarNotification sbn) {
        hideBanner();
        banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(dp(20), dp(14), dp(20), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.BLACK);
        g.setCornerRadius(dp(32));
        banner.setBackground(g);
        TextView tv = new TextView(this);
        tv.setText(msg);
        tv.setTextColor(Color.WHITE);
        tv.setTextSize(15);
        tv.setMaxLines(3);
        banner.addView(tv);
        banner.setOnClickListener(v -> {
            try {
                if (sbn.getNotification().contentIntent != null)
                    sbn.getNotification().contentIntent.send();
            } catch (Exception ignored) {}
            hideBanner();
        });
        WindowManager.LayoutParams p = new WindowManager.LayoutParams(
            dp(320), WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
            PixelFormat.TRANSLUCENT);
        p.gravity = Gravity.TOP | Gravity.CENTER_HORIZONTAL;
        p.y = dp(10);
        try { wm.addView(banner, p); } catch (Exception ignored) {}
        banner.setScaleX(0.6f);
        banner.setScaleY(0.6f);
        banner.setAlpha(0f);
        banner.animate().scaleX(1f).scaleY(1f).alpha(1f).setDuration(320).start();
        handler.postDelayed(this::hideBanner, 4500);
    }
    private void hideBanner() {
        if (banner != null) {
            try { wm.removeView(banner); } catch (Exception ignored) {}
            banner = null;
        }
    }
}
