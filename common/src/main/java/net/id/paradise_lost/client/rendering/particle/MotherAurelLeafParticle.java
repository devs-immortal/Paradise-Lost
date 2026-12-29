package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.tags.FluidTags;

import java.util.SplittableRandom;

public class MotherAurelLeafParticle extends TextureSheetParticle {

    private static final SplittableRandom random = new SplittableRandom();
    private final float rotateFactor;
    private final double velocityComposite;
    private final double velocityDown;

    protected MotherAurelLeafParticle(ClientLevel clientWorld, double d, double e, double f, double g, double h, double i, SpriteSet provider) {
        super(clientWorld, d, e, f);
        pickSprite(provider);

        hasPhysics = true;
        gravity = 0.09F;
        lifetime = 1200;

        xd *= 0.325F;
        yd *= 0.0F;
        zd *= 0.325F;

        velocityComposite = g / 50;
        velocityDown = h;

        rotateFactor = ((float) Math.random() - 0.5F) * 0.002F;
        quadSize = (float) (0.06 + (random.nextDouble() / 14));
    }

    public void tick() {
        yd = velocityDown;
        super.tick();
        zd = velocityComposite / 2;
        xd = velocityComposite / 2;
        if (age < 2) {
            yd = 0;
        }
        if (age > lifetime - 1 / 0.06F) {
            if (alpha > 0.06F) {
                alpha -= 0.06F;
            } else {
                remove();
            }
        }
        oRoll = roll;
        if (!onGround && !level.getFluidState(new BlockPos((int) x, (int) y, (int) z)).is(FluidTags.WATER)) {
            roll += (float) (Math.PI * Math.sin(rotateFactor * age) / 2);
        }
        if (level.getFluidState(new BlockPos((int) x, (int) y, (int) z)).is(FluidTags.WATER)) {
            yd = 0;
            gravity = 0;
        } else {
            gravity = 0.1F;
        }
    }

    @Override
    public int getLightColor(float tint) {
        return 200;
    }

    @Override
    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public static class DefaultFactory implements ParticleProvider<SimpleParticleType> {
        private final SpriteSet provider;

        public DefaultFactory(SpriteSet provider) {
            this.provider = provider;
        }

        @Override
        public Particle createParticle(
            SimpleParticleType parameters,
            ClientLevel world,
            double x,
            double y,
            double z,
            double velocityX,
            double velocityY,
            double velocityZ
        ) {
            return new MotherAurelLeafParticle(world, x, y, z, velocityX, velocityY, velocityZ, provider);
        }
    }
}
