package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.entity.player.ClientPlayerEntity;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Matrix4f;
import net.minecraft.util.math.vector.Vector3d;
import org.lwjgl.opengl.GL11;

public class ChinaHat {
    public static void render(MatrixStack ms, float pt) {
        Module mod = ModuleManager.CHINA_HAT;
        if (mod.anim < 0.01f) return;

        Minecraft mc = Minecraft.getInstance();
        ClientPlayerEntity p = mc.player;
        if (p == null || mc.options.getCameraType().isFirstPerson()) return;

        Vector3d cam = mc.gameRenderer.getMainCamera().getPosition();
        float x = (float) (MathHelper.lerp(pt, p.xo, p.getX()) - cam.x);
        float y = (float) (MathHelper.lerp(pt, p.yo, p.getY()) + p.getBbHeight() + 0.03 - cam.y);
        float z = (float) (MathHelper.lerp(pt, p.zo, p.getZ()) - cam.z);

        Matrix4f mat = ms.last().pose();
        int aEdge = (int) (190 * mod.anim);
        int aTop = (int) (230 * mod.anim);
        float r = ModuleManager.HAT_RADIUS.value * mod.anim;
        float h = ModuleManager.HAT_HEIGHT.value * mod.anim;
        int colorMode = ModuleManager.HAT_COLOR.index;

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableTexture();
        RenderSystem.disableCull();

        Tessellator tess = Tessellator.getInstance();
        BufferBuilder b = tess.getBuilder();
        b.begin(GL11.GL_TRIANGLE_FAN, DefaultVertexFormats.POSITION_COLOR);
        b.vertex(mat, x, y + h, z).color(255, 255, 255, aTop).endVertex();
        for (int i = 0; i <= 360; i += 10) {
            double a = Math.toRadians(i);
            int c = Render2D.pick(colorMode, i / 360f);
            b.vertex(mat, x + (float) Math.cos(a) * r, y, z + (float) Math.sin(a) * r)
                    .color((c >> 16) & 255, (c >> 8) & 255, c & 255, aEdge).endVertex();
        }
        tess.end();

        RenderSystem.enableCull();
        RenderSystem.enableTexture();
        RenderSystem.disableBlend();
    }
}
