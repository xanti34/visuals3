package visuals;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.vector.Vector3f;

/** 14 режимов. Накладываются поверх ванильного взмаха. k = Strength. */
public class SwordAnim {
    private static void rx(MatrixStack m, float d) { m.mulPose(Vector3f.XP.rotationDegrees(d)); }
    private static void ry(MatrixStack m, float d) { m.mulPose(Vector3f.YP.rotationDegrees(d)); }
    private static void rz(MatrixStack m, float d) { m.mulPose(Vector3f.ZP.rotationDegrees(d)); }

    public static void apply(MatrixStack m, float swing, float k, int mode) {
        float pi = (float) Math.PI;
        float s  = MathHelper.sin(swing * pi);
        float s2 = MathHelper.sin(MathHelper.sqrt(swing) * pi);
        float w  = MathHelper.sin(swing * pi * 2f);

        switch (mode) {
            case 0: // Smooth
                m.translate(0, -0.1 * s * k, -0.2 * s2 * k);
                rx(m, -60f * s * k); rz(m, 25f * s * k);
                break;
            case 1: // Slash
                m.translate(0.15 * s * k, 0, 0);
                rz(m, -70f * s * k); ry(m, 35f * s * k); rx(m, -20f * s * k);
                break;
            case 2: // Stab
                m.translate(0, 0.05 * s * k, -0.9 * s2 * k);
                rx(m, 12f * s * k);
                break;
            case 3: // Chop
                m.translate(0, -0.15 * s * k, 0);
                rx(m, -95f * s * k);
                break;
            case 4: // Spin
                rz(m, 360f * swing * k);
                break;
            case 5: // Flip
                rx(m, -360f * swing * k);
                break;
            case 6: // Wave
                m.translate(0.35 * w * k, 0, 0);
                rz(m, 25f * w * k);
                break;
            case 7: // Block
                m.translate(0.15 * s * k, -0.15 * s * k, -0.1 * s * k);
                ry(m, -45f * s * k); rx(m, -25f * s * k); rz(m, 20f * s * k);
                break;
            case 8: // Swank
                m.translate(0, -0.1 * s * k, 0);
                rz(m, 50f * s2 * k); rx(m, -70f * s * k);
                break;
            case 9: // Drop
                m.translate(0, -0.6 * s * k, 0);
                rx(m, 35f * s * k);
                break;
            case 10: { // Shake
                float j = MathHelper.sin(swing * 60f);
                float c = MathHelper.cos(swing * 50f);
                m.translate(0.04 * j * s * k, 0.04 * c * s * k, 0);
                rz(m, 8f * j * s * k);
                break;
            }
            case 11: // Spiral
                m.translate(0, 0, -0.25 * s * k);
                ry(m, 360f * swing * k);
                break;
            case 12: // Whip
                rx(m, -30f * s * k); rz(m, -55f * w * k); ry(m, 20f * w * k);
                break;
            default: // Vanilla
                break;
        }
    }
}
