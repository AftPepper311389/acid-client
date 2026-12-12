package dev.abstr3act.addon.utils;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import java.util.List;

/** Accesses the armor equipment slots using the 1.21.11 equipment API. */
public final class ArmorCompat {
    private ArmorCompat() {}

    public static List<ItemStack> getArmorItems(LivingEntity entity) {
        return List.of(
            entity.getEquippedStack(EquipmentSlot.FEET),
            entity.getEquippedStack(EquipmentSlot.LEGS),
            entity.getEquippedStack(EquipmentSlot.CHEST),
            entity.getEquippedStack(EquipmentSlot.HEAD)
        );
    }
}
