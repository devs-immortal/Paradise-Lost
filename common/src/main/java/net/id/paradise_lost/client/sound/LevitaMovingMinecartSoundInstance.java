package net.id.paradise_lost.client.sound;

import net.id.paradise_lost.util.ParadiseLostSoundEvents;
import net.id.paradise_lost.util.minecart.MinecartFloatStateHelper;
import net.id.paradise_lost.util.minecart.MinecartRailLocatorHelper;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.vehicle.AbstractMinecart;

public class LevitaMovingMinecartSoundInstance extends AbstractTickableSoundInstance {
    private final AbstractMinecart minecart;
    private float distance = 0.0F;

    public LevitaMovingMinecartSoundInstance(AbstractMinecart minecart, boolean inside) {
        super(
            inside ? ParadiseLostSoundEvents.ENTITY_MINECART_INSIDE_LEVITATING : ParadiseLostSoundEvents.ENTITY_MINECART_ROLLING_LEVITATING,
            SoundSource.NEUTRAL,
            SoundInstance.createUnseededRandom()
        );
        this.minecart = minecart;
        looping = true;
        delay = 0;
        volume = 0.0F;
        x = ((float) minecart.getX());
        y = ((float) minecart.getY());
        z = ((float) minecart.getZ());
    }

    @Override
    public boolean canPlaySound() {
        return !minecart.isSilent();
    }

    @Override
    public boolean canStartSilent() {
        return true;
    }

    @Override
    public void tick() {
        if (minecart.isRemoved()) {
            stop();
        } else {
            x = minecart.getX();
            y = minecart.getY();
            z = minecart.getZ();
            float f = (float) minecart.getDeltaMovement().horizontalDistance();
            if (f >= 0.01F && minecart.level().tickRateManager().runsNormally() && MinecartFloatStateHelper.isFloating(minecart)
                    && !MinecartRailLocatorHelper.isCartOnRail(minecart)) {
                distance = Mth.clamp(distance + 0.0025F, 0.0F, 1.0F);
                volume = Mth.lerp(Mth.clamp(f, 0.0F, 0.5F), 0.0F, 0.7F);
            } else {
                distance = 0.0F;
                volume = 0.0F;
            }
        }
    }

}
