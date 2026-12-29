// File: app/src/main/java/com/dola/island/LauncherActivity.java
package com.dola.island;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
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
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(16), dp(48), dp(16), dp(12));
        GradientDrawable bg = new GradientDrawable(
            GradientDrawable.Orientation.TOP_BOTTOM,
            new int[]{Color.parseColor("#1c1c3a"), Color.parseColor("#000000")});
        root.setBackground(bg);
        TextView clock = new TextView(this);
        clock.setText(new SimpleDateFormat("EEEE, d MMMM", Locale.US).format(new Date())
            + "\n" + new SimpleDateFormat("HH:mm", Locale.US).format(new Date()));
        clock.setTextColor(Color.WHITE);
        clock.setTextSize(28);
        clock.setGravity(Gravity.CENTER);
        root.addView(clock);
        EditText search = new EditText(this);
        search.setHint("Search");
        search.setHintTextColor(Color.LTGRAY);
        search.setTextColor(Color.WHITE);
        search.setSingleLine(true);
        search.setPadding(dp(16), dp(10), dp(16), dp(10));
        search.setBackground(rounded(Color.argb(60, 255, 255, 255), 20));
        LinearLayout.LayoutParams sp = new LinearLayout.LayoutParams(-1, -2);
        sp.setMargins(0, dp(16), 0, dp(16));
        root.addView(search, sp);
        ScrollView scroll = new ScrollView(this);
        grid = new GridLayout(this);
        grid.setColumnCount(4);
        scroll.addView(grid);
        root.addView(scroll, new LinearLayout.LayoutParams(-1, 0, 1f));
        LinearLayout dock = new LinearLayout(this);
        dock.setOrientation(LinearLayout.HORIZONTAL);
        dock.setGravity(Gravity.CENTER);
        dock.setPadding(dp(8), dp(8), dp(8), dp(8));
        dock.setBackground(rounded(Color.argb(70, 255, 255, 255), 28));
        root.addView(dock);
        setContentView(root);
        loadApps(dock);
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {
                showApps(s.toString().toLowerCase());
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
        showApps("");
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
    private void showApps(String filter) {
        grid.removeAllViews();
        for (ResolveInfo app : allApps) {
            String label = app.loadLabel(getPackageManager()).toString();
            if (!filter.isEmpty() && !label.toLowerCase().contains(filter)) continue;
            grid.addView(makeIcon(app, true));
        }
    }
    private View makeIcon(ResolveInfo app, boolean withLabel) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(6), dp(8), dp(6), dp(8));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(getPackageManager()));
        box.addView(icon, new LinearLayout.LayoutParams(dp(56), dp(56)));
        if (withLabel) {
            TextView label = new TextView(this);
            label.setText(app.loadLabel(getPackageManager()));
            label.setTextColor(Color.WHITE);
            label.setTextSize(11);
            label.setGravity(Gravity.CENTER);
            label.setMaxLines(1);
            box.addView(label, new LinearLayout.LayoutParams(dp(80), -2));
        }
        box.setOnClickListener(v -> {
            Intent launch = getPackageManager()
                .getLaunchIntentForPackage(app.activityInfo.packageName);
            if (launch != null) startActivity(launch);
        });
        return box;
    }
    @Override public void onBackPressed() {
        // Home screen: do nothing
    }
}
