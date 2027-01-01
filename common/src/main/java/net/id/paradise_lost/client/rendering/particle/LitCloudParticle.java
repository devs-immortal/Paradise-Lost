package net.id.paradise_lost.client.rendering.particle;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.SpriteSet;
import net.minecraft.client.particle.TextureSheetParticle;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public class LitCloudParticle extends TextureSheetParticle {
    private final SpriteSet spriteProvider;

    LitCloudParticle(ClientLevel world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, SpriteSet spriteProvider) {
        super(world, x, y, z, 0.0, 0.0, 0.0);
        friction = 0.96F;
        this.spriteProvider = spriteProvider;
        xd *= 0.10000000149011612;
        yd *= 0.10000000149011612;
        zd *= 0.10000000149011612;
        xd += velocityX;
        yd += velocityY;
        zd += velocityZ;
        float g = 1.0F - (float) (Math.random() * 0.30000001192092896);
        rCol = g;
        gCol = g;
        bCol = g;
        quadSize *= 1.875F;
        int i = (int) (8.0 / (Math.random() * 0.8 + 0.3));
        lifetime = (int) Math.max((float) i * 2.5F, 1.0F);
        hasPhysics = false;
        setSpriteFromAge(spriteProvider);
    }

    public ParticleRenderType getRenderType() {
        return ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
    }

    public float getQuadSize(float tickDelta) {
        return quadSize * Mth.clamp(((float) age + tickDelta) / (float) lifetime * 32.0F, 0.0F, 1.0F);
    }

    public void tick() {
        super.tick();
        if (!removed) {
            setSpriteFromAge(spriteProvider);
            Player playerEntity = level.getNearestPlayer(x, y, z, 2.0, false);
            if (playerEntity != null) {
                double d = playerEntity.getY();
                if (y > d) {
                    y += (d - y) * 0.2;
                    yd += (playerEntity.getDeltaMovement().y - yd) * 0.2;
                    setPos(x, y, z);
                }
            }
        }

    }

    @Override
    public int getLightColor(float tint) {
        return 240;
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
            return new LitCloudParticle(clientWorld, d, e, f, g, h, i, this.spriteProvider);
        }
    }
}
