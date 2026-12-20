package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.BlockRayTraceResult;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.shapes.VoxelShape;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.block.BlockState;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

public class WorldEffects {
    private static final List<double[]> JUMPS = new ArrayList<>();

    public static void addJump(double x, double y, double z) {
        if (!ModuleManager.JUMP_CIRCLE.enabled) return;
        JUMPS.add(new double[]{x, y, z, System.currentTimeMillis()});
        if (JUMPS.size() > 12) JUMPS.remove(0);
    }

    private static AxisAlignedBB bbOf(Entity e, float pt, Vector3d cam) {
        double ix = MathHelper.lerp(pt, e.xo, e.getX());
        double iy = MathHelper.lerp(pt, e.yo, e.getY());
        double iz = MathHelper.lerp(pt, e.zo, e.getZ());
        return e.getBoundingBox().move(ix - e.getX() - cam.x, iy - e.getY() - cam.y, iz - e.getZ() - cam.z);
    }

    public static void render(MatrixStack ms, float pt) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        Matrix4f m = ms.last().pose();

        WorldDraw.begin();
        blockOverlay(m, cam, mc);
        hitbox(m, pt, cam, mc);
        hitColor(m, pt, cam, mc);
        targetEsp(m, pt, cam, mc);
        jumpCircles(m, cam);
        WorldDraw.end();
    }

    // ---------------- Block Overlay ----------------
    private static void blockOverlay(Matrix4f m, Vector3d cam, Minecraft mc) {
        Module mod = ModuleManager.BLOCK_OVERLAY;
        if (mod.anim < 0.01f) return;
        RayTraceResult hr = mc.hitResult;
        if (hr == null || hr.getType() != RayTraceResult.Type.BLOCK) return;

        BlockPos pos = ((BlockRayTraceResult) hr).getBlockPos();
        BlockState st = mc.level.getBlockState(pos);
        VoxelShape sh = st.getShape(mc.level, pos);
        AxisAlignedBB bb = sh.isEmpty() ? new AxisAlignedBB(0, 0, 0, 1, 1, 1) : sh.bounds();
        bb = bb.move(pos.getX() - cam.x, pos.getY() - cam.y, pos.getZ() - cam.z).inflate(0.002);

        float pulse = ModuleManager.BO_PULSE.value
                ? 0.75f + 0.25f * (float) Math.sin(System.currentTimeMillis() / 250.0) : 1f;
        int col = Render2D.pick(ModuleManager.BO_COLOR.index, 0f);
        int style = ModuleManager.BO_STYLE.index; // 0 outline, 1 fill, 2 both
        if (style != 0) WorldDraw.boxFill(m, bb, Render2D.alpha(col, ModuleManager.BO_ALPHA.value * pulse * mod.anim));
        if (style != 1) WorldDraw.boxLines(m, bb, Render2D.alpha(col, 0.95f * pulse * mod.anim), ModuleManager.BO_WIDTH.value);
    }

    // ---------------- Hitbox Customizer (только отрисовка) ----------------
    private static void hitbox(Matrix4f m, float pt, Vector3d cam, Minecraft mc) {
        Module mod = ModuleManager.HITBOX;
        if (mod.anim < 0.01f) return;
        int tg = ModuleManager.HB_TARGETS.index;
        int col = Render2D.pick(ModuleManager.HB_COLOR.index, 0f);

        for (Entity e : mc.level.entitiesForRendering()) {
            if (e == mc.player || !(e instanceof LivingEntity) || !e.isAlive()) continue;
            if (tg == 0 && !(e instanceof PlayerEntity)) continue;
            if (tg == 1 && !(e instanceof MobEntity)) continue;
            if (mc.player.distanceToSqr(e) > 4096) continue;

            AxisAlignedBB bb = bbOf(e, pt, cam);
            if (ModuleManager.HB_FILL.value)
                WorldDraw.boxFill(m, bb, Render2D.alpha(col, ModuleManager.HB_ALPHA.value * mod.anim));
            WorldDraw.boxLines(m, bb, Render2D.alpha(col, 0.9f * mod.anim), ModuleManager.HB_WIDTH.value);
        }
    }

    // ---------------- Hit Color ----------------
    private static void hitColor(Matrix4f m, float pt, Vector3d cam, Minecraft mc) {
        Module mod = ModuleManager.HIT_COLOR;
        if (mod.anim < 0.01f) return;
        int tg = ModuleManager.HC_TARGET.index;
        int style = ModuleManager.HC_STYLE.index; // 0 fill, 1 outline, 2 both
        int col = Render2D.pick(ModuleManager.HC_COLOR.index, 0f);

        for (Entity e : mc.level.entitiesForRendering()) {
            if (!(e instanceof LivingEntity) || e == mc.player) continue;
            LivingEntity le = (LivingEntity) e;
            if (le.hurtTime <= 0) continue;
            if (tg == 0 && e != Combat.target) continue;
            if (tg == 1 && !(e instanceof PlayerEntity)) continue;

            float a = ModuleManager.HC_ALPHA.value * (le.hurtTime / 10f) * mod.anim;
            AxisAlignedBB bb = bbOf(e, pt, cam).inflate(0.02);
            if (style != 1) WorldDraw.boxFill(m, bb, Render2D.alpha(col, a));
            if (style != 0) WorldDraw.boxLines(m, bb, Render2D.alpha(col, Math.min(1f, a * 2.5f)), 2f);
        }
    }

    // ---------------- Target ESP ----------------
    private static void targetEsp(Matrix4f m, float pt, Vector3d cam, Minecraft mc) {
        Module mod = ModuleManager.TARGET_ESP;
        if (mod.anim < 0.01f) return;
        Entity t = Combat.target;
        float dur = ModuleManager.TESP_DUR.value * 1000f;
        long age = System.currentTimeMillis() - Combat.hitTime;
        if (t == null || t == mc.player || !t.isAlive() || age > dur) return;

        float fade = Math.min(1f, (dur - age) / 500f) * mod.anim;
        AxisAlignedBB bb = bbOf(t, pt, cam);
        int ci = ModuleManager.TESP_COLOR.index;
        int mode = ModuleManager.TESP_MODE.index;
        double cx = (bb.minX + bb.maxX) / 2, cz = (bb.minZ + bb.maxZ) / 2;
        double height = bb.maxY - bb.minY;
        long now = System.currentTimeMillis();

        if (mode == 0) { // Ring: бегает вверх-вниз
            double w = (bb.maxX - bb.minX) * 0.75 + 0.15;
            double ph = (now % 1600L) / 1600.0 * Math.PI * 2;
            for (int i = 0; i < 4; i++) {
                double yy = bb.minY + height * (0.5 + 0.5 * Math.sin(ph - i * 0.22));
                int c = Render2D.alpha(Render2D.pick(ci, i * 0.05f), fade * (1f - i * 0.25f));
                WorldDraw.ring(m, cx, yy, cz, w - 0.05, w, 36, c);
            }
        } else if (mode == 1) { // Box
            AxisAlignedBB b2 = bb.inflate(0.03);
            int col = Render2D.pick(ci, 0f);
            if (ModuleManager.TESP_FILL.value) WorldDraw.boxFill(m, b2, Render2D.alpha(col, 0.18f * fade));
            WorldDraw.boxLines(m, b2, Render2D.alpha(col, 0.95f * fade), 2f);
        } else { // Marker над головой
            double rot = (now % 2000L) / 2000.0 * 360.0;
            double bob = Math.sin(now / 300.0) * 0.05;
            int c = Render2D.alpha(Render2D.pick(ci, 0f), fade);
            WorldDraw.marker(m, cx, bb.maxY + 0.35 + bob, cz, 0.18, 0.3, rot, c);
        }
    }

    // ---------------- Jump Circle ----------------
    private static void jumpCircles(Matrix4f m, Vector3d cam) {
        if (JUMPS.isEmpty()) return;
        float dur = ModuleManager.JC_TIME.value * 1000f;
        float size = ModuleManager.JC_SIZE.value;
        int mode = ModuleManager.JC_MODE.index;
        int ci = ModuleManager.JC_COLOR.index;
        long now = System.currentTimeMillis();

        Iterator<double[]> it = JUMPS.iterator();
        while (it.hasNext()) {
            double[] j = it.next();
            float t = (float) ((now - (long) j[3]) / dur);
            if (t >= 1f) { it.remove(); continue; }
            float e = Ease.outCubic(t);
            double x = j[0] - cam.x, y = j[1] - cam.y, z = j[2] - cam.z;
            float a = (1f - t) * ModuleManager.JUMP_CIRCLE.anim;
            int col = Render2D.pick(ci, t);

            if (mode == 0) {
                double r = size * e;
                WorldDraw.ring(m, x, y, z, Math.max(0, r - 0.07), r, 40, Render2D.alpha(col, a * 0.9f));
            } else if (mode == 1) {
                double r = size * e;
                WorldDraw.disc(m, x, y, z, r, 40, Render2D.alpha(col, a * 0.05f), Render2D.alpha(col, a * 0.55f));
            } else {
                double r1 = size * e;
                double r2 = size * Ease.outCubic(Math.max(0f, t - 0.15f) / 0.85f) * 0.7;
                WorldDraw.ring(m, x, y, z, Math.max(0, r1 - 0.06), r1, 40, Render2D.alpha(col, a * 0.9f));
                if (r2 > 0.05) WorldDraw.ring(m, x, y, z, Math.max(0, r2 - 0.05), r2, 40, Render2D.alpha(col, a * 0.6f));
            }
        }
    }
}
