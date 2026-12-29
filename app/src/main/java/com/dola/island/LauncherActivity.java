// File: app/src/main/java/com/dola/island/LauncherActivity.java
package com.dola.island;
import android.app.Activity;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.BatteryManager;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.widget.EditText;
import android.widget.GridLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;
public class LauncherActivity extends Activity {
    private GridLayout grid;
    private EditText search;
    private TextView searchPill;
    private List<ResolveInfo> allApps = new ArrayList<>();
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
        int level = i.getIntExtra(BatteryManager.EXTRA_LEVEL, 0);
        int scale = i.getIntExtra(BatteryManager.EXTRA_SCALE, 100);
        return level * 100 / scale;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(18), dp(52), dp(18), dp(14));
        TextView date = new TextView(this);
        date.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(new Date()));
        date.setTextColor(Color.WHITE);
        date.setTextSize(17);
        date.setGravity(Gravity.CENTER);
        root.addView(date);
        TextView clock = new TextView(this);
        clock.setText(new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(72);
        clock.setGravity(Gravity.CENTER);
        root.addView(clock);
        LinearLayout widget = new LinearLayout(this);
        widget.setOrientation(LinearLayout.HORIZONTAL);
        widget.setGravity(Gravity.CENTER);
        widget.setPadding(dp(14), dp(12), dp(14), dp(12));
        widget.setBackground(rounded(Color.argb(90, 0, 0, 0), 24));
        TextView w = new TextView(this);
        w.setText("Battery  " + batteryPercent() + "%    Dola Island");
        w.setTextColor(Color.WHITE);
        w.setTextSize(15);
        widget.addView(w);
        LinearLayout.LayoutParams wp = new LinearLayout.LayoutParams(-1, -2);
        wp.setMargins(0, dp(10), 0, dp(18));
        root.addView(widget, wp);
        search = new EditText(this);
        search.setHint("Search");
        search.setHintTextColor(Color.LTGRAY);
        search.setTextColor(Color.WHITE);
        search.setSingleLine(true);
        search.setVisibility(View.GONE);
        search.setPadding(dp(16), dp(10), dp(16), dp(10));
        search.setBackground(rounded(Color.argb(120, 0, 0, 0), 20));
        root.addView(search);
        ScrollView scroll = new ScrollView(this);
        scroll.setVerticalScrollBarEnabled(false);
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        searchPill = new TextView(this);
        searchPill.setText("Search");
        searchPill.setTextColor(Color.WHITE);
        searchPill.setTextSize(13);
        searchPill.setGravity(Gravity.CENTER);
        searchPill.setPadding(dp(14), dp(5), dp(14), dp(5));
        searchPill.setBackground(rounded(Color.argb(90, 0, 0, 0), 20));
        LinearLayout pillRow = new LinearLayout(this);
        pillRow.setGravity(Gravity.CENTER);
        pillRow.addView(searchPill);
        root.addView(pillRow);
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(6), dp(8), dp(6), dp(8));
        dock.setBackground(rounded(Color.argb(80, 255, 255, 255), 30));
        LinearLayout.LayoutParams dockP = new LinearLayout.LayoutParams(-1, -2);
        dockP.setMargins(0, dp(10), 0, 0);
        root.addView(dock, dockP);
        setContentView(root);
        loadApps(dock);
        searchPill.setOnClickListener(v -> {
            boolean show = search.getVisibility() != View.VISIBLE;
            search.setVisibility(show ? View.VISIBLE : View.GONE);
            if (!show) { search.setText(""); showApps("", true); }
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {
                showApps(s.toString().toLowerCase(), s.length() == 0);
            }
            public void afterTextChanged(Editable s) {}
        });
    }
    private void loadApps(LinearLayout dock) {
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        allApps = getPackageManager().queryIntentActivities(intent, 0);
        allApps.sort((a, b) -> a.loadLabel(getPackageManager()).toString()
            .compareToIgnoreCase(b.loadLabel(getPackageManager()).toString()));
        showApps("", true);
        String[] wanted = {"com.android.dialer", "com.google.android.dialer",
            "com.android.mms", "com.google.android.apps.messaging",
            "com.android.camera", "com.oplus.camera",
            "com.android.chrome", "com.heytap.browser"};
        int added = 0;
        for (String pkg : wanted) {
            if (added >= 4) break;
            for (ResolveInfo app : allApps) {
                if (app.activityInfo.packageName.equals(pkg)) {
                    dock.addView(makeIcon(app, false));
                    added++;
                    break;
                }
            }
        }
        for (int i = 0; added < 4 && i < allApps.size(); i++, added++) {
            dock.addView(makeIcon(allApps.get(i), false));
        }
    }
    private void showApps(String filter, boolean homeOnly) {
        grid.removeAllViews();
        int count = 0;
        for (ResolveInfo app : allApps) {
            String label = app.loadLabel(getPackageManager()).toString();
            if (!filter.isEmpty() && !label.toLowerCase().contains(filter)) continue;
            if (homeOnly && count >= 20) break;
            grid.addView(makeIcon(app, true));
            count++;
        }
    }
    private View makeIcon(ResolveInfo app, boolean withLabel) {
        int cell = getResources().getDisplayMetrics().widthPixels / 4 - dp(12);
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(4), dp(7), dp(4), dp(7));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(getPackageManager()));
        box.addView(icon, new LinearLayout.LayoutParams(dp(58), dp(58)));
        if (withLabel) {
            TextView label = new TextView(this);
            label.setText(app.loadLabel(getPackageManager()));
            label.setTextColor(Color.WHITE);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            box.addView(label, new LinearLayout.LayoutParams(cell, -2));
        }
        box.setLayoutParams(new GridLayout.LayoutParams(
            GridLayout.spec(GridLayout.UNDEFINED),
            GridLayout.spec(GridLayout.UNDEFINED)));
        box.getLayoutParams().width = cell;
        box.setOnClickListener(v -> {
            Intent launch = getPackageManager()
                .getLaunchIntentForPackage(app.activityInfo.packageName);
            if (launch != null) startActivity(launch);
        });
        return box;
    }
    @Override public void onBackPressed() {
        if (search.getVisibility() == View.VISIBLE) {
            search.setVisibility(View.GONE);
            search.setText("");
            showApps("", true);
        }
    }
}
