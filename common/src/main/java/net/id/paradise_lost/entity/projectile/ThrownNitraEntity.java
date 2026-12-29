package net.id.paradise_lost.entity.projectile;

import net.id.paradise_lost.registry.EntityRegistry;
import net.id.paradise_lost.registry.ItemRegistry;
import net.id.paradise_lost.util.ParadiseLostEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class ThrownNitraEntity extends ThrowableItemProjectile {

    public ThrownNitraEntity(EntityType<? extends ThrownNitraEntity> entityType, Level world) {
        super(entityType, world);
    }

    public ThrownNitraEntity(Level world, LivingEntity owner) {
        super(EntityRegistry.THROWN_NITRA.get(), owner, world);
    }

    protected void onHit(HitResult hitResult) {
        super.onHit(hitResult);
        if (!level().isClientSide) {
            doDamage();
            level().broadcastEntityEvent(this, (byte) 3);
            discard();
        }
    }

    public void handleEntityEvent(byte status) {
        if (status == EntityEvent.DEATH) {
            level().levelEvent(ParadiseLostEvents.NITRA_EXPLODE, blockPosition(), 0);
        }

    }

    private void doDamage() {
        var hit = level().getEntities(this, new AABB(getX() - 1.5, getY() - 1.5, getZ() - 1.5, getX() + 1.5, getY() + 1.5, getZ() + 1.5));
        for (Entity e : hit) {
            if (e.getType() == EntityType.TNT) {
                continue;
            }
            Vec3 diff = position().subtract(e.position()).reverse().normalize();
            e.push(diff.x, diff.y, diff.z);
            e.hurtMarked = true;
            e.hurt(level().damageSources().explosion(this, getOwner()), 4);
        }
    }

    @Override
    public boolean isOnFire() {
        return true;
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    protected Item getDefaultItem() {
        return ItemRegistry.NITRA_BULB.get();
    }
}
