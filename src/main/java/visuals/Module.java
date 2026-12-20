package visuals;

import java.util.ArrayList;
import java.util.List;

public class Module {
    public enum Category {
        EFFECTS("Effects"), RENDER("Render"), WORLD("World"), HUD("HUD"), CLIENT("Client");
        public final String title;
        Category(String t) { title = t; }
    }

    public final String name;
    public final Category category;
    public boolean enabled;
    public boolean alwaysOn;
    public boolean expanded;
    public float anim;
    public final List<Setting> settings = new ArrayList<>();
    private long last = System.nanoTime();

    public Module(String name, Category c, boolean enabled) {
        this.name = name;
        this.category = c;
        this.enabled = enabled;
        this.anim = enabled ? 1f : 0f;
    }

    public Module add(Setting s) { settings.add(s); return this; }
    public Module always() { alwaysOn = true; enabled = true; anim = 1f; return this; }

    public void toggle() {
        if (alwaysOn) return;
        enabled = !enabled;
        DynamicIsland.push(name + (enabled ? " enabled" : " disabled"));
    }

    public void update() {
        if (alwaysOn) enabled = true;
        long now = System.nanoTime();
        float dt = Math.min((now - last) / 1_000_000_000f, 0.1f);
        last = now;
        float k = 1f - (float) Math.pow(0.0005, dt);
        anim += ((enabled ? 1f : 0f) - anim) * k;
    }
}
