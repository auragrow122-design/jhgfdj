package dev.asxar.gui;

import net.minecraft.client.gui.DrawContext;
import org.joml.Matrix4f;

public final class RenderUtil {
    private RenderUtil() {}

    /** Oddiy to'g'ri to'rtburchak. */
    public static void rect(DrawContext ctx, int x, int y, int w, int h, int argb) {
        ctx.fill(x, y, x + w, y + h, argb);
    }

    /** Dumaloq burchakli to'rtburchak: markaz + 4 ta burchak kesimi + yoylar. */
    public static void roundedRect(DrawContext ctx, int x, int y, int w, int h, int radius, int argb) {
        int r = Math.min(radius, Math.min(w, h) / 2);

        // Markaziy qismlar
        ctx.fill(x + r, y, x + w - r, y + h, argb);          // vertikal markaz
        ctx.fill(x, y + r, x + w, y + h - r, argb);          // gorizontal markaz

        // Burchaklar — yoyni piksel-piksel qurish
        for (int i = 0; i < r; i++) {
            int dy = (int) Math.sqrt(r * r - (r - i) * (r - i));
            int lineW = dy;
            ctx.fill(x + r - lineW, y + i, x + r, y + i + 1, argb);                 // top-left
            ctx.fill(x + w - r, y + i, x + w - r + lineW, y + i + 1, argb);         // top-right
            ctx.fill(x + r - lineW, y + h - i - 1, x + r, y + h - i, argb);         // bottom-left
            ctx.fill(x + w - r, y + h - i - 1, x + w - r + lineW, y + h - i, argb); // bottom-right
        }
    }

    /** Dumaloq ramka (border). */
    public static void roundedBorder(DrawContext ctx, int x, int y, int w, int h,
                                     int radius, int thickness, int argb) {
        roundedRect(ctx, x, y, w, h, radius, argb);
        roundedRect(ctx, x + thickness, y + thickness, w - thickness * 2, h - thickness * 2,
                Math.max(0, radius - thickness), 0xFF000000);
    }

    public static void gradientH(DrawContext ctx, int x, int y, int w, int h, int left, int right) {
        ctx.fillGradient(x, y, x + w, y + h, left, right);
    }
}