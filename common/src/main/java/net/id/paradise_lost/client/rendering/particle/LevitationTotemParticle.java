package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SimpleAnimatedParticle;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.core.particles.SimpleParticleType;

public class LevitationTotemParticle extends SimpleAnimatedParticle {
    LevitationTotemParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
        super(world, x, y, z, spriteProvider, 1.25F);
        friction = 0.6F;
        xd = velocityX;
        yd = velocityY;
        zd = velocityZ;
        quadSize *= 0.75F;
        lifetime = 60 + random.nextInt(12);
        setSpriteFromAge(spriteProvider);
        if (random.nextInt(4) == 0) {
            setColor(0.6F + random.nextFloat() * 0.2F, 0.4F + random.nextFloat() * 0.3F, 0.7F + random.nextFloat() * 0.3F);
        } else {
            setColor(0.17F + random.nextFloat() * 0.2F, 0.25F + random.nextFloat() * 0.3F, 0.7F + random.nextFloat() * 0.2F);
        }
    }

    public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet spriteProvider;

        public DefaultFactory(SpriteSet spriteProvider) {
            this.spriteProvider = spriteProvider;
        }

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
            return new LevitationTotemParticle(clientWorld, d, e, f, g, h, i, spriteProvider);
        }
    }
}
