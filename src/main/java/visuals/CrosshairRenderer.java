package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.entity.player.ClientPlayerEntity;

public class CrosshairRenderer {
    private static float dyn = 0f;

    public static void render(MatrixStack ms, Minecraft mc, int sw, int sh) {
        if (mc.screen != null || !mc.options.getCameraType().isFirstPerson()) return;
        int cx = sw / 2, cy = sh / 2;
        crosshair(ms, mc, cx, cy);
        hitmarker(ms, cx, cy);
        attackBar(ms, mc, cx, cy);
    }

    private static void rectPass(MatrixStack ms, int x1, int y1, int x2, int y2, int col, int pass, float a) {
        if (pass == 0) AbstractGui.fill(ms, x1 - 1, y1 - 1, x2 + 1, y2 + 1, Render2D.alpha(0x000000, 0.65f * a));
        else AbstractGui.fill(ms, x1, y1, x2, y2, col);
    }

    private static void crosshair(MatrixStack ms, Minecraft mc, int cx, int cy) {
        Module m = ModuleManager.CROSSHAIR;
        if (m.anim < 0.01f) return;
        float a = m.anim;
        ClientPlayerEntity p = mc.player;

        int size = ModuleManager.CH_SIZE.i(), gap = ModuleManager.CH_GAP.i(), th = ModuleManager.CH_THICK.i();
        double speed = Math.sqrt(Math.pow(p.getX() - p.xo, 2) + Math.pow(p.getZ() - p.zo, 2)) * 20.0;
        boolean recentHit = System.currentTimeMillis() - Combat.hitTime < 150;
        float target = ModuleManager.CH_DYNAMIC.value ? (float) Math.min(5.0, speed * 0.6) + (recentHit ? 2f : 0f) : 0f;
        dyn += (target - dyn) * 0.2f;
        int g = gap + Math.round(dyn);
        int col = Render2D.alpha(Render2D.pick(ModuleManager.CH_COLOR.index, 0f), a);
        int style = ModuleManager.CH_STYLE.index;
        int half = th / 2;

        for (int pass = ModuleManager.CH_OUTLINE.value ? 0 : 1; pass < 2; pass++) {
            switch (style) {
                case 0: // Cross
                    rectPass(ms, cx - half, cy - g - size, cx - half + th, cy - g, col, pass, a);
                    rectPass(ms, cx - half, cy + g, cx - half + th, cy + g + size, col, pass, a);
                    rectPass(ms, cx - g - size, cy - half, cx - g, cy - half + th, col, pass, a);
                    rectPass(ms, cx + g, cy - half, cx + g + size, cy - half + th, col, pass, a);
                    break;
                case 1: // X
                    for (int i = 0; i < size; i++) {
                        int o = g + i;
                        int[][] d = {{1, 1}, {1, -1}, {-1, 1}, {-1, -1}};
                        for (int[] dd : d)
                            rectPass(ms, cx + dd[0] * o, cy + dd[1] * o, cx + dd[0] * o + th, cy + dd[1] * o + th, col, pass, a);
                    }
                    break;
                case 2: { // Dot
                    int d = Math.max(2, th + 1);
                    rectPass(ms, cx - d / 2, cy - d / 2, cx - d / 2 + d, cy - d / 2 + d, col, pass, a);
                    break;
                }
                case 3: { // Circle
                    int r = g + size;
                    int n = Math.max(24, r * 8);
                    for (int i = 0; i < n; i++) {
                        double ang = Math.PI * 2 * i / n;
                        int x = cx + (int) Math.round(Math.cos(ang) * r);
                        int y = cy + (int) Math.round(Math.sin(ang) * r);
                        rectPass(ms, x, y, x + th, y + th, col, pass, a);
                    }
                    break;
                }
                default: { // Square
                    int s = g + size;
                    rectPass(ms, cx - s, cy - s, cx + s, cy - s + th, col, pass, a);
                    rectPass(ms, cx - s, cy + s - th, cx + s, cy + s, col, pass, a);
                    rectPass(ms, cx - s, cy - s, cx - s + th, cy + s, col, pass, a);
                    rectPass(ms, cx + s - th, cy - s, cx + s, cy + s, col, pass, a);
                    break;
                }
            }
        }
    }

    private static void hitmarker(MatrixStack ms, int cx, int cy) {
        Module m = ModuleManager.HITMARKER;
        if (!m.enabled) return;
        float dur = ModuleManager.HM_TIME.value * 1000f;
        float t = (System.currentTimeMillis() - Combat.hitTime) / dur;
        if (t < 0f || t >= 1f) return;

        float a = 1f - t;
        int g = 3 + (int) (t * 4);
        int size = ModuleManager.HM_SIZE.i();
        int col = Render2D.alpha(Render2D.pick(ModuleManager.HM_COLOR.index, 0f), a);

        if (ModuleManager.HM_STYLE.index == 0) { // X
            Render2D.line(ms, cx + g, cy + g, cx + g + size, cy + g + size, 1, col);
            Render2D.line(ms, cx - g, cy + g, cx - g - size, cy + g + size, 1, col);
            Render2D.line(ms, cx + g, cy - g, cx + g + size, cy - g - size, 1, col);
            Render2D.line(ms, cx - g, cy - g, cx - g - size, cy - g - size, 1, col);
        } else { // Plus
            Render2D.line(ms, cx, cy - g, cx, cy - g - size, 1, col);
            Render2D.line(ms, cx, cy + g, cx, cy + g + size, 1, col);
            Render2D.line(ms, cx - g, cy, cx - g - size, cy, 1, col);
            Render2D.line(ms, cx + g, cy, cx + g + size, cy, 1, col);
        }
    }

    private static void attackBar(MatrixStack ms, Minecraft mc, int cx, int cy) {
        Module m = ModuleManager.COOLDOWNS;
        if (m.anim < 0.01f || !ModuleManager.CD_ATTACK.value) return;
        float sc = mc.player.getAttackStrengthScale(0f);
        if (sc >= 1f) return;
        int w = 26;
        int x = cx - w / 2, y = cy + 13;
        Render2D.rounded(ms, x, y, w, 3, 1, Render2D.alpha(0x000000, 0.6f * m.anim));
        int c = Render2D.lerpColor(0xFF4040, 0x40FF70, sc);
        Render2D.rounded(ms, x, y, Math.max(1, (int) (w * sc)), 3, 1, Render2D.alpha(c, m.anim));
    }
}
