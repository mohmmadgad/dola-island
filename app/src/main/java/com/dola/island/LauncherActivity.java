// File: app/src/main/java/com/dola/island/LauncherActivity.java
package com.dola.island;
import android.app.Activity;
import android.widget.FrameLayout;
import android.appwidget.AppWidgetHost;
import android.appwidget.AppWidgetManager;
import android.appwidget.AppWidgetHostView;
import android.appwidget.AppWidgetProviderInfo;
import android.content.ComponentName;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
public class LauncherActivity extends Activity {
    private AppWidgetHost widgetHost;
    private AppWidgetManager widgetManager;
    private FrameLayout widgetBox;
    private int pendingWidgetId = -1;
    private LinearLayout pages;
    private LinearLayout dots;
    private SnapHorizontalScrollView pager;
    private List<ResolveInfo> allApps = new ArrayList<>();
    private int pageCount = 1;
    private int currentPage = -1;
    private class SnapHorizontalScrollView extends HorizontalScrollView {
        private final int touchSlop;
        private final int minFlingVelocity;
        private final int maxFlingVelocity;
        private final int flingThreshold;
        private VelocityTracker velocityTracker;
        private float interceptDownX, interceptDownY;
        private int dragStartScrollX;
        private boolean isHorizontalIntercept;
        SnapHorizontalScrollView(Context context) {
            super(context);
            setHorizontalScrollBarEnabled(false);
            setOverScrollMode(View.OVER_SCROLL_NEVER);
            ViewConfiguration vc = ViewConfiguration.get(context);
            touchSlop = vc.getScaledTouchSlop();
            minFlingVelocity = vc.getScaledMinimumFlingVelocity();
            maxFlingVelocity = vc.getScaledMaximumFlingVelocity();
            flingThreshold = Math.min(maxFlingVelocity,
                Math.max(minFlingVelocity, (int) (350 * context.getResources().getDisplayMetrics().density)));
        }
        private int getPageWidth() {
            int w = getWidth();
            return w > 0 ? w : getResources().getDisplayMetrics().widthPixels;
        }
        private void ensureVelocityTracker() {
            if (velocityTracker == null) velocityTracker = VelocityTracker.obtain();
        }
        private void recycleVelocityTracker() {
            if (velocityTracker != null) {
                velocityTracker.recycle();
                velocityTracker = null;
            }
        }
        @Override public void fling(int velocityX) {
            // Suppress free-scroll fling so page snapping stays in control.
        }
        @Override protected void onScrollChanged(int l, int t, int oldl, int oldt) {
            super.onScrollChanged(l, t, oldl, oldt);
            int pw = getPageWidth();
            if (pw > 0 && pageCount > 0) {
                int p = Math.max(0, Math.min(Math.round((float) l / pw), pageCount - 1));
                updateDots(p);
            }
        }
        @Override public boolean onInterceptTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            if (action == MotionEvent.ACTION_DOWN) {
                interceptDownX = e.getX();
                interceptDownY = e.getY();
                dragStartScrollX = getScrollX();
                isHorizontalIntercept = false;
                recycleVelocityTracker();
                ensureVelocityTracker();
                velocityTracker.addMovement(e);
                return super.onInterceptTouchEvent(e);
            }
            if (action == MotionEvent.ACTION_MOVE) {
                if (velocityTracker != null) velocityTracker.addMovement(e);
                float dx = Math.abs(e.getX() - interceptDownX);
                float dy = Math.abs(e.getY() - interceptDownY);
                if (!isHorizontalIntercept && dy > touchSlop && dy > dx) {
                    return false;
                }
                boolean intercepted = super.onInterceptTouchEvent(e);
                if (intercepted) isHorizontalIntercept = true;
                return intercepted;
            }
            boolean intercepted = super.onInterceptTouchEvent(e);
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                isHorizontalIntercept = false;
                recycleVelocityTracker();
            }
            return intercepted;
        }
        @Override public boolean onTouchEvent(MotionEvent e) {
            int action = e.getActionMasked();
            ensureVelocityTracker();
            velocityTracker.addMovement(e);
            if (action == MotionEvent.ACTION_DOWN) {
                dragStartScrollX = getScrollX();
            }
            if (action == MotionEvent.ACTION_UP || action == MotionEvent.ACTION_CANCEL) {
                velocityTracker.computeCurrentVelocity(1000, maxFlingVelocity);
                float vx = velocityTracker.getXVelocity();
                recycleVelocityTracker();
                isHorizontalIntercept = false;
                boolean handled = super.onTouchEvent(e);
                snapAfterGesture(vx);
                return handled;
            }
            return super.onTouchEvent(e);
        }
        private void snapAfterGesture(float velocityX) {
            int pw = getPageWidth();
            if (pw <= 0 || pageCount <= 0) return;
            int scrollX = getScrollX();
            int basePage = Math.max(0, Math.min(scrollX / pw, pageCount - 1));
            int deltaFromStart = scrollX - dragStartScrollX;
            int target;
            if (Math.abs(velocityX) >= flingThreshold) {
                if (velocityX < 0 && deltaFromStart > 0) {
                    target = basePage + 1;
                } else if (velocityX > 0 && deltaFromStart < 0) {
                    target = basePage;
                } else {
                    target = Math.round((float) scrollX / pw);
                }
            } else {
                target = Math.round((float) scrollX / pw);
            }
            snapToPage(target, true);
        }
        void snapToPage(int page, boolean smooth) {
            int pw = getPageWidth();
            if (pw <= 0 || pageCount <= 0) return;
            int target = Math.max(0, Math.min(page, pageCount - 1));
            int targetX = target * pw;
            if (getScrollX() != targetX) {
                if (smooth) smoothScrollTo(targetX, 0);
                else scrollTo(targetX, 0);
            }
            updateDots(target);
        }
    }
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    private GradientDrawable rounded(int color, int radius) {
        GradientDrawable g = new GradientDrawable();
        g.setColor(color);
        g.setCornerRadius(dp(radius));
        return g;
    }
    private int batteryPercent() {
        Intent i = registerReceiver(null, new IntentFilter(Intent.ACTION_BATTERY_CHANGED));
        if (i == null) return 0;
        return i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0) * 100
            / i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL); root.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        root.setPadding(0, dp(44), 0, dp(10));
        TextView date = new TextView(this);
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(new Date()));
        date.setTextColor(Color.WHITE);
        date.setTextSize(16);
        date.setGravity(Gravity.CENTER);
        date.setShadowLayer(6, 0, 2, Color.BLACK);
        date.setVisibility(View.GONE); root.addView(date);
        TextView clock = new TextView(this);
        clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(58);
        clock.setGravity(Gravity.CENTER);
        clock.setShadowLayer(8, 0, 2, Color.BLACK);
        clock.setVisibility(View.GONE); root.addView(clock); clock.setOnLongClickListener(v -> { int m = (getSharedPreferences("dola", MODE_PRIVATE).getInt("vitra", 1) + 1) % 4; getSharedPreferences("dola", MODE_PRIVATE).edit().putInt("vitra", m).apply(); recreate(); return true; });
        TextView widget = new TextView(this);
        widget.setText("Battery  " + batteryPercent() + "%    Dola Island");
        widget.setTextColor(Color.WHITE);
        widget.setTextSize(14);
        widget.setGravity(Gravity.CENTER);
        widget.setPadding(dp(14), dp(10), dp(14), dp(10));
        widget.setBackground(rounded(Color.argb(90, 0, 0, 0), 24));
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.setMargins(dp(18), dp(6), dp(18), dp(10));
        widget.setVisibility(View.GONE); root.addView(widget, wp); widget.setOnClickListener(v -> startActivity(new Intent(this, ControlCenterActivity.class)));
        pager = new SnapHorizontalScrollView(this);
        pages = new LinearLayout(this);
        pages.setOrientation(LinearLayout.HORIZONTAL); pages.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
        pager.addView(pages);
        root.addView(pager, new LinearLayout.LayoutParams(-1, 0, 1f));
        dots = new LinearLayout(this);
        dots.setOrientation(LinearLayout.HORIZONTAL);
        dots.setGravity(Gravity.CENTER);
        dots.setPadding(0, dp(6), 0, dp(6));
        root.addView(dots); dots.setOnClickListener(v -> startActivity(new Intent(this, SpotlightActivity.class))); dots.setOnLongClickListener(v -> { startActivity(new Intent(this, ControlCenterActivity.class)); return true; });
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(10), dp(8), dp(10));
        dock.setBackground(rounded(Color.argb(110, 255, 255, 255), 34));
        LinearLayout.LayoutParams dockP = new LinearLayout.LayoutParams(-1, -2);
        dockP.setMargins(dp(14), dp(4), dp(14), dp(16));
        root.addView(dock, dockP);
        setContentView(root);
        root.setOnLongClickListener(v -> { pickWidget(); return true; }); pager.setOnLongClickListener(v -> { pickWidget(); return true; }); pages.setOnLongClickListener(v -> { pickWidget(); return true; }); widgetManager = AppWidgetManager.getInstance(this); widgetHost = new AppWidgetHost(this, 1024); widgetHost.startListening(); widgetBox = new FrameLayout(this); LinearLayout.LayoutParams widgetParams = new LinearLayout.LayoutParams(-1, dp(190)); widgetParams.setMargins(dp(14), dp(6), dp(14), 0); widgetBox.setVisibility(View.GONE); root.addView(widgetBox, 0, widgetParams); int savedWidget = getSharedPreferences("dola", MODE_PRIVATE).getInt("hostWidget", -1); if (savedWidget != -1) showWidget(savedWidget); loadApps(dock);
    }
    private void updateDots(int current) {
        if (dots.getChildCount() != pageCount) {
            dots.removeAllViews();
            for (int i = 0; i < pageCount; i++) {
                TextView d = new TextView(this);
                d.setTextColor(Color.WHITE);
                d.setTextSize(10);
                d.setPadding(dp(3), 0, dp(3), 0);
                dots.addView(d);
            }
            currentPage = -1;
        }
        if (current == currentPage) return;
        currentPage = current;
        for (int i = 0; i < pageCount; i++) {
            TextView d = (TextView) dots.getChildAt(i);
            boolean active = i == current;
            d.setText(active ? "●" : "○");
            d.setAlpha(active ? 1f : 0.6f);
        }
    }
    private String appKey(ResolveInfo app) {
        return app.activityInfo.packageName + "/" + app.activityInfo.name;
    }
    private void loadApps(LinearLayout dock) {
        PackageManager pm = getPackageManager();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        allApps = pm.queryIntentActivities(intent, 0);
        Map<String, CharSequence> labelCache = new HashMap<>(allApps.size());
        Map<String, Drawable> iconCache = new HashMap<>(allApps.size());
        for (ResolveInfo app : allApps) {
            labelCache.put(appKey(app), app.loadLabel(pm));
        }
        allApps.sort((a, b) -> String.valueOf(labelCache.get(appKey(a)))
            .compareToIgnoreCase(String.valueOf(labelCache.get(appKey(b)))));
        int screenW = getResources().getDisplayMetrics().widthPixels;
        int perPage = 24;
        int homePages = (int) Math.ceil(allApps.size() / (double) perPage);
        pageCount = homePages + 2;
        pages.addView(makeSpecialPage(), new LinearLayout.LayoutParams(screenW, -1)); for (int pg = 0; pg < homePages; pg++) {
            LinearLayout page = new LinearLayout(this);
            page.setOrientation(LinearLayout.VERTICAL);
            page.setPadding(dp(14), dp(4), dp(14), 0); page.setOnLongClickListener(v -> { pickWidget(); return true; });
            for (int row = 0; row < 6; row++) {
                LinearLayout r = new LinearLayout(this);
                r.setOrientation(LinearLayout.HORIZONTAL); r.setOnLongClickListener(v -> { pickWidget(); return true; });
                for (int col = 0; col < 4; col++) {
                    int idx = pg * perPage + row * 4 + col;
                    if (idx < allApps.size()) r.addView(makeIcon(allApps.get(idx), true, pm, labelCache, iconCache));
                    else r.addView(emptyCell());
                }
                page.addView(r, new LinearLayout.LayoutParams(-1, 0, 1f));
            }
            pages.addView(page, new LinearLayout.LayoutParams(screenW, -1));
        }
        LinearLayout library = new LinearLayout(this);
        library.setOrientation(LinearLayout.VERTICAL);
        library.setPadding(dp(14), dp(4), dp(14), 0); library.setOnLongClickListener(v -> { pickWidget(); return true; });
        TextView title = new TextView(this);
        title.setText("App Library");
        title.setTextColor(Color.WHITE);
        title.setTextSize(24);
        title.setShadowLayer(6, 0, 2, Color.BLACK);
        library.addView(title);
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        LinearLayout list = new LinearLayout(this);
        list.setOrientation(LinearLayout.VERTICAL);
        for (int i = 0; i < allApps.size(); i += 4) {
            LinearLayout r = new LinearLayout(this);
            r.setOrientation(LinearLayout.HORIZONTAL); r.setOnLongClickListener(v -> { pickWidget(); return true; });
            for (int col = 0; col < 4; col++) {
                if (i + col < allApps.size()) r.addView(makeIcon(allApps.get(i + col), true, pm, labelCache, iconCache));
                else r.addView(emptyCell());
            }
            list.addView(r);
        }
        scroll.addView(list);
        library.addView(scroll);
        pages.addView(library, new LinearLayout.LayoutParams(screenW, -1));
        updateDots(0);
        String[] wanted = {"com.android.dialer", "com.google.android.dialer",
            "com.android.mms", "com.google.android.apps.messaging",
            "com.android.camera", "com.oplus.camera",
            "com.android.chrome", "com.heytap.browser"};
        int added = 0;
        for (String pkg : wanted) {
            if (added >= 4) break;
            for (ResolveInfo app : allApps) {
                if (app.activityInfo.packageName.equals(pkg)) {
                    dock.addView(makeIcon(app, false, pm, labelCache, iconCache));
                    added++;
                    break;
                }
            }
        }
        for (int i = 0; added < 4 && i < allApps.size(); i++, added++) {
            dock.addView(makeIcon(allApps.get(i), false, pm, labelCache, iconCache));
        }
    }
    private View emptyCell() {
        View v = new View(this);
        v.setLayoutParams(new LinearLayout.LayoutParams(0, dp(84), 1f)); v.setOnLongClickListener(x -> { pickWidget(); return true; });
        return v;
    }
    private View makeIcon(ResolveInfo app, boolean withLabel, PackageManager pm,
            Map<String, CharSequence> labelCache, Map<String, Drawable> iconCache) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(2), dp(6), dp(2), dp(6));
        box.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1f));
        ImageView icon = new ImageView(this);
        String key = appKey(app);
        Drawable cached = iconCache.get(key);
        if (cached == null) {
            cached = app.loadIcon(pm);
            iconCache.put(key, cached);
        }
        Drawable.ConstantState cs = cached != null ? cached.getConstantState() : null;
        icon.setImageDrawable(cs != null ? cs.newDrawable(getResources()) : cached);
        int iconSize = dp(60); box.addView(icon, new LinearLayout.LayoutParams(iconSize, iconSize));
        if (withLabel) {
            TextView label = new TextView(this);
            label.setText(labelCache.get(key));
            label.setTextColor(Color.WHITE);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            label.setShadowLayer(2, 0, 1, Color.argb(180, 0, 0, 0));
            box.addView(label, new LinearLayout.LayoutParams(-1, -2));
        }
        box.setOnClickListener(v -> {
            Intent launch = getPackageManager()
                .getLaunchIntentForPackage(app.activityInfo.packageName);
            if (launch != null) { startActivity(launch); overridePendingTransition(R.anim.app_open, R.anim.app_close); }
        });
        box.setOnLongClickListener(v -> { java.util.Set<String> set = new java.util.HashSet<>(getSharedPreferences("dola", MODE_PRIVATE).getStringSet("folder", new java.util.HashSet<>())); set.add(app.activityInfo.packageName); getSharedPreferences("dola", MODE_PRIVATE).edit().putStringSet("folder", set).apply(); startActivity(new Intent(this, FolderActivity.class)); return true; }); return box;
    }
    private android.view.View makeSpecialPage() {
        LinearLayout page = new LinearLayout(this);
        page.setOrientation(LinearLayout.VERTICAL);
        page.setPadding(dp(18), dp(10), dp(18), 0); page.setOnLongClickListener(v -> { pickWidget(); return true; });
        TextView date = new TextView(this);
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(new Date()));
        date.setTextColor(Color.WHITE);
        date.setTextSize(17);
        date.setGravity(Gravity.CENTER);
        date.setShadowLayer(6, 0, 2, Color.BLACK);
        page.addView(date);
        TextView clock = new TextView(this);
        clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(76); clock.setOnLongClickListener(v -> { pickWidget(); return true; }); clock.setOnLongClickListener(v -> { pickWidget(); return true; });
        clock.setGravity(Gravity.CENTER);
        clock.setShadowLayer(8, 0, 2, Color.BLACK);
        page.addView(clock);
        String[] folders = {"Folder", "Social", "Tools", "Media", "Games", "Work", "Root", "More"};
        for (int r = 0; r < 2; r++) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            for (int c = 0; c < 4; c++) {
                TextView f = new TextView(this);
                f.setText(folders[r * 4 + c]);
                f.setTextColor(Color.WHITE);
                f.setTextSize(13);
                f.setGravity(Gravity.CENTER);
                f.setBackground(rounded(Color.argb(100, 255, 255, 255), 24));
                f.setOnClickListener(v -> startActivity(new Intent(this, FolderActivity.class)));
                LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(0, dp(84), 1f);
                p.setMargins(dp(6), dp(6), dp(6), dp(6));
                row.addView(f, p);
            }
            page.addView(row);
        }
        TextView widgetText = new TextView(this); int wt = getSharedPreferences("dola", MODE_PRIVATE).getInt("widget", 1); widgetText.setText(wt == 2 ? "Battery " + batteryPercent() + "%" : wt == 3 ? new SimpleDateFormat("d MMMM yyyy", Locale.US).format(new Date()) : wt == 1 ? "Clock " + new SimpleDateFormat("HH:mm", Locale.US).format(new Date()) : ""); widgetText.setTextColor(Color.WHITE); widgetText.setTextSize(20); widgetText.setGravity(Gravity.CENTER); widgetText.setPadding(dp(14), dp(18), dp(14), dp(18)); widgetText.setBackground(rounded(Color.argb(100, 0, 0, 0), 28)); page.addView(widgetText); return page;
    }
        private void pickWidget() {
        pendingWidgetId = widgetHost.allocateAppWidgetId();
        Intent pick = new Intent(AppWidgetManager.ACTION_APPWIDGET_PICK);
        pick.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId);
        startActivityForResult(pick, 77);
    }
    @Override protected void onActivityResult(int req, int res, Intent data) {
        super.onActivityResult(req, res, data);
        if (req == 77 && res == RESULT_OK) {
            int id = data.getIntExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, pendingWidgetId);
            AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
            if (info != null && widgetManager.bindAppWidgetIdIfAllowed(id, info.provider)) {
                getSharedPreferences("dola", MODE_PRIVATE).edit().putInt("hostWidget", id).apply();
                showWidget(id);
            } else if (info != null) {
                Intent bind = new Intent(AppWidgetManager.ACTION_APPWIDGET_BIND);
                bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, id);
                bind.putExtra(AppWidgetManager.EXTRA_APPWIDGET_PROVIDER, info.provider);
                startActivityForResult(bind, 78);
            }
        } else if (req == 78 && res == RESULT_OK) {
            getSharedPreferences("dola", MODE_PRIVATE).edit().putInt("hostWidget", pendingWidgetId).apply();
            showWidget(pendingWidgetId);
        }
    }
    private void showWidget(int id) {
        AppWidgetProviderInfo info = widgetManager.getAppWidgetInfo(id);
        if (info == null) return;
        widgetBox.removeAllViews(); widgetBox.setVisibility(View.VISIBLE);
        AppWidgetHostView view = widgetHost.createView(this, id, info);
        view.setAppWidget(id, info);
        view.setOnLongClickListener(v -> {
            widgetHost.deleteAppWidgetId(id);
            getSharedPreferences("dola", MODE_PRIVATE).edit().remove("hostWidget").apply();
            widgetBox.removeAllViews(); widgetBox.setVisibility(View.VISIBLE);
            return true;
        });
        widgetBox.addView(view, new FrameLayout.LayoutParams(-1, -1));
    }
        private final android.os.Handler touchHandler = new android.os.Handler(android.os.Looper.getMainLooper());
    private float downX, downY;
    private final Runnable longPressRun = () -> {};
    @Override public boolean dispatchTouchEvent(android.view.MotionEvent e) {
        if (e.getAction() == android.view.MotionEvent.ACTION_DOWN) {
            downX = e.getX(); downY = e.getY();
            touchHandler.postDelayed(longPressRun, 650);
        } else if (e.getAction() == android.view.MotionEvent.ACTION_MOVE) {
            if (Math.abs(e.getX() - downX) > 40 || Math.abs(e.getY() - downY) > 40)
                touchHandler.removeCallbacks(longPressRun);
        } else if (e.getAction() == android.view.MotionEvent.ACTION_UP
                || e.getAction() == android.view.MotionEvent.ACTION_CANCEL) {
            touchHandler.removeCallbacks(longPressRun);
        }
        return super.dispatchTouchEvent(e);
    }
    @Override public void onBackPressed() {
        if (pager != null) pager.snapToPage(0, true);
    }
}
