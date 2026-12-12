package dev.abstr3act.addon.utils;

import dev.abstr3act.addon.mixin.accessor.IPlayerInteractEntityC2SPacketAccessor;

public final class PacketCompat {
    private PacketCompat() {}
    public static int getEntityId(Object packet) {
        return ((IPlayerInteractEntityC2SPacketAccessor) packet).getEntityId();
    }
}
