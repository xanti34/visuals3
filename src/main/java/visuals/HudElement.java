package visuals;

import java.util.ArrayList;
import java.util.List;

/** Перетаскиваемый элемент HUD (Drag & Drop). */
public class HudElement {
    public static final List<HudElement> ALL = new ArrayList<>();
    public static final HudElement WATERMARK = new HudElement("watermark");
    public static final HudElement ARRAYLIST = new HudElement("arraylist");
    public static final HudElement INFO      = new HudElement("info");
    public static final HudElement POTIONS   = new HudElement("potions");
    public static final HudElement ARMOR     = new HudElement("armor");
    public static final HudElement COOLDOWNS = new HudElement("cooldowns");
    public static final HudElement TARGET    = new HudElement("target");
    public static final HudElement FPS       = new HudElement("fps");
    public static final HudElement PING      = new HudElement("ping");
    public static final HudElement ISLAND    = new HudElement("island");

    public final String key;
    public int dx, dy;
    public int x, y, w, h;
    public boolean visible;

    private HudElement(String key) { this.key = key; ALL.add(this); }

    public void set(int x, int y, int w, int h) {
        this.x = x; this.y = y; this.w = w; this.h = h; this.visible = true;
    }

    public boolean hit(int mx, int my) {
        return visible && mx >= x && mx < x + w && my >= y && my < y + h;
    }
}
