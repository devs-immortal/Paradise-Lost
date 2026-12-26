package net.id.paradise_lost.block.decorative;

import net.id.paradise_lost.block.PotMaterial;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.FlowerPotBlock;

public class CalciteFlowerPotBlock extends FlowerPotBlock {

    public CalciteFlowerPotBlock(Properties settings) {
        super(Blocks.AIR, settings);
        registerDefaultState(defaultBlockState().setValue(PotMaterial.PROPERTY, PotMaterial.CALCITE));
    }
}
