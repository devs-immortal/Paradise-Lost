package net.id.paradise_lost.datagen;

import net.id.paradise_lost.ModConstants;
import net.id.paradise_lost.particle.ParadiseLostParticleTypes;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.common.data.ParticleDescriptionProvider;

public class ParadiseLostParticleDescriptionProvider extends ParticleDescriptionProvider {
    public ParadiseLostParticleDescriptionProvider(PackOutput output, ExistingFileHelper helper) {
        super(output, helper);
    }

    @Override
    protected void addDescriptions() {
        sprite(ParadiseLostParticleTypes.CHERINE_FLAME, ModConstants.locate("cherine_flame"));
        spriteSet(ParadiseLostParticleTypes.MOTHER_AUREL_LEAF,
                ModConstants.locate("golden_leaf_1"),
                ModConstants.locate("golden_leaf_2"),
                ModConstants.locate("golden_leaf_3"));
        sprite(ParadiseLostParticleTypes.LEVITA_BLOOP, ResourceLocation.withDefaultNamespace("generic_0"));
        spriteSet(ParadiseLostParticleTypes.LEVITATION_TOTEM,
                ResourceLocation.withDefaultNamespace("glitter_7"),
                ResourceLocation.withDefaultNamespace("glitter_6"),
                ResourceLocation.withDefaultNamespace("glitter_5"),
                ResourceLocation.withDefaultNamespace("glitter_4"),
                ResourceLocation.withDefaultNamespace("glitter_3"),
                ResourceLocation.withDefaultNamespace("glitter_2"),
                ResourceLocation.withDefaultNamespace("glitter_1"),
                ResourceLocation.withDefaultNamespace("glitter_0"));
        spriteSet(ParadiseLostParticleTypes.LIT_CLOUD,
                ResourceLocation.withDefaultNamespace("generic_7"),
                ResourceLocation.withDefaultNamespace("generic_6"),
                ResourceLocation.withDefaultNamespace("generic_5"),
                ResourceLocation.withDefaultNamespace("generic_4"),
                ResourceLocation.withDefaultNamespace("generic_3"),
                ResourceLocation.withDefaultNamespace("generic_2"),
                ResourceLocation.withDefaultNamespace("generic_1"),
                ResourceLocation.withDefaultNamespace("generic_0"));
        spriteSet(ParadiseLostParticleTypes.LEVITA_SPARKLE,
                ModConstants.locate("levita_sparkle_0"),
                ModConstants.locate("levita_sparkle_1"),
                ModConstants.locate("levita_sparkle_2"),
                ModConstants.locate("levita_sparkle_3"),
                ModConstants.locate("levita_sparkle_4"),
                ModConstants.locate("levita_sparkle_5"));
        spriteSet(ParadiseLostParticleTypes.LEVITA_BURST,
                ModConstants.locate("levita_burst_0"),
                ModConstants.locate("levita_burst_1"),
                ModConstants.locate("levita_burst_2"),
                ModConstants.locate("levita_burst_3"),
                ModConstants.locate("levita_burst_4"),
                ModConstants.locate("levita_burst_5"),
                ModConstants.locate("levita_burst_6"));
    }
}
