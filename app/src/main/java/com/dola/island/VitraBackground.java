// File: app/src/main/java/com/dola/island/VitraBackground.java
package com.dola.island;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.LinearGradient;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Shader;
import android.graphics.drawable.Drawable;
public class VitraBackground extends Drawable {
    private final int mode;
    public VitraBackground(int mode) { this.mode = mode; }
    private int[] colors() {
        switch (mode) {
            case 0: return new int[]{Color.parseColor("#050505"), Color.parseColor("#1a1a1e"), Color.parseColor("#c0c0c8")};
            case 2: return new int[]{Color.parseColor("#06121f"), Color.parseColor("#0e3a5c"), Color.parseColor("#9fd8ff")};
            case 3: return new int[]{Color.parseColor("#d9dce2"), Color.parseColor("#f2f3f6"), Color.parseColor("#ffffff")};
            default: return new int[]{Color.parseColor("#16040d"), Color.parseColor("#4a0e2e"), Color.parseColor("#ff5c8a")};
        }
    }
    @Override public void draw(Canvas canvas) {
        int w = getBounds().width();
        int h = getBounds().height();
        int[] c = colors();
        Paint bg = new Paint();
        bg.setShader(new LinearGradient(0, 0, w, h, c[0], c[1], Shader.TileMode.CLAMP));
        canvas.drawRect(0, 0, w, h, bg);
        Paint glow = new Paint(Paint.ANTI_ALIAS_FLAG);
        glow.setStyle(Paint.Style.STROKE);
        for (int i = 0; i < 7; i++) {
            float y = h * (0.12f + i * 0.13f);
            Path p = new Path();
            p.moveTo(-w * 0.2f, y);
            p.cubicTo(w * 0.25f, y - h * 0.18f, w * 0.55f, y + h * 0.20f, w * 1.2f, y - h * 0.08f);
            glow.setColor(c[2]);
            glow.setAlpha(28 + i * 12);
            glow.setStrokeWidth(26 - i * 2);
            canvas.drawPath(p, glow);
            glow.setAlpha(120 + i * 15);
            glow.setStrokeWidth(2.5f);
            canvas.drawPath(p, glow);
        }
        Paint shade = new Paint();
        shade.setColor(Color.argb(mode == 3 ? 40 : 70, 0, 0, 0));
        canvas.drawRect(0, 0, w, h, shade);
    }
    @Override public void setAlpha(int alpha) {}
    @Override public void setColorFilter(ColorFilter cf) {}
    @Override public int getOpacity() { return PixelFormat.OPAQUE; }
}
