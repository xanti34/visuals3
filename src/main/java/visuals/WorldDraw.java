package visuals;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.vector.Matrix4f;
import org.lwjgl.opengl.GL11;

public class WorldDraw {
    public static void begin() {
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
    }

    public static void end() {
        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
        RenderSystem.lineWidth(1f);
    }

    private static void v(BufferBuilder b, Matrix4f m, double x, double y, double z, int c) {
        b.vertex(m, (float) x, (float) y, (float) z)
                .color((c >> 16) & 255, (c >> 8) & 255, c & 255, (c >>> 24) & 255).endVertex();
    }

    private static void edge(BufferBuilder b, Matrix4f m, double x1, double y1, double z1,
                             double x2, double y2, double z2, int c) {
        v(b, m, x1, y1, z1, c);
        v(b, m, x2, y2, z2, c);
    }

    public static void boxLines(Matrix4f m, AxisAlignedBB bb, int c, float width) {
        RenderSystem.lineWidth(width);
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_LINES, DefaultVertexFormats.POSITION_COLOR);
        double x1 = bb.minX, y1 = bb.minY, z1 = bb.minZ, x2 = bb.maxX, y2 = bb.maxY, z2 = bb.maxZ;
        edge(b, m, x1, y1, z1, x2, y1, z1, c); edge(b, m, x2, y1, z1, x2, y1, z2, c);
        edge(b, m, x2, y1, z2, x1, y1, z2, c); edge(b, m, x1, y1, z2, x1, y1, z1, c);
        edge(b, m, x1, y2, z1, x2, y2, z1, c); edge(b, m, x2, y2, z1, x2, y2, z2, c);
        edge(b, m, x2, y2, z2, x1, y2, z2, c); edge(b, m, x1, y2, z2, x1, y2, z1, c);
        edge(b, m, x1, y1, z1, x1, y2, z1, c); edge(b, m, x2, y1, z1, x2, y2, z1, c);
        edge(b, m, x2, y1, z2, x2, y2, z2, c); edge(b, m, x1, y1, z2, x1, y2, z2, c);
        t.end();
    }

    private static void quad(BufferBuilder b, Matrix4f m, int c,
                             double ax, double ay, double az, double bx, double by, double bz,
                             double cx, double cy, double cz, double dx, double dy, double dz) {
        v(b, m, ax, ay, az, c); v(b, m, bx, by, bz, c); v(b, m, cx, cy, cz, c); v(b, m, dx, dy, dz, c);
    }

    public static void boxFill(Matrix4f m, AxisAlignedBB bb, int c) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_QUADS, DefaultVertexFormats.POSITION_COLOR);
        double x1 = bb.minX, y1 = bb.minY, z1 = bb.minZ, x2 = bb.maxX, y2 = bb.maxY, z2 = bb.maxZ;
        quad(b, m, c, x1, y1, z1, x2, y1, z1, x2, y1, z2, x1, y1, z2);
        quad(b, m, c, x1, y2, z1, x1, y2, z2, x2, y2, z2, x2, y2, z1);
        quad(b, m, c, x1, y1, z1, x1, y2, z1, x2, y2, z1, x2, y1, z1);
        quad(b, m, c, x1, y1, z2, x2, y1, z2, x2, y2, z2, x1, y2, z2);
        quad(b, m, c, x1, y1, z1, x1, y1, z2, x1, y2, z2, x1, y2, z1);
        quad(b, m, c, x2, y1, z1, x2, y2, z1, x2, y2, z2, x2, y1, z2);
        t.end();
    }

    /** Плоское кольцо (в плоскости XZ). */
    public static void ring(Matrix4f m, double cx, double cy, double cz, double rIn, double rOut, int segs, int c) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_TRIANGLE_STRIP, DefaultVertexFormats.POSITION_COLOR);
        for (int i = 0; i <= segs; i++) {
            double a = Math.PI * 2 * i / segs;
            double cs = Math.cos(a), sn = Math.sin(a);
            v(b, m, cx + cs * rOut, cy, cz + sn * rOut, c);
            v(b, m, cx + cs * rIn, cy, cz + sn * rIn, c);
        }
        t.end();
    }

    /** Диск: в центре cCenter, по краю cEdge. */
    public static void disc(Matrix4f m, double cx, double cy, double cz, double r, int segs, int cCenter, int cEdge) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        v(b, m, cx, cy, cz, cCenter);
        for (int i = 0; i <= segs; i++) {
            double a = Math.PI * 2 * i / segs;
            v(b, m, cx + Math.cos(a) * r, cy, cz + Math.sin(a) * r, cEdge);
        }
        t.end();
    }

    /** Перевёрнутая пирамидка (острием вниз), вращается на rotDeg. */
    public static void marker(Matrix4f m, double cx, double cy, double cz, double r, double h, double rotDeg, int c) {
        Tessellator t = Tessellator.getInstance();
        BufferBuilder b = t.getBuilder();
        b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        v(b, m, cx, cy, cz, c);
        int dark = (c & 0x00FFFFFF) | (((c >>> 24) / 2) << 24);
        for (int i = 0; i <= 4; i++) {
            double a = Math.toRadians(rotDeg + i * 90.0);
            v(b, m, cx + Math.cos(a) * r, cy + h, cz + Math.sin(a) * r, dark);
        }
        t.end();
    }
}
