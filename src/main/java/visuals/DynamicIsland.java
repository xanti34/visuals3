package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DynamicIsland {
    private static class Note { String text; long until; }

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");
    private static final List<Note> NOTES = new ArrayList<>();
    private static float curW = 40f, curH = 14f;
    private static long lastN = System.nanoTime();

    public static void push(String text) {
        if (!ModuleManager.DYN_ISLAND.enabled || !ModuleManager.DI_NOTIFS.value) return;
        long until = System.currentTimeMillis() + 2200L;
        if (!NOTES.isEmpty()) {
            Note last = NOTES.get(NOTES.size() - 1);
            if (last.text.equals(text)) { last.until = until; return; }
        }
        Note n = new Note();
        n.text = text;
        n.until = until;
        NOTES.add(n);
        if (NOTES.size() > 4) NOTES.remove(0);
    }

    public static void render(MatrixStack ms, Minecraft mc, FontRenderer f, int sw) {
        Module m = ModuleManager.DYN_ISLAND;
        if (m.anim < 0.01f) return;
        long now = System.currentTimeMillis();
        NOTES.removeIf(n -> n.until < now);

        boolean note = !NOTES.isEmpty();
        String text;
        if (note) text = NOTES.get(NOTES.size() - 1).text;
        else if (ModuleManager.DI_TIME.value) text = LocalTime.now().format(TIME);
        else text = "Visuals";

        long nn = System.nanoTime();
        float dt = Math.min((nn - lastN) / 1_000_000_000f, 0.1f);
        lastN = nn;
        float k = 1f - (float) Math.pow(0.001, dt);
        float tw = f.width(text) + (note ? 28 : 24);
        float th = note ? 18 : 14;
        curW += (tw - curW) * k;
        curH += (th - curH) * k;

        float e = Ease.outCubic(m.anim);
        int w = (int) curW, h = (int) curH;
        HudElement el = HudElement.ISLAND;
        int x = sw / 2 - w / 2 + el.dx;
        int y = (int) (5 - (1f - e) * 24) + el.dy;
        el.set(x, y, w, h);

        Render2D.rounded(ms, x, y, w, h, h / 2, Render2D.alpha(0x000000, 0.92f * e));
        Render2D.rounded(ms, x + 7, y + h / 2 - 2, 4, 4, 2, Render2D.alpha(Render2D.theme(0f), e));
        f.drawShadow(ms, text, x + 16, y + (h - 8) / 2f, Render2D.alpha(0xFFFFFF, e));
    }
}
