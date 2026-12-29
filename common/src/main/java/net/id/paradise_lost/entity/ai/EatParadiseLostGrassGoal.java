package net.id.paradise_lost.entity.ai;

import net.id.paradise_lost.registry.BlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.predicate.BlockStatePredicate;

import java.util.EnumSet;
import java.util.function.Predicate;

public class EatParadiseLostGrassGoal extends Goal {
    private static final Predicate<BlockState> grass = BlockStatePredicate.forBlock(BlockRegistry.HIGHLANDS_GRASS.get());

    private final Mob owner;
    private final Level world;
    private int timer;

    public EatParadiseLostGrassGoal(Mob entity) {
        owner = entity;
        world = entity.level();

        setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK, Goal.Flag.JUMP));
    }

    @Override
    public boolean canUse() {
        if (owner.getRandom().nextInt(owner.isBaby() ? 50 : 1000) != 0) {
            return false;
        } else {
            BlockPos pos = new BlockPos(owner.blockPosition());

            if (grass.test(world.getBlockState(pos))) {
                return true;
            } else {
                return world.getBlockState(pos.below()).getBlock() == BlockRegistry.HIGHLANDS_GRASS.get();
            }
        }
    }

    @Override
    public void start() {
        timer = 40;
        world.broadcastEntityEvent(owner, (byte) 10);
        owner.getNavigation().stop();
    }

    @Override
    public void stop() {
        timer = 0;
    }

    @Override
    public boolean canContinueToUse() {
        return timer > 0;
    }

    @Override
    public void tick() {
        timer = Math.max(0, timer - 1);

        if (timer == 4) {
            BlockPos pos = new BlockPos(owner.blockPosition());

            if (grass.test(world.getBlockState(pos))) {
                if (world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                    world.destroyBlock(pos, false);
                }

                owner.ate();
            } else {
                BlockPos downPos = pos.below();

                if (world.getBlockState(downPos).getBlock() == BlockRegistry.HIGHLANDS_GRASS.get()) {
                    if (world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                        world.globalLevelEvent(2001, downPos, Block.getId(BlockRegistry.HIGHLANDS_GRASS.get().defaultBlockState()));
                        world.setBlock(downPos, BlockRegistry.DIRT.get().defaultBlockState(), Block.UPDATE_CLIENTS);
                    }

                    owner.ate();
                }
            }
        }
    }

    public int getTimer() {
        return timer;
    }
}
