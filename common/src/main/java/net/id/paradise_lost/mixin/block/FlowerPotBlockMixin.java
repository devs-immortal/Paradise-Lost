package net.id.paradise_lost.mixin.block;

import com.llamalad7.mixinextras.sugar.Local;
import net.id.paradise_lost.block.PotMaterial;
import net.id.paradise_lost.registry.BlockRegistry;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.FlowerPotBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.storage.loot.LootParams;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.List;

@Mixin(FlowerPotBlock.class)
public abstract class FlowerPotBlockMixin extends Block {

    protected FlowerPotBlockMixin(Properties properties) {
        super(properties);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(PotMaterial.PROPERTY);
    }

    @Override
    protected List<ItemStack> getDrops(BlockState state, LootParams.Builder builder) {
        List<ItemStack> drops = super.getDrops(state, builder);
        if (!state.hasProperty(PotMaterial.PROPERTY) || state.getValue(PotMaterial.PROPERTY) != PotMaterial.CALCITE) {
            return drops;
        }
        return drops.stream()
                .map(
                    stack -> stack.is(Items.FLOWER_POT)
                            ? new ItemStack(BlockRegistry.CALCITE_FLOWER_POT.get(), stack.getCount())
                            : stack
                )
                .toList();
    }

    @ModifyArg(
        method = "useItemOn",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
        ),
        index = 1
    )
    private BlockState paradiseLost$potIntoCalcite(BlockState newState, @Local(argsOnly = true) BlockState oldState) {
        if (oldState.hasProperty(PotMaterial.PROPERTY)
                && oldState.getValue(PotMaterial.PROPERTY) == PotMaterial.CALCITE
                && newState.hasProperty(PotMaterial.PROPERTY)) {
            return newState.setValue(PotMaterial.PROPERTY, PotMaterial.CALCITE);
        }
        return newState;
    }

    @ModifyArg(
        method = "useWithoutItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;setBlock(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;I)Z"
        ),
        index = 1
    )
    private BlockState paradiseLost$unpotToCalcite(BlockState newState, @Local(argsOnly = true) BlockState oldState) {
        if (oldState.hasProperty(PotMaterial.PROPERTY)
                && oldState.getValue(PotMaterial.PROPERTY) == PotMaterial.CALCITE) {
            return BlockRegistry.CALCITE_FLOWER_POT.get().defaultBlockState();
        }
        return newState;
    }
}
