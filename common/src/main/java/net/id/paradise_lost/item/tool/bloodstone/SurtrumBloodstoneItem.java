package net.id.paradise_lost.item.tool.bloodstone;

import com.google.common.collect.ImmutableList;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;

import java.util.List;

public class SurtrumBloodstoneItem extends BloodstoneItem {
    public SurtrumBloodstoneItem(Item.Properties settings) {
        super(settings);
    }

    @Override
    protected List<Component> getDefaultText() {
        return ImmutableList.of(Component.translatable("info.paradise_lost.bloodstone.surtrum").withStyle(ChatFormatting.GOLD));
    }
}
