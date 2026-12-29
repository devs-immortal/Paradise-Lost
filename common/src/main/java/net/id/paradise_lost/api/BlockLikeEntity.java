package net.id.paradise_lost.api;

import net.id.paradise_lost.entity.util.PostTickEntity;
import net.id.paradise_lost.tag.ParadiseLostBlockTags;
import net.minecraft.CrashReportCategory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.*;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.DirectionalPlaceContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.AnvilBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ConcretePowderBlock;
import net.minecraft.world.level.block.Fallable;
import net.minecraft.world.level.block.FallingBlock;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.PointedDripstoneBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;

import java.util.List;

public abstract class BlockLikeEntity extends Entity implements PostTickEntity {
    private static final EntityDataAccessor<BlockPos> ORIGIN = SynchedEntityData.defineId(BlockLikeEntity.class, EntityDataSerializers.BLOCK_POS);
    public int moveTime;
    public boolean dropItem = true;
    protected CompoundTag blockEntityData;
    protected BlockState blockState = Blocks.STONE.defaultBlockState();
    protected boolean canSetBlock = true;
    protected boolean hurtEntities = false;
    protected int fallHurtMax = 40;
    protected float fallHurtAmount = 2.0f;
    protected boolean collides;
    protected boolean partOfSet = false;

    protected BlockLikeEntity(EntityType<? extends BlockLikeEntity> entityType, Level world) {
        super(entityType, world);
        moveTime = 0;
    }

    protected BlockLikeEntity(EntityType<? extends BlockLikeEntity> entityType, Level world, double x, double y, double z, BlockState blockState) {
        this(entityType, world);
        this.blockState = blockState;
        blocksBuilding = true;
        setPos(x, y, z);
        setDeltaMovement(Vec3.ZERO);
        xo = x;
        yo = y;
        zo = z;
        setOrigin(blockPosition());
    }

    protected BlockLikeEntity(EntityType<? extends BlockLikeEntity> entityType, Level world, BlockPos pos, BlockState blockState, boolean partOfSet) {
        this(entityType, world, pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, blockState);
        this.partOfSet = partOfSet;
    }

    @Override
    protected AABB makeBoundingBox() {
        if (entityData == null || blockState == null) {
            return super.makeBoundingBox();
        }
        BlockPos origin = entityData.get(ORIGIN);
        VoxelShape shape = blockState.getCollisionShape(level(), origin);
        if (shape.isEmpty()) {
            collides = false;
            shape = blockState.getShape(level(), origin);
            if (shape.isEmpty()) {
                return super.makeBoundingBox();
            }
        } else {
            collides = true;
        }
        AABB box = shape.bounds();
        return box.move(position().subtract(new Vec3(0.5, 0, 0.5)));
    }

    @Override
    public void tick() {

        if (hurtEntities) {
            double verticalSpeed = Math.abs(getDeltaMovement().y());
            fallHurtAmount = blockState.getBlock().defaultDestroyTime() * (float) verticalSpeed;
            fallHurtMax = Math.max(Math.round(fallHurtAmount), fallHurtMax);
        }
    }

    public abstract void postTickMovement();

    public void postTickEntityCollision(Entity entity) {
        if (blockState.is(ParadiseLostBlockTags.NO_ACTION_FLOATERS))
            return;
        if (!(entity instanceof BlockLikeEntity ble && ble.partOfSet)) {
            if (entity.getY() > getY() + 0.49D)
                blockState.getBlock().stepOn(level(), blockPosition(), blockState, entity);
            blockState.entityInside(level(), blockPosition(), entity);
        }
    }

    public boolean shouldCease() {
        if (level().isClientSide)
            return false;

        BlockPos blockPos = blockPosition();
        boolean isConcrete = blockState.getBlock() instanceof ConcretePowderBlock;

        if (isConcrete && level().getFluidState(blockPos).is(FluidTags.WATER)) {
            return true;
        }

        double speed = getDeltaMovement().lengthSqr();

        if (isConcrete && speed > 1.0D) {
            BlockHitResult blockHitResult = level().clip(
                new ClipContext(
                    new Vec3(xo, yo, zo),
                    new Vec3(getX(), getY(), getZ()),
                    ClipContext.Block.COLLIDER,
                    ClipContext.Fluid.SOURCE_ONLY,
                    this
                )
            );

            if (blockHitResult.getType() != HitResult.Type.MISS
                    && level().getFluidState(blockHitResult.getBlockPos()).is(FluidTags.WATER)) {
                return true;
            }
        }

        return moveTime > 100 && (blockPos.getY() < level().getMinBuildHeight() || blockPos.getY() > level().getMaxBuildHeight());
    }

    public void incubus_Concern$postTick() {
        if (blockState.isAir()) {
            discard();
            return;
        }

        xo = getX();
        yo = getY();
        zo = getZ();

        if (moveTime++ == 0) {
            BlockPos blockPos = blockPosition();
            Block block = blockState.getBlock();
            if (level().getBlockState(blockPos).is(block)) {
                level().removeBlock(blockPos, false);
            } else if (!level().isClientSide && !partOfSet) {
                discard();
                return;
            }
        }

        postTickMovement();

        postTickMoveEntities();

        if (shouldCease())
            cease();
    }

    public void postTickMoveEntities() {
        if (FallingBlock.isFree(blockState))
            return;

        List<Entity> otherEntities = level().getEntities(this, getBoundingBox().minmax(getBoundingBox().move(0, 0.5, 0)));
        for (var entity : otherEntities) {
            if (!(entity instanceof BlockLikeEntity) && !entity.noPhysics && collides) {
                entity.move(MoverType.SHULKER_BOX, getDeltaMovement());
                entity.setOnGround(true);

                if (!entity.getBoundingBox().move(entity.getDeltaMovement().scale(2)).intersects(
                    getBoundingBox().move(getDeltaMovement().scale(2))
                )) {
                    entity.setDeltaMovement(entity.getDeltaMovement().add(getDeltaMovement()));
                }
            }
            postTickEntityCollision(entity);
        }
    }

    @Override
    public boolean causeFallDamage(float distance, float multiplier, DamageSource damageSource) {
        boolean flagDripstone = blockState.is(Blocks.POINTED_DRIPSTONE) && blockState.getValue(PointedDripstoneBlock.TIP_DIRECTION) == Direction.DOWN;

        int i = flagDripstone ? Mth.ceil(distance - 2.0F) : Mth.ceil(distance - 1.0F);
        if (!(hurtEntities || flagDripstone) || i <= 0) {
            return false;
        }

        DamageSource damageSource2 = blockState.getBlock() instanceof Fallable fallable
                ? fallable.getFallDamageSource(this)
                : level().damageSources().fallingBlock(this);
        float f = Math.min(Mth.floor((float) i * (flagDripstone ? 6 : fallHurtAmount)), fallHurtMax);

        level().getEntities(this, getBoundingBox().minmax(getBoundingBox().move(0, 1 + -2 * getDeltaMovement().y(), 0)))
                .forEach(entity -> entity.hurt(damageSource2, f));

        if (blockState.is(BlockTags.ANVIL) && f > 0.0F && random.nextFloat() < 0.05F + i * 0.05F) {
            BlockState blockstate = AnvilBlock.damage(blockState);
            if (blockstate == null) {
                canSetBlock = false;
            } else
                blockState = blockstate;
        }
        return false;
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag compound) {
        compound.put("BlockState", NbtUtils.writeBlockState(blockState));
        compound.putInt("Time", moveTime);
        compound.putBoolean("DropItem", dropItem);
        compound.putBoolean("HurtEntities", hurtEntities);
        compound.putFloat("FallHurtAmount", fallHurtAmount);
        compound.putInt("FallHurtMax", fallHurtMax);
        if (blockEntityData != null) {
            compound.put("TileEntityData", blockEntityData);
        }
    }

    @Override
    protected void readAdditionalSaveData(CompoundTag compound) {
        blockState = NbtUtils.readBlockState(level().holderLookup(Registries.BLOCK), compound.getCompound("BlockState"));
        moveTime = compound.getInt("Time");
        if (compound.contains("HurtEntities", 99)) {
            hurtEntities = compound.getBoolean("HurtEntities");
            fallHurtAmount = compound.getFloat("FallHurtAmount");
            fallHurtMax = compound.getInt("FallHurtMax");
        } else if (blockState.is(BlockTags.ANVIL)) {
            hurtEntities = true;
        }

        if (compound.contains("DropItem", 99))
            dropItem = compound.getBoolean("DropItem");

        if (compound.contains("TileEntityData", 10))
            blockEntityData = compound.getCompound("TileEntityData");

        if (blockState.isAir())
            blockState = Blocks.STONE.defaultBlockState();
    }

    public Level getWorldObj() {
        return level();
    }

    @Override
    public boolean displayFireAnimation() {
        return false;
    }

    @Override
    public void fillCrashReportCategory(CrashReportCategory section) {
        super.fillCrashReportCategory(section);
        section.setDetail("Imitating BlockState", blockState.toString());
    }

    public BlockState getBlockState() {
        return blockState;
    }

    public void setHurtEntities(boolean hurtEntities) {
        this.hurtEntities = hurtEntities;
    }

    public void cease() {
        if (isRemoved()) {
            return;
        }
        BlockPos pos = blockPosition();
        BlockState state = level().getBlockState(pos);

        if (state.is(Blocks.MOVING_PISTON)) {
            setDeltaMovement(getDeltaMovement().multiply(0.7, 0.5, 0.7));
            return;
        }
        if (!trySetBlock()) {
            breakApart();
        }
    }

    public boolean trySetBlock() {
        //get blockpos & blockstate
        BlockPos blockPos = blockPosition();
        BlockState blockState = level().getBlockState(blockPos);
        //if this block could be placed from above at its current location
        boolean canReplace = blockState.canBeReplaced(new DirectionalPlaceContext(level(), blockPos, Direction.UP, ItemStack.EMPTY, Direction.DOWN));
        // if this spot is a spot that won't kill the block (crops on stone)
        boolean canPlace = this.blockState.canSurvive(level(), blockPos);

        //if none are true, return false
        if (!canSetBlock || !canPlace || !canReplace)
            return false;

        //waterlogging logic
        if (this.blockState.hasProperty(BlockStateProperties.WATERLOGGED)) {
            boolean water = level().getFluidState(blockPos).getType() == Fluids.WATER;
            this.blockState = this.blockState.setValue(BlockStateProperties.WATERLOGGED, water);
        }

        //if this can place a block, delete the entity
        if (level().setBlock(blockPos, this.blockState, Block.UPDATE_ALL)) {
            discard();
            // for each direction:
            for (Direction dir : Direction.stream().toList()) {
                if (!level().getBlockState(blockPos).is(this.blockState.getBlock()))
                    continue;
                // update the blockstate of this block based on its neighbours
                var newState = this.blockState.updateShape(
                    dir,
                    level().getBlockState(blockPos.relative(dir)),
                    level(),
                    blockPos,
                    blockPos.relative(dir)
                );
                // if the blockstate has changed, update the block at this position
                if (newState != this.blockState)
                    level().setBlockAndUpdate(blockPos, newState);
                this.blockState = newState;
            }
            // schedule a tick
            level().scheduleTick(blockPos, this.blockState.getBlock(), 1);

            postTickMoveEntities();
            return true;
        }
        return false;
    }

    public void breakApart() {
        if (isRemoved())
            return;

        discard();
        if (dropItem && level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
            Block.dropResources(blockState, level(), blockPosition());
        }

        level().levelEvent(null, LevelEvent.PARTICLES_DESTROY_BLOCK, blockPosition(), Block.getId(blockState));
    }

    @Override
    public boolean onlyOpCanSetNbt() {
        return true;
    }

    @Override
    public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entityTrackerEntry) {
        return new ClientboundAddEntityPacket(this, entityTrackerEntry, Block.getId(getBlockState()) * (partOfSet ? -1 : 1));
    }

    @Override
    public void recreateFromPacket(ClientboundAddEntityPacket packet) {
        super.recreateFromPacket(packet);
        int data = packet.getData();
        partOfSet = data < 0;
        blockState = Block.stateById(packet.getData() * (partOfSet ? -1 : 1));
        blocksBuilding = true;
        double d = packet.getX();
        double e = packet.getY();
        double f = packet.getZ();
        setPos(d, e + (double) ((1.0F - getBbHeight()) / 2.0F), f);
        setOrigin(blockPosition());
    }

    public void alignWith(BlockLikeEntity other, Vec3i offset) {
        if (this == other)
            return;
        Vec3 newPos = other.position().add(Vec3.atLowerCornerOf(offset));
        setPosRaw(newPos.x, newPos.y, newPos.z);
        setDeltaMovement(other.getDeltaMovement());
    }

    @Override
    public boolean isAttackable() {
        return false;
    }

    public BlockPos getOrigin() {
        return entityData.get(ORIGIN);
    }

    public void setOrigin(BlockPos origin) {
        entityData.set(ORIGIN, origin);
        setPos(getX(), getY(), getZ());
    }

    public void markPartOfSet() {
        partOfSet = true;
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        builder.define(ORIGIN, BlockPos.ZERO);
    }

    @Override
    public boolean canBeCollidedWith() {
        return collides;
    }

    @Override
    public boolean canCollideWith(Entity other) {
        return !(other instanceof BlockLikeEntity) && super.canCollideWith(other);
    }
}
