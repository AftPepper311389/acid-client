package dev.abstr3act.addon.utils;

import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import java.util.List;

/** Accesses the armor equipment slots using the 1.21.11 equipment API. */
public final class ArmorCompat {
    private ArmorCompat() {}

    public static ItemStack getArmorStack(LivingEntity entity, int index) {
        return switch (index) {
            case 0 -> entity.getEquippedStack(EquipmentSlot.FEET);
            case 1 -> entity.getEquippedStack(EquipmentSlot.LEGS);
            case 2 -> entity.getEquippedStack(EquipmentSlot.CHEST);
            case 3 -> entity.getEquippedStack(EquipmentSlot.HEAD);
            default -> ItemStack.EMPTY;
        };
    }

    public static List<ItemStack> getArmorItems(LivingEntity entity) {
        return List.of(
            entity.getEquippedStack(EquipmentSlot.FEET),
            entity.getEquippedStack(EquipmentSlot.LEGS),
            entity.getEquippedStack(EquipmentSlot.CHEST),
            entity.getEquippedStack(EquipmentSlot.HEAD)
        );
    }
}
