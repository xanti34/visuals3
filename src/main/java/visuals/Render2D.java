package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.util.math.MathHelper;

public class Render2D {
    private static final int[][] PAL = {
            {0x7A5CFF, 0xD05CFF}, // Purple
            {0x3C8CFF, 0x5CE1FF}, // Blue
            {0xFF5C9A, 0xFFAA5C}, // Pink
            {0x3CFF8A, 0x5CD0FF}, // Green
            {0xFF8A3C, 0xFFD05C}, // Orange
            {0x3CF0FF, 0x5C8CFF}  // Cyan
    };

    public static void rect(MatrixStack ms, int x, int y, int w, int h, int color) {
        AbstractGui.fill(ms, x, y, x + w, y + h, color);
    }

    public static void rounded(MatrixStack ms, int x, int y, int w, int h, int r, int color) {
        if (r * 2 > Math.min(w, h)) r = Math.min(w, h) / 2;
        for (int i = 0; i < r; i++) {
            double dy = r - i - 0.5;
            int inset = (int) Math.ceil(r - Math.sqrt(r * r - dy * dy));
            AbstractGui.fill(ms, x + inset, y + i, x + w - inset, y + i + 1, color);
            AbstractGui.fill(ms, x + inset, y + h - 1 - i, x + w - inset, y + h - i, color);
        }
        AbstractGui.fill(ms, x, y + r, x + w, y + h - r, color);
    }

    /** Панель HUD: стиль берётся из Custom HUD. */
    public static void panel(MatrixStack ms, int x, int y, int w, int h, float a) {
        int style = ModuleManager.HUD_STYLE.index;
        int r = style == 1 ? 0 : (int) ModuleManager.HUD_RADIUS.value;
        float op = ModuleManager.HUD_OPACITY.value * a;
        int bg = 0x12121C;
        if (style == 2) { bg = 0x24243A; op *= 0.65f; }
        rounded(ms, x, y, w, h, r, alpha(bg, op));
        if (style == 3) {
            int c = alpha(theme(0f), a);
            rect(ms, x, y, w, 1, c);
            rect(ms, x, y + h - 1, w, 1, c);
            rect(ms, x, y, 1, h, c);
            rect(ms, x + w - 1, y, 1, h, c);
        }
    }

    public static void line(MatrixStack ms, float x1, float y1, float x2, float y2, int th, int color) {
        float dx = x2 - x1, dy = y2 - y1;
        int steps = (int) Math.max(Math.abs(dx), Math.abs(dy));
        if (steps == 0) steps = 1;
        for (int i = 0; i <= steps; i++) {
            int x = Math.round(x1 + dx * i / steps), y = Math.round(y1 + dy * i / steps);
            AbstractGui.fill(ms, x, y, x + th, y + th, color);
        }
    }

    public static int alpha(int rgb, float a) {
        int al = (int) (255 * Math.max(0f, Math.min(1f, a)));
        return (al << 24) | (rgb & 0xFFFFFF);
    }

    public static int lerpColor(int a, int b, float t) {
        int r = (int) (((a >> 16) & 255) + (((b >> 16) & 255) - ((a >> 16) & 255)) * t);
        int g = (int) (((a >> 8) & 255) + (((b >> 8) & 255) - ((a >> 8) & 255)) * t);
        int bl = (int) ((a & 255) + ((b & 255) - (a & 255)) * t);
        return (r << 16) | (g << 8) | bl;
    }

    private static int rgb(float r, float g, float b) {
        return ((int) r << 16) | ((int) g << 8) | (int) b;
    }

    /** Основной цвет темы (Custom Colors). */
    public static int theme(float offset) {
        int idx = ModuleManager.CC_PRESET.index;
        if (idx == 7) return rainbow(offset);
        int c1, c2;
        if (idx == 6) {
            c1 = rgb(ModuleManager.CC_1R.value, ModuleManager.CC_1G.value, ModuleManager.CC_1B.value);
            c2 = rgb(ModuleManager.CC_2R.value, ModuleManager.CC_2G.value, ModuleManager.CC_2B.value);
        } else {
            c1 = PAL[idx][0];
            c2 = PAL[idx][1];
        }
        float p = (float) (Math.sin((System.currentTimeMillis() / 900.0) + offset * 6.0) * 0.5 + 0.5);
        return 0xFF000000 | lerpColor(c1, c2, p);
    }

    public static int rainbow(float offset) {
        float h = ((System.currentTimeMillis() / 20f) % 360f) / 360f + offset;
        return 0xFF000000 | MathHelper.hsvToRgb(h - (float) Math.floor(h), 0.65f, 1f);
    }

    /** 0 Theme, 1 Rainbow, 2 White, 3 Red, 4 Green. */
    public static int pick(int mode, float off) {
        switch (mode) {
            case 0: return theme(off);
            case 1: return rainbow(off);
            case 2: return 0xFFFFFFFF;
            case 3: return 0xFFFF4040;
            default: return 0xFF40FF70;
        }
    }
}
