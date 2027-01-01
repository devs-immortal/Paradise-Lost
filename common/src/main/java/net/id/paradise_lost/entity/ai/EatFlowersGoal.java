package net.id.paradise_lost.entity.ai;

import net.id.paradise_lost.entity.passive.PopomEntity;
import net.minecraft.commands.arguments.EntityAnchorArgument;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.EntityEvent;
import net.minecraft.world.entity.ai.goal.MoveToBlockGoal;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.state.BlockState;

public class EatFlowersGoal extends MoveToBlockGoal {
    private final PopomEntity goober;
    private final Level world;
    private int timer;
    private boolean eating;

    public EatFlowersGoal(PopomEntity goober, double speed) {
        super(goober, speed, 8, 3);
        this.goober = goober;
        world = goober.level();
        eating = false;
    }

    @Override
    public boolean canUse() {
        return goober.getFurSize() < 3 && !goober.isBaby() && super.canUse();
    }

    @Override
    public void start() {
        super.start();
        timer = -1;
    }

    @Override
    public void stop() {
        super.stop();
        eating = false;
    }

    @Override
    public double acceptedDistance() {
        return 1.6;
    }

    @Override
    public void tick() {
        super.tick();
        if (timer > 0)
            timer = Math.max(0, timer - 1);
        if (timer == adjustedTickDelay(0) && eating) {
            if (world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING)) {
                world.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, blockPos.above(), Block.getId(world.getBlockState(blockPos.above())));
                world.setBlock(blockPos.above(), Blocks.AIR.defaultBlockState(), Block.UPDATE_CLIENTS);
            }
            goober.eat();
            stop();
        } else if (isReachedTarget() && !eating && timer == -1) {
            world.broadcastEntityEvent(mob, EntityEvent.EAT_GRASS);
            timer = adjustedTickDelay(40);
            eating = true;
            goober.lookAt(EntityAnchorArgument.Anchor.EYES, blockPos.above().getCenter());
        }
    }

    @Override
    protected boolean isValidTarget(LevelReader world, BlockPos pos) {
        BlockState blockState = world.getBlockState(pos.above());
        return !blockState.is(Blocks.WITHER_ROSE) && blockState.is(BlockTags.SMALL_FLOWERS);
    }
}
