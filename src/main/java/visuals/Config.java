package visuals;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public class Config {
    private static Properties defaults;

    private static Path file(String slot) {
        return FMLPaths.CONFIGDIR.get().resolve("visuals_" + slot + ".properties");
    }

    public static Properties snapshot() {
        Properties p = new Properties();
        for (Module m : ModuleManager.ALL) {
            if (!m.alwaysOn) p.setProperty("m." + m.name, String.valueOf(m.enabled));
            for (Setting s : m.settings) {
                String v = s.save();
                if (v != null) p.setProperty("s." + m.name + "." + s.name, v);
            }
        }
        for (HudElement e : HudElement.ALL) {
            p.setProperty("e." + e.key + ".dx", String.valueOf(e.dx));
            p.setProperty("e." + e.key + ".dy", String.valueOf(e.dy));
        }
        return p;
    }

    public static void apply(Properties p) {
        for (Module m : ModuleManager.ALL) {
            String on = p.getProperty("m." + m.name);
            if (on != null && !m.alwaysOn) m.enabled = Boolean.parseBoolean(on);
            for (Setting s : m.settings) {
                String v = p.getProperty("s." + m.name + "." + s.name);
                if (v != null) s.load(v);
            }
        }
        for (HudElement e : HudElement.ALL) {
            try {
                String dx = p.getProperty("e." + e.key + ".dx");
                String dy = p.getProperty("e." + e.key + ".dy");
                if (dx != null) e.dx = Integer.parseInt(dx);
                if (dy != null) e.dy = Integer.parseInt(dy);
            } catch (NumberFormatException ignored) {}
        }
    }

    public static void captureDefaults() { defaults = snapshot(); }
    public static void resetDefaults() { if (defaults != null) apply(defaults); }

    public static boolean save(String slot) {
        try (OutputStream o = Files.newOutputStream(file(slot))) {
            snapshot().store(o, "Visuals config");
            return true;
        } catch (IOException e) {
            return false;
        }
    }

    public static boolean load(String slot) {
        Path f = file(slot);
        if (!Files.exists(f)) return false;
        try (InputStream in = Files.newInputStream(f)) {
            Properties p = new Properties();
            p.load(in);
            apply(p);
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
