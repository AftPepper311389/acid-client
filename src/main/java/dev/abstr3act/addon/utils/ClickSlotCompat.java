package dev.abstr3act.addon.utils;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.MinecraftClient;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.c2s.play.ClickSlotC2SPacket;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.screen.sync.ItemStackHash;

/** Builds click-slot packets using the 1.21.11 hashed-stack protocol. */
public final class ClickSlotCompat {
    private ClickSlotCompat() {}

    public static ClickSlotC2SPacket create(MinecraftClient client, int syncId, int revision, int slot, int button,
                                             SlotActionType actionType, ItemStack cursor, Int2ObjectMap<ItemStack> modifiedStacks) {
        var hasher = client.getNetworkHandler().getComponentHasher();
        Int2ObjectMap<ItemStackHash> hashes = new Int2ObjectOpenHashMap<>();
        for (Int2ObjectMap.Entry<ItemStack> entry : modifiedStacks.int2ObjectEntrySet()) {
            hashes.put(entry.getIntKey(), ItemStackHash.fromItemStack(entry.getValue(), hasher));
        }
        ItemStackHash cursorHash = ItemStackHash.fromItemStack(cursor, hasher);
        return new ClickSlotC2SPacket(syncId, revision, (short) slot, (byte) button, actionType, hashes, cursorHash);
    }
}
