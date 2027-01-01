package net.id.paradise_lost.entity.block;

import net.id.paradise_lost.api.BlockLikeEntity;
import net.id.paradise_lost.api.FloatingBlockHelper;
import net.id.paradise_lost.registry.EntityRegistry;
import net.id.paradise_lost.tag.ParadiseLostBlockTags;
import net.id.paradise_lost.tag.ParadiseLostEntityTypeTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.state.BlockState;

import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Supplier;

public class FloatingBlockEntity extends BlockLikeEntity {
    private Supplier<Boolean> dropState = () -> FloatingBlockHelper.DEFAULT_DROP_STATE.test(this);
    private boolean dropping = false;
    private BiConsumer<Double, Boolean> onEndFloating = (f, b) -> {};
    public double lastYVelocity = 0;

    public FloatingBlockEntity(EntityType<? extends BlockLikeEntity> entityType, Level world) {
        super(entityType, world);
    }

    public FloatingBlockEntity(Level world, double x, double y, double z, BlockState floatingBlockState) {
        super(EntityRegistry.FLOATING_BLOCK.get(), world, x, y, z, floatingBlockState);
        setHurtEntities(floatingBlockState.is(ParadiseLostBlockTags.HURTABLE_FLOATERS));
    }

    public FloatingBlockEntity(Level world, BlockPos pos, BlockState floatingBlockState, boolean partOfSet) {
        super(EntityRegistry.FLOATING_BLOCK.get(), world, pos, floatingBlockState, partOfSet);
        setHurtEntities(floatingBlockState.is(ParadiseLostBlockTags.HURTABLE_FLOATERS));
    }

    @Override
    public void postTickMoveEntities() {
        if (FallingBlock.isFree(blockState))
            return;

        List<Entity> otherEntities = level().getEntities(this, getBoundingBox().minmax(getBoundingBox().move(0, 3 * (yo - getY()), 0)));
        for (Entity entity : otherEntities) {
            if (!(entity instanceof BlockLikeEntity) && !entity.getType().is(ParadiseLostEntityTypeTags.CANNOT_LEVITATE) && !entity.noPhysics && collides) {
                entity.move(MoverType.SHULKER_BOX, getDeltaMovement());
                entity.setOnGround(true);

                entity.setPos(entity.getX(), getBoundingBox().maxY, entity.getZ());
                entity.fallDistance = 0F;
            }
            postTickEntityCollision(entity);
        }
    }

    @Override
    public void postTickMovement() {

        setDeltaMovement(getDeltaMovement().scale(0.98D));

        lastYVelocity = getDeltaMovement().y;

        if (!isNoGravity()) {
            if (!isDropping() && !shouldBeginDropping()) {
                if (isInTag(ParadiseLostBlockTags.FAST_FLOATERS)) {
                    setDeltaMovement(getDeltaMovement().add(0.0D, 0.05D, 0.0D));
                } else {
                    setDeltaMovement(getDeltaMovement().add(0.0D, 0.03D, 0.0D));
                }
            } else {
                setDropping(true);
                setDeltaMovement(getDeltaMovement().add(0.0D, -0.03D, 0.0D));
            }
        }
        move(MoverType.SELF, getDeltaMovement());
    }

    @Override
    public boolean shouldCease() {
        return !level().isClientSide && (super.shouldCease()
                || (onGround() && (isDropping() || getDeltaMovement().y() == 0)
                        || (verticalCollision && !onGround())));
    }

    public Supplier<Boolean> getDropState() {
        return dropState;
    }

    public void setDropState(Supplier<Boolean> supplier) {
        dropState = supplier;
    }

    public boolean shouldBeginDropping() {
        return getDropState().get();
    }

    public boolean isDropping() {
        return dropping;
    }

    public void setDropping(boolean dropping) {
        this.dropping = dropping;
    }

    public BiConsumer<Double, Boolean> getOnEndFloating() {
        return onEndFloating;
    }

    public void setOnEndFloating(BiConsumer<Double, Boolean> consumer) {
        onEndFloating = consumer;
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putBoolean("Dropping", isDropping());
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("Dropping", 99))
            setDropping(compound.getBoolean("Dropping"));
    }

    @Override
    public boolean trySetBlock() {
        if (blockState.is(Blocks.TNT) && Math.abs(lastYVelocity) >= 0.8)
            return false;
        if (super.trySetBlock()) {
            getOnEndFloating().accept(Math.abs(lastYVelocity), true);
            return true;
        }
        return false;
    }

    @Override
    public void breakApart() {
        super.breakApart();
        getOnEndFloating().accept(Math.abs(lastYVelocity), false);
    }

    public boolean isInTag(TagKey<Block> tag) {
        return getBlockState().is(tag) && !partOfSet;
    }

    @Override
    public void alignWith(BlockLikeEntity other, Vec3i offset) {
        super.alignWith(other, offset);
        if (other instanceof FloatingBlockEntity fbe) {
            setDropping(fbe.isDropping());
        }
    }
}
