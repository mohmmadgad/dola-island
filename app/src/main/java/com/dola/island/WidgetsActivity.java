// File: app/src/main/java/com/dola/island/WidgetsActivity.java
package com.dola.island;
import android.app.Activity;
import android.graphics.Color;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Gravity;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;
public class WidgetsActivity extends Activity {
    private int dp(int v) {
        return (int) (v * getResources().getDisplayMetrics().density);
    }
    private Button option(String text, int value) {
        Button b = new Button(this);
        b.setText(text);
        b.setTextColor(Color.WHITE);
        b.setTextSize(17);
        b.setAllCaps(false);
        b.setBackgroundTintList(null);
        GradientDrawable g = new GradientDrawable();
        g.setColor(Color.argb(220, 45, 45, 60));
        g.setCornerRadius(dp(26));
        b.setBackground(g);
        b.setOnClickListener(v -> {
            getSharedPreferences("dola", MODE_PRIVATE).edit()
                .putInt("widget", value).apply();
            Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            finish();
        });
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, dp(76));
        p.setMargins(0, dp(7), 0, dp(7));
        b.setLayoutParams(p);
        return b;
    }
    @Override protected void onCreate(Bundle b) {
        super.onCreate(b);
        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(dp(22), dp(70), dp(22), dp(22));
        root.setBackgroundColor(Color.argb(210, 20, 20, 30));
        TextView title = new TextView(this);
        title.setText("Widgets");
        title.setTextColor(Color.WHITE);
        title.setTextSize(28);
        title.setGravity(Gravity.CENTER);
        root.addView(title);
        root.addView(option("Clock Widget", 1));
        root.addView(option("Battery Widget", 2));
        root.addView(option("Calendar Widget", 3));
        root.addView(option("No Widget", 0));
        setContentView(root);
    }
}
