package net.id.paradise_lost.test.server;

import net.id.paradise_lost.entity.projectile.ThrownNitraEntity;
import net.id.paradise_lost.registry.BlockRegistry;
import net.id.paradise_lost.registry.ItemRegistry;
import net.id.paradise_lost.test.Step;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

import java.util.List;
import java.util.Map;

import static net.id.paradise_lost.test.TestHelpers.*;
import static net.id.paradise_lost.test.server.ServerTestHelpers.*;

public final class NitraTests {
    private static BlockPos pos;
    private static int targetId;
    private static int ownerId;

    private NitraTests() {
    }

    @ServerTest("explosion breaks a nearby block and drops it")
    private static List<Step> nitraBreaksBlocks() {
        return List.of(
                Step.run(0, () -> {
                    ServerLevel world = level();
                    pos = ahead(10, 0);
                    world.setBlockAndUpdate(pos.relative(FACING.getClockWise()), Blocks.SAND.defaultBlockState());
                    world.setBlockAndUpdate(pos, BlockRegistry.NITRA_BUNCH.get().defaultBlockState());
                    world.setBlockAndUpdate(pos.above(), Blocks.REDSTONE_BLOCK.defaultBlockState());
                }),
                Step.until("nitra to be set off", 20, () -> !level().getBlockState(pos).is(BlockRegistry.NITRA_BUNCH.get())),
                Step.run(5, () -> {
                    ServerLevel world = level();
                    check(!world.getBlockState(pos.relative(FACING.getClockWise())).is(Blocks.SAND), "sand next to the nitra was not destroyed");
                    Map<Item, Integer> dropped = drops(world, pos, 5);
                    check(dropped.containsKey(Items.SAND), "explosion dropped " + describe(dropped) + " no sand");
                })
        );
    }

    @ServerTest("thrown nitra deals 4 damage attributed to its owner")
    private static List<Step> thrownNitraDamagesTarget() {
        return List.of(
                Step.run(0, () -> {
                    ServerLevel world = level();
                    pos = ahead(8, 0);
                    Mob owner = EntityType.SKELETON.create(world);
                    owner.setNoAi(true);
                    owner.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() - 6.0, 0, 0);
                    world.addFreshEntity(owner);
                    ownerId = owner.getId();

                    Mob target = EntityType.COW.create(world);
                    target.setNoAi(true);
                    target.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, 0, 0);
                    world.addFreshEntity(target);
                    targetId = target.getId();

                    ThrownNitraEntity nitra = new ThrownNitraEntity(world, owner);
                    nitra.setItem(new ItemStack(ItemRegistry.NITRA_BULB.get()));
                    nitra.moveTo(pos.getX() + 0.5, pos.getY() + 0.5, pos.getZ() - 0.5, 0, 0);
                    nitra.setDeltaMovement(0, 0, 1.0);
                    world.addFreshEntity(nitra);
                }),
                Step.run(5, () -> {
                    ServerLevel world = level();
                    LivingEntity target = (LivingEntity) world.getEntity(targetId);
                    LivingEntity owner = (LivingEntity) world.getEntity(ownerId);
                    check(target != null, "target mob is gone");
                    check(target.getHealth() == target.getMaxHealth() - 4.0F,
                            "expected 4 damage, got " + (target.getMaxHealth() - target.getHealth()));
                    check(target.getLastDamageSource() != null && target.getLastDamageSource().getEntity() == owner,
                            "expected damage attributed to owner, got " + target.getLastDamageSource());
                })
        );
    }
}
