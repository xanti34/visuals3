package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.text.StringTextComponent;
import org.lwjgl.glfw.GLFW;

import java.util.List;

public class ClickGuiScreen extends Screen {
    private static final int W = 132, HEAD = 18, ROW = 16, GAP = 6, TOP = 22;
    private float open = 0f;
    private long last = System.nanoTime();
    private float scroll = 0f;

    private Setting.Num dragging;
    private int dragX, dragW;

    private HudElement dragEl;
    private int dragMX, dragMY, dragDX, dragDY;

    public ClickGuiScreen() { super(new StringTextComponent("Visuals")); }

    @Override public boolean isPauseScreen() { return false; }

    private int cats() { return Module.Category.values().length; }
    private float totalW() { return cats() * W + (cats() - 1) * GAP; }
    private float fit() { return Math.min(1f, (width - 8) / totalW()); }
    private int startX() { return (int) (width / 2f - totalW() / 2f); }
    private int vx(double mx) { return (int) ((mx - width / 2.0) / fit() + width / 2.0); }
    private int vy(double my) { return (int) (my / fit()); }
    private int top() { return TOP + (int) scroll; }

    private static boolean in(int mx, int my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    private int panelHeight(List<Module> mods) {
        int h = HEAD + 4;
        for (Module m : mods) {
            h += ROW;
            if (m.expanded) for (Setting s : m.settings) h += s.height();
        }
        return h;
    }

    private void clampScroll() {
        int maxH = 0;
        for (Module.Category c : Module.Category.values()) maxH = Math.max(maxH, panelHeight(ModuleManager.of(c)));
        float limit = Math.min(0f, (height / fit()) - (TOP + maxH + 14));
        scroll = Math.max(limit, Math.min(0f, scroll));
    }

    @Override
    public void render(MatrixStack ms, int mx, int my, float pt) {
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        open += (1f - open) * (1f - (float) Math.pow(0.0005, dt));
        float o = Math.min(open, 1f);
        clampScroll();

        Render2D.rect(ms, 0, 0, width, height, Render2D.alpha(0x000000, 0.45f * o));

        // рамки HUD-элементов (Drag & Drop)
        if (ModuleManager.DRAG_DROP.enabled) {
            for (HudElement el : HudElement.ALL) {
                if (!el.visible) continue;
                int c = Render2D.alpha(Render2D.theme(0f), (el == dragEl ? 0.9f : 0.45f) * o);
                Render2D.rect(ms, el.x - 1, el.y - 1, el.w + 2, 1, c);
                Render2D.rect(ms, el.x - 1, el.y + el.h, el.w + 2, 1, c);
                Render2D.rect(ms, el.x - 1, el.y - 1, 1, el.h + 2, c);
                Render2D.rect(ms, el.x + el.w, el.y - 1, 1, el.h + 2, c);
            }
        }

        float s = 0.92f + 0.08f * Ease.outBack(o);
        float fit = fit();
        ms.pushPose();
        ms.translate(width / 2f, height / 2f, 0);
        ms.scale(s, s, 1f);
        ms.translate(-width / 2f, -height / 2f, 0);
        ms.translate(width / 2f, 0, 0);
        ms.scale(fit, fit, 1f);
        ms.translate(-width / 2f, 0, 0);

        walk(ms, vx(mx), vy(my), -1, true, o);
        ms.popPose();

        String hint = "LMB toggle  |  RMB settings  |  Wheel scroll  |  Drag HUD elements  |  Right Shift close";
        font.drawShadow(ms, hint, width / 2f - font.width(hint) / 2f, height - 12, Render2D.alpha(0xA0A0B4, o));
        super.render(ms, mx, my, pt);
    }

    private boolean walk(MatrixStack ms, int mx, int my, int button, boolean draw, float o) {
        int x = startX();
        int ci = 0;
        for (Module.Category cat : Module.Category.values()) {
            List<Module> mods = ModuleManager.of(cat);
            int ph = panelHeight(mods);
            int accent = Render2D.theme(ci * 0.3f);
            int top = top();

            if (draw) {
                Render2D.rounded(ms, x, top, W, ph, 4, Render2D.alpha(0x12121C, 0.92f * o));
                Render2D.rounded(ms, x, top, W, HEAD, 4, Render2D.alpha(0x1B1B2A, 0.95f * o));
                Render2D.rect(ms, x + 6, top + HEAD - 1, W - 12, 1, Render2D.alpha(accent, o));
                font.drawShadow(ms, cat.title, x + W / 2f - font.width(cat.title) / 2f, top + 5, Render2D.alpha(0xFFFFFF, o));
            }

            int cy = top + HEAD + 2;
            for (Module m : mods) {
                if (draw) {
                    drawModule(ms, m, x, cy, mx, my, accent, o);
                } else if (in(mx, my, x, cy, W, ROW)) {
                    if (button == 0) {
                        if (m.alwaysOn) m.expanded = !m.expanded; else m.toggle();
                    } else if (button == 1 && !m.settings.isEmpty()) {
                        m.expanded = !m.expanded;
                    }
                    return true;
                }
                cy += ROW;

                if (m.expanded) {
                    for (Setting st : m.settings) {
                        int sh = st.height();
                        if (draw) drawSetting(ms, st, x, cy, sh, accent, o);
                        else if (in(mx, my, x, cy, W, sh)) { clickSetting(st, mx, x, button); return true; }
                        cy += sh;
                    }
                }
            }
            x += W + GAP;
            ci++;
        }
        return false;
    }

    private void drawModule(MatrixStack ms, Module m, int x, int cy, int mx, int my, int accent, float o) {
        boolean hov = in(mx, my, x, cy, W, ROW);
        if (hov) Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3, Render2D.alpha(0xFFFFFF, 0.07f * o));
        if (m.anim > 0.01f && !m.alwaysOn)
            Render2D.rounded(ms, x + 3, cy, W - 6, ROW - 2, 3, Render2D.alpha(accent, 0.28f * m.anim * o));

        if (!m.settings.isEmpty())
            font.drawShadow(ms, m.expanded ? "v" : ">", x + 6, cy + 4, Render2D.alpha(0x8A8AA0, o));

        int tc = Render2D.lerpColor(0x8A8AA0, 0xFFFFFF, m.alwaysOn ? 1f : m.anim);
        font.drawShadow(ms, m.name, x + 15, cy + 4, Render2D.alpha(tc, o));

        if (!m.alwaysOn) {
            int tx = x + W - 24, ty = cy + 3;
            Render2D.rounded(ms, tx, ty, 16, 8, 4, Render2D.alpha(Render2D.lerpColor(0x30303F, 0x7A5CFF, m.anim), o));
            Render2D.rounded(ms, tx + 1 + (int) (8 * m.anim), ty + 1, 6, 6, 3, Render2D.alpha(0xFFFFFF, o));
        }
    }

    private void drawSetting(MatrixStack ms, Setting st, int x, int cy, int sh, int accent, float o) {
        Render2D.rect(ms, x + 3, cy, W - 6, sh, Render2D.alpha(0x0B0B12, 0.7f * o));
        Render2D.rect(ms, x + 3, cy, 1, sh, Render2D.alpha(accent, o));
        int txt = Render2D.alpha(0xC8C8D8, o);

        if (st instanceof Setting.Bool) {
            Setting.Bool b = (Setting.Bool) st;
            font.drawShadow(ms, b.name, x + 10, cy + 3, txt);
            Render2D.rounded(ms, x + W - 24, cy + 3, 14, 8, 4, Render2D.alpha(b.value ? 0x7A5CFF : 0x30303F, o));
            Render2D.rounded(ms, x + W - 24 + (b.value ? 8 : 1), cy + 4, 5, 6, 2, Render2D.alpha(0xFFFFFF, o));
        } else if (st instanceof Setting.Mode) {
            Setting.Mode md = (Setting.Mode) st;
            font.drawShadow(ms, md.name, x + 10, cy + 3, txt);
            String v = md.get();
            font.drawShadow(ms, v, x + W - 8 - font.width(v), cy + 3, Render2D.alpha(accent, o));
        } else if (st instanceof Setting.Num) {
            Setting.Num n = (Setting.Num) st;
            font.drawShadow(ms, n.name, x + 10, cy + 2, txt);
            String v = n.text();
            font.drawShadow(ms, v, x + W - 8 - font.width(v), cy + 2, Render2D.alpha(accent, o));
            int bw = W - 20;
            Render2D.rect(ms, x + 10, cy + 14, bw, 3, Render2D.alpha(0x30303F, o));
            Render2D.rect(ms, x + 10, cy + 14, (int) (bw * n.t()), 3, Render2D.alpha(accent, o));
            Render2D.rect(ms, x + 10 + (int) (bw * n.t()) - 1, cy + 12, 3, 7, Render2D.alpha(0xFFFFFF, o));
        } else if (st instanceof Setting.Action) {
            Render2D.rounded(ms, x + 8, cy + 1, W - 16, sh - 2, 3, Render2D.alpha(accent, 0.25f * o));
            font.drawShadow(ms, st.name, x + W / 2f - font.width(st.name) / 2f, cy + 3, Render2D.alpha(0xFFFFFF, o));
        }
    }

    private void clickSetting(Setting st, int mx, int px, int button) {
        if (st instanceof Setting.Bool) {
            if (button == 0) ((Setting.Bool) st).value ^= true;
        } else if (st instanceof Setting.Mode) {
            if (button == 0) ((Setting.Mode) st).next();
            else if (button == 1) ((Setting.Mode) st).prev();
        } else if (st instanceof Setting.Num) {
            if (button == 0) {
                dragging = (Setting.Num) st;
                dragX = px + 10;
                dragW = W - 20;
                setFromMouse(mx);
            }
        } else if (st instanceof Setting.Action) {
            if (button == 0) ((Setting.Action) st).run();
        }
    }

    private void setFromMouse(double mx) {
        if (dragging == null) return;
        float t = (float) Math.max(0.0, Math.min(1.0, (mx - dragX) / dragW));
        dragging.set(dragging.min + t * (dragging.max - dragging.min));
    }

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        if (walk(null, vx(mx), vy(my), button, false, 1f)) return true;

        if (ModuleManager.DRAG_DROP.enabled) {
            for (int i = HudElement.ALL.size() - 1; i >= 0; i--) {
                HudElement el = HudElement.ALL.get(i);
                if (!el.hit((int) mx, (int) my)) continue;
                if (button == 1) { el.dx = 0; el.dy = 0; return true; }
                if (button == 0) {
                    dragEl = el;
                    dragMX = (int) mx; dragMY = (int) my;
                    dragDX = el.dx; dragDY = el.dy;
                    return true;
                }
            }
        }
        return super.mouseClicked(mx, my, button);
    }

    @Override
    public boolean mouseDragged(double mx, double my, int button, double ddx, double ddy) {
        if (dragging != null) { setFromMouse(vx(mx)); return true; }
        if (dragEl != null) {
            int nx = dragDX + (int) mx - dragMX;
            int ny = dragDY + (int) my - dragMY;
            int baseX = dragEl.x - dragEl.dx, baseY = dragEl.y - dragEl.dy;
            int absX = Math.max(0, Math.min(width - dragEl.w, baseX + nx));
            int absY = Math.max(0, Math.min(height - dragEl.h, baseY + ny));
            dragEl.dx = absX - baseX;
            dragEl.dy = absY - baseY;
            return true;
        }
        return super.mouseDragged(mx, my, button, ddx, ddy);
    }

    @Override
    public boolean mouseReleased(double mx, double my, int button) {
        dragging = null;
        dragEl = null;
        return super.mouseReleased(mx, my, button);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double delta) {
        scroll += (float) delta * 14f;
        clampScroll();
        return true;
    }

    @Override
    public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { onClose(); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override
    public void onClose() {
        Config.save("auto");
        super.onClose();
    }
}
