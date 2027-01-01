package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.HugeExplosionParticle;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

public class LevitaBurstParticle extends HugeExplosionParticle {
    protected LevitaBurstParticle(ClientLevel level, double x, double y, double z, double quadSizeMultiplier, SpriteSet sprites) {
        super(level, x, y, z, quadSizeMultiplier, sprites);
        lifetime = 6;
    }

    @Override
    public int getLightColor(float tint) {
        return 240;
    }

    public record DefaultFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {
        @Override
        public Particle createParticle(
            SimpleParticleType simpleParticleType,
            ClientLevel clientWorld,
            double d,
            double e,
            double f,
            double g,
            double h,
            double i
        ) {
            return new LevitaBurstParticle(clientWorld, d, e, f, g, spriteProvider);
        }
    }
}
