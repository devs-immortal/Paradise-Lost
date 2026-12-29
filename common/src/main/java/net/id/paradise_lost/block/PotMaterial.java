package net.id.paradise_lost.block;

import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public enum PotMaterial implements StringRepresentable {
        TERRACOTTA("false"),
        CALCITE("true");

    public static final EnumProperty<PotMaterial> PROPERTY = EnumProperty.create("calcite", PotMaterial.class);

    private final String name;

    PotMaterial(String name) {
        this.name = name;
    }

    @Override
    public String getSerializedName() {
        return name;
    }
}
