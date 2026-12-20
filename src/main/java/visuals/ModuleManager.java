package visuals;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class ModuleManager {
    private static Setting.Mode cm(String name, int def) {
        return new Setting.Mode(name, "Theme", "Rainbow", "White", "Red", "Green").def(def);
    }

    // ================= EFFECTS =================
    public static final Module TARGET_ESP = new Module("Target ESP", Module.Category.EFFECTS, true);
    public static final Setting.Mode TESP_MODE  = new Setting.Mode("Mode", "Ring", "Box", "Marker");
    public static final Setting.Mode TESP_COLOR = cm("Color", 0);
    public static final Setting.Num  TESP_DUR   = new Setting.Num("Duration", 5f, 1f, 10f, 1f);
    public static final Setting.Bool TESP_FILL  = new Setting.Bool("Box fill", true);

    public static final Module HIT_COLOR = new Module("Hit Color", Module.Category.EFFECTS, false);
    public static final Setting.Mode HC_TARGET = new Setting.Mode("Targets", "Last hit", "Players", "Everyone");
    public static final Setting.Mode HC_STYLE  = new Setting.Mode("Style", "Fill", "Outline", "Both").def(2);
    public static final Setting.Mode HC_COLOR  = cm("Color", 3);
    public static final Setting.Num  HC_ALPHA  = new Setting.Num("Opacity", 0.35f, 0.1f, 0.8f, 0.05f);

    public static final Module HIT_PARTICLES = new Module("Hit Particles", Module.Category.EFFECTS, true);
    public static final Setting.Mode HP_TYPE = new Setting.Mode("Type",
            "Crit", "Magic", "Heart", "Flame", "Soul", "Totem", "Note", "Cloud", "Happy");
    public static final Setting.Num HP_COUNT = new Setting.Num("Amount", 8f, 1f, 24f, 1f);

    public static final Module HITMARKER = new Module("Hitmarkers", Module.Category.EFFECTS, true);
    public static final Setting.Mode HM_STYLE = new Setting.Mode("Style", "X", "Plus");
    public static final Setting.Num  HM_SIZE  = new Setting.Num("Size", 6f, 3f, 14f, 1f);
    public static final Setting.Mode HM_COLOR = cm("Color", 2);
    public static final Setting.Num  HM_TIME  = new Setting.Num("Duration", 0.35f, 0.1f, 1.0f, 0.05f);

    public static final Module HITBOX = new Module("Hitbox Customizer", Module.Category.EFFECTS, false);
    public static final Setting.Mode HB_TARGETS = new Setting.Mode("Targets", "Players", "Mobs", "All");
    public static final Setting.Mode HB_COLOR = cm("Color", 0);
    public static final Setting.Num  HB_WIDTH = new Setting.Num("Line width", 1.5f, 1f, 4f, 0.5f);
    public static final Setting.Bool HB_FILL  = new Setting.Bool("Fill", false);
    public static final Setting.Num  HB_ALPHA = new Setting.Num("Fill opacity", 0.15f, 0.05f, 0.5f, 0.05f);

    public static final Module JUMP_CIRCLE = new Module("Jump Circle", Module.Category.EFFECTS, true);
    public static final Setting.Mode JC_MODE  = new Setting.Mode("Style", "Ring", "Disc", "Wave");
    public static final Setting.Mode JC_COLOR = cm("Color", 0);
    public static final Setting.Num  JC_SIZE  = new Setting.Num("Size", 1.5f, 0.5f, 3f, 0.1f);
    public static final Setting.Num  JC_TIME  = new Setting.Num("Duration", 0.9f, 0.3f, 2f, 0.1f);

    // ================= RENDER =================
    public static final Module CHINA_HAT = new Module("China Hat", Module.Category.RENDER, true);
    public static final Setting.Mode HAT_COLOR  = cm("Color", 1);
    public static final Setting.Num  HAT_RADIUS = new Setting.Num("Radius", 0.55f, 0.3f, 1.0f, 0.05f);
    public static final Setting.Num  HAT_HEIGHT = new Setting.Num("Height", 0.3f, 0.1f, 0.8f, 0.05f);

    public static final Module BLOCK_OVERLAY = new Module("Block Overlay", Module.Category.RENDER, true);
    public static final Setting.Mode BO_STYLE = new Setting.Mode("Style", "Outline", "Fill", "Both").def(2);
    public static final Setting.Mode BO_COLOR = cm("Color", 0);
    public static final Setting.Num  BO_WIDTH = new Setting.Num("Line width", 2f, 1f, 5f, 0.5f);
    public static final Setting.Num  BO_ALPHA = new Setting.Num("Fill opacity", 0.2f, 0.05f, 0.6f, 0.05f);
    public static final Setting.Bool BO_PULSE = new Setting.Bool("Pulse", true);
    public static final Setting.Bool BO_HIDE  = new Setting.Bool("Hide vanilla", true);

    public static final Module CUSTOM_HAND = new Module("Custom Hand", Module.Category.RENDER, false);
    public static final Setting.Num HAND_X = new Setting.Num("X", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_Y = new Setting.Num("Y", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_Z = new Setting.Num("Z", 0f, -1f, 1f, 0.05f);
    public static final Setting.Num HAND_SCALE = new Setting.Num("Scale", 1f, 0.5f, 1.5f, 0.05f);
    public static final Setting.Num HAND_ROT = new Setting.Num("Rotation", 0f, -90f, 90f, 5f);

    public static final Module ANIMATIONS = new Module("Animations", Module.Category.RENDER, true);
    public static final Setting.Mode ANIM_MODE = new Setting.Mode("Mode",
            "Smooth", "Slash", "Stab", "Chop", "Spin", "Flip", "Wave",
            "Block", "Swank", "Drop", "Shake", "Spiral", "Whip", "Vanilla");
    public static final Setting.Num  ANIM_STRENGTH = new Setting.Num("Strength", 1.0f, 0.5f, 2.0f, 0.1f);
    public static final Setting.Mode ANIM_TARGET = new Setting.Mode("Apply to", "Swords", "Tools", "All items");

    public static final Module CROSSHAIR = new Module("Crosshair", Module.Category.RENDER, true);
    public static final Setting.Mode CH_STYLE = new Setting.Mode("Style", "Cross", "X", "Dot", "Circle", "Square");
    public static final Setting.Num  CH_SIZE  = new Setting.Num("Size", 4f, 1f, 10f, 1f);
    public static final Setting.Num  CH_GAP   = new Setting.Num("Gap", 2f, 0f, 8f, 1f);
    public static final Setting.Num  CH_THICK = new Setting.Num("Thickness", 1f, 1f, 4f, 1f);
    public static final Setting.Bool CH_DYNAMIC = new Setting.Bool("Dynamic", true);
    public static final Setting.Bool CH_OUTLINE = new Setting.Bool("Outline", true);
    public static final Setting.Mode CH_COLOR = cm("Color", 2);

    public static final Module NO_OVERLAY = new Module("No Overlays", Module.Category.RENDER, false);
    public static final Setting.Bool OV_FIRE  = new Setting.Bool("Fire", true);
    public static final Setting.Bool OV_WATER = new Setting.Bool("Water", true);
    public static final Setting.Bool OV_BLOCK = new Setting.Bool("In wall", false);

    // ================= WORLD =================
    public static final Module FULLBRIGHT = new Module("Fullbright", Module.Category.WORLD, false);
    public static final Module ZOOM = new Module("Zoom (hold C)", Module.Category.WORLD, true);
    public static final Setting.Num ZOOM_AMOUNT = new Setting.Num("Amount", 4f, 1.5f, 10f, 0.5f);
    public static final Module TIME = new Module("Time Changer", Module.Category.WORLD, false);
    public static final Setting.Num TIME_VALUE = new Setting.Num("Time", 6000f, 0f, 24000f, 500f);

    // ================= HUD =================
    public static final Module TARGET_HUD = new Module("Target HUD", Module.Category.HUD, true);
    public static final Setting.Mode TH_STYLE = new Setting.Mode("Style", "Modern", "Compact");
    public static final Setting.Mode TH_SHOW  = new Setting.Mode("Show", "Hit + Crosshair", "Hit only", "Crosshair only");

    public static final Module COOLDOWNS = new Module("Cooldowns", Module.Category.HUD, true);
    public static final Setting.Bool CD_ATTACK = new Setting.Bool("Attack bar", true);
    public static final Setting.Bool CD_ITEMS  = new Setting.Bool("Item cooldowns", true);

    public static final Module ARMOR   = new Module("Armor HUD", Module.Category.HUD, true);
    public static final Module POTIONS = new Module("Potion HUD", Module.Category.HUD, true);

    public static final Module DYN_ISLAND = new Module("Dynamic Island", Module.Category.HUD, true);
    public static final Setting.Bool DI_NOTIFS = new Setting.Bool("Notifications", true);
    public static final Setting.Bool DI_TIME   = new Setting.Bool("Show time", true);

    public static final Module FPS_DISPLAY = new Module("FPS Display", Module.Category.HUD, true);
    public static final Setting.Bool FPS_COLOR = new Setting.Bool("Color by value", true);
    public static final Module PING_DISPLAY = new Module("Ping Display", Module.Category.HUD, true);
    public static final Setting.Bool PING_COLOR = new Setting.Bool("Color by value", true);

    public static final Module INFO = new Module("Info", Module.Category.HUD, true);
    public static final Setting.Bool INFO_COORDS = new Setting.Bool("Coordinates", true);
    public static final Setting.Bool INFO_BPS    = new Setting.Bool("Speed (BPS)", true);
    public static final Setting.Bool INFO_DIR    = new Setting.Bool("Direction", true);

    public static final Module WATERMARK = new Module("Watermark", Module.Category.HUD, true);
    public static final Module ARRAYLIST = new Module("ArrayList", Module.Category.HUD, true);

    public static final Module CUSTOM_HUD = new Module("Custom HUD", Module.Category.HUD, true);
    public static final Setting.Mode HUD_STYLE = new Setting.Mode("Style", "Rounded", "Flat", "Glass", "Outline");
    public static final Setting.Num  HUD_RADIUS = new Setting.Num("Radius", 3f, 0f, 8f, 1f);
    public static final Setting.Num  HUD_OPACITY = new Setting.Num("Opacity", 0.82f, 0.2f, 1.0f, 0.05f);
    public static final Setting.Bool HUD_ACCENT = new Setting.Bool("Accent line", true);

    // ================= CLIENT =================
    public static final Module CUSTOM_COLORS = new Module("Custom Colors", Module.Category.CLIENT, true);
    public static final Setting.Mode CC_PRESET = new Setting.Mode("Preset",
            "Purple", "Blue", "Pink", "Green", "Orange", "Cyan", "Custom", "Rainbow");
    public static final Setting.Num CC_1R = new Setting.Num("Color 1  R", 122f, 0f, 255f, 5f);
    public static final Setting.Num CC_1G = new Setting.Num("Color 1  G", 92f, 0f, 255f, 5f);
    public static final Setting.Num CC_1B = new Setting.Num("Color 1  B", 255f, 0f, 255f, 5f);
    public static final Setting.Num CC_2R = new Setting.Num("Color 2  R", 208f, 0f, 255f, 5f);
    public static final Setting.Num CC_2G = new Setting.Num("Color 2  G", 92f, 0f, 255f, 5f);
    public static final Setting.Num CC_2B = new Setting.Num("Color 2  B", 255f, 0f, 255f, 5f);

    public static final Module DRAG_DROP = new Module("Drag & Drop", Module.Category.CLIENT, true);

    public static final Module STREAMER = new Module("Streamer Mode", Module.Category.CLIENT, false);
    public static final Setting.Bool ST_COORDS = new Setting.Bool("Hide coordinates", true);
    public static final Setting.Bool ST_NAME   = new Setting.Bool("Hide my name", true);
    public static final Setting.Bool ST_NICKS  = new Setting.Bool("Hide nicknames", true);
    public static final Setting.Bool ST_F3     = new Setting.Bool("Hide F3 screen", true);

    public static final Module RESOURCE_PACKS = new Module("Resource Packs", Module.Category.CLIENT, true);
    public static final Module CONFIGS = new Module("Configurations", Module.Category.CLIENT, true);
    public static final Setting.Mode CFG_SLOT = new Setting.Mode("Slot", "1", "2", "3", "4", "5");

    public static final List<Module> ALL = Arrays.asList(
            TARGET_ESP, HIT_COLOR, HIT_PARTICLES, HITMARKER, HITBOX, JUMP_CIRCLE,
            CHINA_HAT, BLOCK_OVERLAY, CUSTOM_HAND, ANIMATIONS, CROSSHAIR, NO_OVERLAY,
            FULLBRIGHT, ZOOM, TIME,
            TARGET_HUD, COOLDOWNS, ARMOR, POTIONS, DYN_ISLAND, FPS_DISPLAY, PING_DISPLAY,
            INFO, WATERMARK, ARRAYLIST, CUSTOM_HUD,
            CUSTOM_COLORS, DRAG_DROP, STREAMER, RESOURCE_PACKS, CONFIGS);

    static {
        TARGET_ESP.add(TESP_MODE).add(TESP_COLOR).add(TESP_DUR).add(TESP_FILL);
        HIT_COLOR.add(HC_TARGET).add(HC_STYLE).add(HC_COLOR).add(HC_ALPHA);
        HIT_PARTICLES.add(HP_TYPE).add(HP_COUNT);
        HITMARKER.add(HM_STYLE).add(HM_SIZE).add(HM_COLOR).add(HM_TIME);
        HITBOX.add(HB_TARGETS).add(HB_COLOR).add(HB_WIDTH).add(HB_FILL).add(HB_ALPHA);
        JUMP_CIRCLE.add(JC_MODE).add(JC_COLOR).add(JC_SIZE).add(JC_TIME);

        CHINA_HAT.add(HAT_COLOR).add(HAT_RADIUS).add(HAT_HEIGHT);
        BLOCK_OVERLAY.add(BO_STYLE).add(BO_COLOR).add(BO_WIDTH).add(BO_ALPHA).add(BO_PULSE).add(BO_HIDE);
        CUSTOM_HAND.add(HAND_X).add(HAND_Y).add(HAND_Z).add(HAND_SCALE).add(HAND_ROT);
        ANIMATIONS.add(ANIM_MODE).add(ANIM_STRENGTH).add(ANIM_TARGET);
        CROSSHAIR.add(CH_STYLE).add(CH_SIZE).add(CH_GAP).add(CH_THICK).add(CH_DYNAMIC).add(CH_OUTLINE).add(CH_COLOR);
        NO_OVERLAY.add(OV_FIRE).add(OV_WATER).add(OV_BLOCK);

        ZOOM.add(ZOOM_AMOUNT);
        TIME.add(TIME_VALUE);

        TARGET_HUD.add(TH_STYLE).add(TH_SHOW);
        COOLDOWNS.add(CD_ATTACK).add(CD_ITEMS);
        DYN_ISLAND.add(DI_NOTIFS).add(DI_TIME);
        FPS_DISPLAY.add(FPS_COLOR);
        PING_DISPLAY.add(PING_COLOR);
        INFO.add(INFO_COORDS).add(INFO_BPS).add(INFO_DIR);
        CUSTOM_HUD.add(HUD_STYLE).add(HUD_RADIUS).add(HUD_OPACITY).add(HUD_ACCENT).always();

        CUSTOM_COLORS.add(CC_PRESET).add(CC_1R).add(CC_1G).add(CC_1B).add(CC_2R).add(CC_2G).add(CC_2B).always();
        STREAMER.add(ST_COORDS).add(ST_NAME).add(ST_NICKS).add(ST_F3);

        RESOURCE_PACKS
                .add(new Setting.Action("Open pack folder", Actions::openPackFolder))
                .add(new Setting.Action("Open options menu", Actions::openOptions))
                .always();
        CONFIGS.add(CFG_SLOT)
                .add(new Setting.Action("Save to slot", Actions::cfgSave))
                .add(new Setting.Action("Load from slot", Actions::cfgLoad))
                .add(new Setting.Action("Reset to default", Actions::cfgReset))
                .always();
    }

    public static List<Module> of(Module.Category c) {
        List<Module> l = new ArrayList<>();
        for (Module m : ALL) if (m.category == c) l.add(m);
        return l;
    }

    public static String suffix(Module m) {
        if (m == ANIMATIONS) return ANIM_MODE.get();
        if (m == TARGET_ESP) return TESP_MODE.get();
        if (m == CROSSHAIR) return CH_STYLE.get();
        if (m == JUMP_CIRCLE) return JC_MODE.get();
        if (m == HIT_PARTICLES) return HP_TYPE.get();
        return null;
    }
}
