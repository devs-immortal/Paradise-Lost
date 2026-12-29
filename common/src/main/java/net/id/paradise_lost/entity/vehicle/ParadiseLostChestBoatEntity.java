package net.id.paradise_lost.entity.vehicle;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.ChestBoat;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;

public class ParadiseLostChestBoatEntity extends ChestBoat {
    private final ParadiseLostBoatType wood;

    public ParadiseLostChestBoatEntity(EntityType<? extends ChestBoat> entityType, Level level, ParadiseLostBoatType wood) {
        super(entityType, level);
        this.wood = wood;
    }

    public ParadiseLostChestBoatEntity(EntityType<? extends ChestBoat> entityType, Level level, ParadiseLostBoatType wood, double x, double y, double z) {
        this(entityType, level, wood);
        setPos(x, y, z);
        xo = x;
        yo = y;
        zo = z;
    }

    public ParadiseLostBoatType getWood() {
        return wood;
    }

    @Override
    public Item getDropItem() {
        return wood.chestBoatItem();
    }
}
