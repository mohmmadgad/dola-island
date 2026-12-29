// File: app/src/main/java/com/dola/island/ShortcutMenuActivity.java
package com.dola.island;
import android.app.Activity;
import android.content.Intent;
import android.content.pm.LauncherApps;
import android.content.pm.ShortcutInfo;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.Bundle;
import android.os.Process;
import android.provider.Settings;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import java.util.List;
public class ShortcutMenuActivity extends Activity {
    private String pkg, label;
    private LinearLayout root;
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    private void option(String text, Runnable action) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.BLACK);
        b.setTextSize(16);
        b.setAllCaps(false);
        b.setGravity(Gravity.START | Gravity.CENTER_VERTICAL);
        b.setPadding(dp(20), 0, dp(20), 0);
        b.setBackgroundTintList(null);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(235, 255, 255, 255));
        g.setCornerRadius(dp(18));
        b.setBackground(g);
        b.setOnClickListener(v -> { action.run(); finish(); });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(58));
        p.setMargins(0, dp(4), 0, dp(4));
        root.addView(b, p);
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        pkg = getIntent().getStringExtra("pkg");
        label = getIntent().getStringExtra("label");
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setGravity(Gravity.CENTER);
        root.setPadding(dp(50), dp(40), dp(50), dp(40));
        root.setBackgroundColor(Color.argb(150, 0, 0, 0));
        TextView title = new TextView(this);
        title.setText(label);
        title.setTextColor(Color.WHITE);
        title.setTextSize(22);
        title.setGravity(Gravity.CENTER);
        title.setPadding(0, 0, 0, dp(16));
        root.addView(title);
        try {
            LauncherApps la = (LauncherApps) getSystemService(LAUNCHER_APPS_SERVICE);
            LauncherApps.ShortcutQuery q = new LauncherApps.ShortcutQuery();
            q.setPackage(pkg);
            q.setQueryFlags(LauncherApps.ShortcutQuery.FLAG_MATCH_DYNAMIC
                | LauncherApps.ShortcutQuery.FLAG_MATCH_MANIFEST
                | LauncherApps.ShortcutQuery.FLAG_MATCH_PINNED);
            List<ShortcutInfo> shortcuts = la.getShortcuts(q, Process.myUserHandle());
            if (shortcuts != null) {
                for (ShortcutInfo sc : shortcuts) {
                    String name = sc.getShortLabel() != null
                        ? sc.getShortLabel().toString() : sc.getId();
                    option(name, () -> {
                        try { la.startShortcut(sc, null, null); }
                        catch (Exception ignored) {}
                    });
                }
            }
        } catch (Exception ignored) {}
        option("Open", () -> {
            Intent launch = getPackageManager().getLaunchIntentForPackage(pkg);
            if (launch != null) startActivity(launch);
        });
        option("Add to Folder", () ->
            startActivity(new Intent(this, FolderActivity.class)));
        option("App Info", () -> {
            Intent info = new Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS);
            info.setData(Uri.parse("package:" + pkg));
            startActivity(info);
        });
        option("Delete App", () -> {
            Intent del = new Intent(Intent.ACTION_DELETE);
            del.setData(Uri.parse("package:" + pkg));
            startActivity(del);
        });
        setContentView(root);
    }
}
