// File: app/src/main/java/com/dola/island/SpotlightActivity.java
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
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import java.util.ArrayList;
import java.util.List;
public class SpotlightActivity extends Activity {
    private LinearLayout results;
    private List<ResolveInfo> apps = new ArrayList<>();
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        Intent main = new Intent(Intent.ACTION_MAIN);
        main.addCategory(Intent.CATEGORY_LAUNCHER);
        apps = getPackageManager().queryIntentActivities(main, 0);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(20), dp(80), dp(20), dp(20));
        root.setBackgroundColor(Color.argb(190, 15, 15, 25));
        EditText search = new EditText(this);
        search.setHint("Search");
        search.setHintTextColor(Color.argb(180, 255, 255, 255));
        search.setTextColor(Color.WHITE);
        search.setTextSize(18);
        search.setSingleLine(true);
        search.setPadding(dp(18), dp(14), dp(18), dp(14));
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(120, 255, 255, 255));
        g.setCornerRadius(dp(24));
        search.setBackground(g);
        root.addView(search);
        ScrollView scroll = new ScrollView(this);
        results = new LinearLayout(this);
        results.setOrientation(LinearLayout.VERTICAL);
        scroll.addView(results);
        root.addView(scroll);
        setContentView(root);
        showApps("");
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int a, int c, int d) {}
            public void onTextChanged(CharSequence s, int a, int c, int d) {
                showApps(s.toString().toLowerCase());
            }
            public void afterTextChanged(Editable s) {}
        });
    }
    private void showApps(String query) {
        results.removeAllViews();
        PackageManager pm = getPackageManager();
        int shown = 0;
        for (ResolveInfo info : apps) {
            String label = info.loadLabel(pm).toString();
            if (!query.isEmpty() && !label.toLowerCase().contains(query)) continue;
            if (++shown > 30) break;
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(10), dp(10), dp(10), dp(10));
            ImageView icon = new ImageView(this);
            icon.setImageDrawable(info.loadIcon(pm));
            row.addView(icon, new LinearLayout.LayoutParams(dp(46), dp(46)));
            TextView name = new TextView(this);
            name.setText(label);
            name.setTextColor(Color.WHITE);
            name.setTextSize(17);
            name.setPadding(dp(14), 0, 0, 0);
            row.addView(name);
            String pkg = info.activityInfo.packageName;
            row.setOnClickListener(v -> {
                Intent launch = pm.getLaunchIntentForPackage(pkg);
                if (launch != null) startActivity(launch);
                finish();
            });
            results.addView(row);
        }
    }
}
