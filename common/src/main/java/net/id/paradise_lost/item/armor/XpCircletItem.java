package net.id.paradise_lost.item.armor;

import net.id.paradise_lost.item.ParadiseLostDataComponentTypes;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;

public class XpCircletItem extends ArmorItem {
    public XpCircletItem(Holder<ArmorMaterial> material, Type type, Properties settings) {
        super(material, type, settings);
    }

    public static void chargeCirclet(ItemStack stack, Player player) {
        stack.set(
            ParadiseLostDataComponentTypes.XP_CIRCLET_CHARGE,
            new ParadiseLostDataComponentTypes.XpCircletChargeComponent(getExperienceFromPlayer(player))
        );
    }

    public static void dischargeCirclet(ItemStack stack, Player player) {
        var circletComponent =
                stack.getOrDefault(ParadiseLostDataComponentTypes.XP_CIRCLET_CHARGE, new ParadiseLostDataComponentTypes.XpCircletChargeComponent(0));
        player.giveExperiencePoints(circletComponent.storedXp());
        stack.remove(ParadiseLostDataComponentTypes.XP_CIRCLET_CHARGE);
    }

    public static boolean isCharged(ItemStack stack) {
        var circletComponent =
                stack.getOrDefault(ParadiseLostDataComponentTypes.XP_CIRCLET_CHARGE, new ParadiseLostDataComponentTypes.XpCircletChargeComponent(0));
        return circletComponent.charged();
    }

    private static int getExperienceFromPlayer(Player player) {
        int experience = experienceForTotalLevel(player.experienceLevel);
        experience += Math.round(player.experienceProgress * experienceForNextLevel(player.experienceLevel));
        return experience;
    }

    private static int experienceForTotalLevel(int level) {
        if (level < 17)
            return level * level + 6 * level;
        else if (level < 32)
            return (int) Math.floor((2.5 * level * level) - (40.5 * level) + 360);
        else
            return (int) Math.floor((4.5 * level * level) - (162.5 * level) + 2220);
    }

    private static int experienceForNextLevel(int level) {
        if (level < 16)
            return (2 * level) + 7;
        else if (level < 31)
            return (5 * level) - 38;
        else
            return (9 * level) - 158;
    }

}
