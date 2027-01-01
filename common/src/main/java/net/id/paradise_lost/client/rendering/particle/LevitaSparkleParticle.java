package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import org.jetbrains.annotations.NotNull;

import java.util.SplittableRandom;

public class LevitaSparkleParticle extends TextureSheetParticle {

    private static final SplittableRandom random = new SplittableRandom();
    private final SpriteSet sprites;
    private final float polarity;

    protected LevitaSparkleParticle(ClientLevel level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, SpriteSet sprites) {
        super(level, x, y, z);
        this.sprites = sprites;
        lifetime = 12;
        gravity = -random.nextFloat(0.002F, 0.004F);
        xd = xSpeed;
        yd = ySpeed;
        zd = zSpeed;
        polarity = random.nextBoolean() ? 0.01F : -0.01F;
        //this.roll = random.nextFloat();
        setSpriteFromAge(sprites);
    }

    @Override
    public void tick() {
        xo = x;
        yo = y;
        zo = z;
        if (age++ >= lifetime) {
            remove();
        } else {
            yd = yd - (double) gravity;
            roll += polarity;
            move(xd, yd, zd);
            setSpriteFromAge(sprites);
        }
    }

    @Override
    public int getLightColor(float tint) {
        return 240;
    }

    @Override
    public @NotNull ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_OPAQUE;
    }

    public record DefaultFactory(SpriteSet spriteProvider) implements ParticleProvider<SimpleParticleType> {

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
            return new LevitaSparkleParticle(clientWorld, d, e, f, g, h, i, spriteProvider);
        }
    }

}
