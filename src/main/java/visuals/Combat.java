package visuals;

import net.minecraft.client.Minecraft;
import net.minecraft.entity.Entity;
import net.minecraft.particles.IParticleData;
import net.minecraft.particles.ParticleTypes;

import java.util.Random;

public class Combat {
    public static Entity target;
    public static long hitTime = 0L;
    private static final Random RND = new Random();

    private static final IParticleData[] PARTICLES = {
            ParticleTypes.CRIT, ParticleTypes.ENCHANTED_HIT, ParticleTypes.HEART,
            ParticleTypes.FLAME, ParticleTypes.SOUL_FIRE_FLAME, ParticleTypes.TOTEM_OF_UNDYING,
            ParticleTypes.NOTE, ParticleTypes.CLOUD, ParticleTypes.HAPPY_VILLAGER
    };

    public static void onHit(Entity e) {
        Minecraft mc = Minecraft.getInstance();
        target = e;
        hitTime = System.currentTimeMillis();

        if (ModuleManager.HIT_PARTICLES.enabled && mc.level != null) {
            IParticleData p = PARTICLES[ModuleManager.HP_TYPE.index];
            int n = ModuleManager.HP_COUNT.i();
            for (int i = 0; i < n; i++) {
                double ox = (RND.nextDouble() - 0.5) * e.getBbWidth();
                double oy = RND.nextDouble() * e.getBbHeight();
                double oz = (RND.nextDouble() - 0.5) * e.getBbWidth();
                mc.level.addParticle(p, e.getX() + ox, e.getY() + oy, e.getZ() + oz,
                        (RND.nextDouble() - 0.5) * 0.2, RND.nextDouble() * 0.2, (RND.nextDouble() - 0.5) * 0.2);
            }
        }
        DynamicIsland.push("Hit " + Streamer.other(e.getName().getString()));
    }

    public static boolean targetActive(float seconds) {
        return target != null && target.isAlive() && System.currentTimeMillis() - hitTime < seconds * 1000f;
    }
}
