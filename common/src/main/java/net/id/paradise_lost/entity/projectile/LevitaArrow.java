package net.id.paradise_lost.entity.projectile;

import net.id.paradise_lost.particle.ParadiseLostParticleTypes;
import net.id.paradise_lost.registry.EntityRegistry;
import net.id.paradise_lost.registry.ItemRegistry;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

public class LevitaArrow extends AbstractArrow {
    private static final double CRIT_BURST_RADIUS = 1.5;
    private static final int CRIT_BURST_PARTICLES = 16;

    public LevitaArrow(EntityType<? extends LevitaArrow> entityType, Level world) {
        super(entityType, world);
    }

    public LevitaArrow(Level world, double x, double y, double z, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        super(EntityRegistry.LEVITA_ARROW.get(), x, y, z, world, pickupItemStack, firedFromWeapon);
    }

    public LevitaArrow(Level world, LivingEntity owner, ItemStack pickupItemStack, ItemStack firedFromWeapon) {
        super(EntityRegistry.LEVITA_ARROW.get(), owner, world, pickupItemStack, firedFromWeapon);
    }

    @Override
    public void tick() {
        super.tick();
        if (!inGround && level().isClientSide) {
            level().addParticle(ParadiseLostParticleTypes.LEVITA_SPARKLE, getX(), getY(), getZ(), 0.0, 0.0, 0.0);
        }
    }

    private void impact(Vec3 pos, Entity hitEntity, double speed) {
        if (!(level() instanceof ServerLevel server)) {
            return;
        }
        server.sendParticles(ParadiseLostParticleTypes.LEVITA_BURST, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
        double spread = CRIT_BURST_RADIUS * 0.45;
        server.sendParticles(ParticleTypes.POOF, pos.x, pos.y, pos.z, CRIT_BURST_PARTICLES, spread, spread, spread, 0.0);
        Entity owner = getOwner();
        AABB area = new AABB(pos, pos).inflate(CRIT_BURST_RADIUS);
        var source = damageSources().arrow(this, owner == null ? this : owner);
        ItemStack weapon = getWeaponItem();
        double radiusSqr = CRIT_BURST_RADIUS * CRIT_BURST_RADIUS;
        for (Entity entity : server.getEntities(
            this,
            area,
            candidate -> candidate != hitEntity
                    && candidate.canBeHitByProjectile()
                    && (owner == null || !owner.isPassengerOfSameVehicle(candidate))
        )) {
            if (entity.getBoundingBox().distanceToSqr(pos) > radiusSqr || Explosion.getSeenPercent(pos, entity) == 0.0F) {
                continue;
            }
            double damage = getBaseDamage();
            if (weapon != null) {
                damage = EnchantmentHelper.modifyDamage(server, weapon, entity, source, (float) damage);
            }
            float regularHit = Mth.ceil(Mth.clamp(speed * damage, 0.0, Integer.MAX_VALUE));
            if (regularHit > 0.0F) {
                entity.hurt(source, regularHit * 0.5F);
            }
        }
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        boolean crit = isCritArrow();
        double speed = getDeltaMovement().length();
        Entity hitEntity = result.getEntity();
        Vec3 hitPos = null;
        if (crit) {
            AABB hitBox = hitEntity.getBoundingBox().inflate(0.3);
            Vec3 start = position();
            hitPos = hitBox.contains(start)
                    ? start
                    : hitBox.clip(start, start.add(getDeltaMovement())).orElseGet(() -> hitEntity.getBoundingBox().getCenter());
        }
        super.onHitEntity(result);
        if (getPierceLevel() <= 0) {
            setCritArrow(false);
        }
        if (crit && (getPierceLevel() <= 0 || !isRemoved())) {
            impact(hitPos, hitEntity, speed);
        }
    }

    @Override
    protected void onHitBlock(@NotNull BlockHitResult result) {
        if (isCritArrow()) {
            Vec3 pos = result.getLocation().add(Vec3.atLowerCornerOf(result.getDirection().getNormal()).scale(0.05));
            impact(pos, null, getDeltaMovement().length());
        }
        super.onHitBlock(result);
    }

    @Override
    protected double getDefaultGravity() {
        return -super.getDefaultGravity();
    }

    @Override
    protected ItemStack getDefaultPickupItem() {
        return new ItemStack(ItemRegistry.LEVITA_ARROW.get());
    }
}
