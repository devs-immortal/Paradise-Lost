package net.id.paradise_lost.entity.passive.moa;

import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.util.EnumSet;

public class MoaWanderAroundGoal extends Goal {
    public static final int DEFAULT_CHANCE = 120;
    protected final PathfinderMob mob;
    protected double targetX;
    protected double targetY;
    protected double targetZ;
    protected final double speed;
    protected int chance;
    protected boolean ignoringChance;
    private final boolean canDespawn;

    public MoaWanderAroundGoal(PathfinderMob mob, double speed) {
        this(mob, speed, 120);
    }

    public MoaWanderAroundGoal(PathfinderMob mob, double speed, int chance) {
        this(mob, speed, chance, true);
    }

    public MoaWanderAroundGoal(PathfinderMob entity, double speed, int chance, boolean canDespawn) {
        mob = entity;
        this.speed = speed;
        this.chance = chance;
        this.canDespawn = canDespawn;
        setFlags(EnumSet.of(Goal.Flag.MOVE));
    }

    @Override
    public boolean canUse() {
        if (mob.hasControllingPassenger()) {
            return false;
        } else {
            if (!ignoringChance) {
                if (canDespawn && mob.getNoActionTime() >= 100) {
                    return false;
                }

                if (mob.getRandom().nextInt(reducedTickDelay(chance)) != 0) {
                    return false;
                }
            }

            Vec3 bestTarget = null;
            double highestY = Double.NEGATIVE_INFINITY;

            for (int i = 0; i < 2; i++) {
                Vec3 sampleTarget = getWanderTarget();
                if (sampleTarget != null && sampleTarget.y > highestY) {
                    highestY = sampleTarget.y;
                    bestTarget = sampleTarget;
                }
            }

            if (bestTarget == null) {
                return false;
            } else {

                targetX = bestTarget.x;
                targetY = bestTarget.y;
                targetZ = bestTarget.z;
                ignoringChance = false;
                return true;
            }
        }
    }

    @Nullable
    protected Vec3 getWanderTarget() {
        return DefaultRandomPos.getPos(mob, 9, 8);
    }

    @Override
    public boolean canContinueToUse() {
        return !mob.getNavigation().isDone() && !mob.hasControllingPassenger();
    }

    @Override
    public void start() {
        mob.getNavigation().moveTo(targetX, targetY, targetZ, speed);
    }

    @Override
    public void stop() {
        mob.getNavigation().stop();
        super.stop();
    }

    public void ignoreChanceOnce() {
        ignoringChance = true;
    }

    public void setChance(int chance) {
        this.chance = chance;
    }
}
