// File: app/src/main/java/com/dola/island/FolderActivity.java
package com.dola.island;
import android.app.Activity;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.ResolveInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
public class FolderActivity extends Activity {
    private LinearLayout grid;
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(28), dp(90), dp(28), dp(28));
        root.setBackgroundColor(Color.argb(150, 30, 30, 40));
        root.setOnClickListener(v -> finish());
        TextView title = new TextView(this);
        title.setText("Folder");
        title.setTextColor(Color.WHITE);
        title.setTextSize(26);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        LinearLayout card = new LinearLayout(this);
        card.setOrientation(LinearLayout.VERTICAL);
        card.setPadding(dp(16), dp(16), dp(16), dp(16));
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.argb(110, 255, 255, 255));
        bg.setCornerRadius(dp(34));
        card.setBackground(bg);
        grid = new LinearLayout(this);
        grid.setOrientation(LinearLayout.VERTICAL);
        card.addView(grid);
        LinearLayout.LayoutParams cp = new LinearLayout.LayoutParams(-1, -2);
        cp.setMargins(0, dp(18), 0, 0);
        root.addView(card, cp);
        setContentView(root);
        showFolder();
    }
    private Set<String> folderApps() {
        SharedPreferences sp = getSharedPreferences("dola", MODE_PRIVATE);
        return new HashSet<>(sp.getStringSet("folder", new HashSet<>()));
    }
    private void saveFolder(Set<String> set) {
        getSharedPreferences("dola", MODE_PRIVATE).edit()
            .putStringSet("folder", set).apply();
    }
    private void showFolder() {
        grid.removeAllViews();
        Set<String> set = folderApps();
        Intent intent = new Intent(Intent.ACTION_MAIN);
        intent.addCategory(Intent.CATEGORY_LAUNCHER);
        List<ResolveInfo> apps = new ArrayList<>();
        for (ResolveInfo app : getPackageManager().queryIntentActivities(intent, 0)) {
            if (set.contains(app.activityInfo.packageName)) apps.add(app);
        }
        if (apps.isEmpty()) {
            TextView empty = new TextView(this);
            empty.setText("Empty folder");
            empty.setTextColor(Color.WHITE);
            empty.setGravity(Gravity.CENTER);
            grid.addView(empty);
            return;
        }
        for (int i = 0; i < apps.size(); i += 3) {
            LinearLayout row = new LinearLayout(this);
            row.setOrientation(LinearLayout.HORIZONTAL);
            row.setGravity(Gravity.CENTER);
            for (int col = 0; col < 3 && i + col < apps.size(); col++) {
                row.addView(makeIcon(apps.get(i + col)));
            }
            grid.addView(row);
        }
    }
    private View makeIcon(ResolveInfo app) {
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setGravity(Gravity.CENTER);
        box.setPadding(dp(8), dp(8), dp(8), dp(8));
        ImageView icon = new ImageView(this);
        icon.setImageDrawable(app.loadIcon(getPackageManager()));
        box.addView(icon, new LinearLayout.LayoutParams(dp(58), dp(58)));
        TextView label = new TextView(this);
        label.setText(app.loadLabel(getPackageManager()));
        label.setTextColor(Color.WHITE);
        label.setTextSize(11);
        label.setGravity(Gravity.CENTER);
        label.setMaxLines(1);
        box.addView(label, new LinearLayout.LayoutParams(dp(84), -2));
        box.setOnClickListener(v -> {
            Intent launch = getPackageManager()
                .getLaunchIntentForPackage(app.activityInfo.packageName);
            if (launch != null) startActivity(launch);
            finish();
        });
        box.setOnLongClickListener(v -> {
            Set<String> set = folderApps();
            set.remove(app.activityInfo.packageName);
            saveFolder(set);
            Toast.makeText(this, "Removed", Toast.LENGTH_SHORT).show();
            showFolder();
            return true;
        });
        return box;
    }
}
