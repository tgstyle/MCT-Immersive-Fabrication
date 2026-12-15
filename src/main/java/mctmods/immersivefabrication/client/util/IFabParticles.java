package mctmods.immersivefabrication.client.util;

import com.immersiveconvergence.api.particles.ParticleColoredSmoke;
import net.minecraft.client.Minecraft;
import net.minecraft.world.World;

public final class IFabParticles {
    private static final float HEIGHT_SCALE = 0.7f;

    private IFabParticles() {}

    public static void coloredSmoke(World world, double x, double y, double z, double vx, double vy, double vz, float red, float green, float blue) {
        ParticleColoredSmoke particle = new ParticleColoredSmoke(world, x, y, z, vx, vy, vz, HEIGHT_SCALE);
        particle.setRBGColorF(red, green, blue);
        Minecraft.getMinecraft().effectRenderer.addEffect(particle);
    }
}
