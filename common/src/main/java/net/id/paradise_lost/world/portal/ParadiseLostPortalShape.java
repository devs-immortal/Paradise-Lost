package net.id.paradise_lost.world.portal;

import net.id.paradise_lost.block.ParadiseLostPortalBlock;
import net.id.paradise_lost.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;
import java.util.function.Predicate;

public class ParadiseLostPortalShape {
    private static final BlockBehaviour.StatePredicate FRAME =
            (state, level, pos) -> state.is(BlockRegistry.BLOOMED_CALCITE.get());

    private final LevelAccessor level;
    private final Direction.Axis axis;
    private final Direction rightDir;
    private int numPortalBlocks;
    @Nullable
    private BlockPos bottomLeft;
    private int height;
    private final int width;

    public static Optional<ParadiseLostPortalShape> findEmptyPortalShape(
        LevelAccessor level,
        BlockPos bottomLeft,
        Direction.Axis axis
    ) {
        return findPortalShape(level, bottomLeft, shape -> shape.isValid() && shape.numPortalBlocks == 0, axis);
    }

    public static Optional<ParadiseLostPortalShape> findPortalShape(
        LevelAccessor level,
        BlockPos bottomLeft,
        Predicate<ParadiseLostPortalShape> predicate,
        Direction.Axis axis
    ) {

        Direction.Axis plane = axis.isHorizontal() ? axis : Direction.Axis.X;
        Optional<ParadiseLostPortalShape> optional =
                Optional.of(new ParadiseLostPortalShape(level, bottomLeft, plane)).filter(predicate);
        if (optional.isPresent()) {
            return optional;
        }
        Direction.Axis other = plane == Direction.Axis.X ? Direction.Axis.Z : Direction.Axis.X;
        return Optional.of(new ParadiseLostPortalShape(level, bottomLeft, other)).filter(predicate);
    }

    public ParadiseLostPortalShape(LevelAccessor level, BlockPos bottomLeft, Direction.Axis axis) {
        this.level = level;

        this.axis = axis.isHorizontal() ? axis : Direction.Axis.X;
        rightDir = this.axis == Direction.Axis.X ? Direction.WEST : Direction.SOUTH;
        this.bottomLeft = calculateBottomLeft(bottomLeft);
        if (this.bottomLeft == null) {
            this.bottomLeft = bottomLeft;
            width = 1;
            height = 1;
        } else {
            width = calculateWidth();
            if (width > 0) {
                height = calculateHeight();
            } else {
                height = 0;
            }
        }
    }

    @Nullable
    private BlockPos calculateBottomLeft(BlockPos pos) {
        int minY = Math.max(level.getMinBuildHeight(), pos.getY() - 21);
        while (pos.getY() > minY && isEmpty(level.getBlockState(pos.below()))) {
            pos = pos.below();
        }
        Direction direction = rightDir.getOpposite();
        int j = getDistanceUntilEdgeAboveFrame(pos, direction) - 1;
        return j < 0 ? null : pos.relative(direction, j);
    }

    private int calculateWidth() {
        int i = getDistanceUntilEdgeAboveFrame(bottomLeft, rightDir);
        return i >= 2 && i <= 21 ? i : 0;
    }

    private int getDistanceUntilEdgeAboveFrame(BlockPos pos, Direction direction) {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        for (int i = 0; i <= 21; ++i) {
            mutablePos.set(pos).move(direction, i);
            BlockState blockState = level.getBlockState(mutablePos);
            if (!isEmpty(blockState)) {
                if (FRAME.test(blockState, level, mutablePos)) {
                    return i;
                }
                break;
            }
            BlockState belowState = level.getBlockState(mutablePos.move(Direction.DOWN));
            if (!FRAME.test(belowState, level, mutablePos)) {
                break;
            }
        }
        return 0;
    }

    private int calculateHeight() {
        BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
        int i = getDistanceUntilTop(mutablePos);
        return i >= 3 && i <= 21 && hasTopFrame(mutablePos, i) ? i : 0;
    }

    private boolean hasTopFrame(BlockPos.MutableBlockPos mutablePos, int amount) {
        for (int i = 0; i < width; ++i) {
            BlockPos.MutableBlockPos movedPos = mutablePos.set(bottomLeft).move(Direction.UP, amount).move(rightDir, i);
            if (!FRAME.test(level.getBlockState(movedPos), level, movedPos)) {
                return false;
            }
        }
        return true;
    }

    private int getDistanceUntilTop(BlockPos.MutableBlockPos mutablePos) {
        for (int i = 0; i < 21; ++i) {
            mutablePos.set(bottomLeft).move(Direction.UP, i).move(rightDir, -1);
            if (!FRAME.test(level.getBlockState(mutablePos), level, mutablePos)) {
                return i;
            }

            mutablePos.set(bottomLeft).move(Direction.UP, i).move(rightDir, width);
            if (!FRAME.test(level.getBlockState(mutablePos), level, mutablePos)) {
                return i;
            }

            for (int j = 0; j < width; ++j) {
                mutablePos.set(bottomLeft).move(Direction.UP, i).move(rightDir, j);
                BlockState blockState = level.getBlockState(mutablePos);
                if (!isEmpty(blockState)) {
                    return i;
                }
                if (blockState.is(BlockRegistry.BLUE_PORTAL.get())) {
                    ++numPortalBlocks;
                }
            }
        }
        return 21;
    }

    private static boolean isEmpty(BlockState state) {
        return state.isAir()
                || state.is(Blocks.WATER)
                || state.is(BlockRegistry.BLUE_PORTAL.get());
    }

    public boolean isValid() {
        return bottomLeft != null && width >= 2 && width <= 21 && height >= 3 && height <= 21;
    }

    public void createPortalBlocks() {
        BlockState blockState = BlockRegistry.BLUE_PORTAL.get().defaultBlockState()
                .setValue(ParadiseLostPortalBlock.AXIS, axis);
        BlockPos.betweenClosed(
            bottomLeft,
            bottomLeft.relative(Direction.UP, height - 1).relative(rightDir, width - 1)
        ).forEach(pos -> {
            level.setBlock(pos, blockState, 2 | 16);
            if (level instanceof ServerLevel serverLevel) {
                serverLevel.getPoiManager().add(pos.immutable(), ParadiseLostPoi.BLUE_PORTAL.asHolder());
                serverLevel.updateNeighborsAt(pos, Blocks.WATER);
            }
        });
    }

    public boolean isComplete() {
        return isValid() && numPortalBlocks == width * height;
    }

    public Direction.Axis getAxis() {
        return axis;
    }

    @Nullable
    public BlockPos getBottomLeft() {
        return bottomLeft;
    }

    public int getWidth() {
        return width;
    }

    public int getHeight() {
        return height;
    }

    public static Vec3 findCollisionFreePosition(Vec3 pos, ServerLevel level, Entity entity, EntityDimensions dimensions) {
        if (!(dimensions.width() > 4.0F) && !(dimensions.height() > 4.0F)) {
            double y = (double) dimensions.height() / 2.0;
            Vec3 vec3 = pos.add(0.0, y, 0.0);
            VoxelShape shape = Shapes.create(
                AABB.ofSize(vec3, dimensions.width(), 0.0, dimensions.width()).expandTowards(0.0, 1.0, 0.0).inflate(1.0E-6)
            );
            Optional<Vec3> optional = level.findFreePosition(
                entity,
                shape,
                vec3,
                dimensions.width(),
                dimensions.height(),
                dimensions.width()
            );
            return optional.map(vec -> vec.subtract(0.0, y, 0.0)).orElse(pos);
        }
        return pos;
    }
}
