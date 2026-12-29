package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;

public class CherineFlameParticle extends RisingParticle {
    CherineFlameParticle(ClientLevel clientWorld, double d, double e, double f, double g, double h, double i) {
        super(clientWorld, d, e, f, g, h, i);
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    @Override
    public void move(double dx, double dy, double dz) {
        setBoundingBox(getBoundingBox().move(dx, dy, dz));
        setLocationFromBoundingbox();
    }

    @Override
    public float getQuadSize(float tickDelta) {
        float f = ((float) age + tickDelta) / (float) lifetime;
        return quadSize * (1.0F - f * f * 0.5F);
    }

    @Override
    public int getLightColor(float tint) {
        float f = ((float) age + tint) / (float) lifetime;
        f = Mth.clamp(f, 0.0F, 1.0F);
        int i = super.getLightColor(tint);
        int j = i & 255;
        int k = i >> 16 & 255;
        j += (int) (f * 15.0F * 16.0F);
        if (j > 240) {
            j = 240;
        }

        return j | k << 16;
    }

    public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteProvider;

        public DefaultFactory(SpriteSet spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

        @Override
        public Particle createParticle(
            SimpleParticleType defaultParticleType,
            ClientLevel clientWorld,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i
        ) {
            CherineFlameParticle flameParticle = new CherineFlameParticle(clientWorld, d, e, f, g, h, i);
            flameParticle.pickSprite(spriteProvider);
            return flameParticle;
        }
    }
}
