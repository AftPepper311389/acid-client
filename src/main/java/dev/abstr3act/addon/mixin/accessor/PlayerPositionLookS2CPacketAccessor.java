package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.entity.EntityPosition;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Set;

@Mixin({PlayerPositionLookS2CPacket.class})
public interface PlayerPositionLookS2CPacketAccessor {
    @Accessor("change")
    EntityPosition getChange();

    @Mutable
    @Accessor("change")
    void setChange(EntityPosition change);

    @Mutable
    @Accessor("relatives")
    void setFlags(Set<PositionFlag> flags);

    @Mutable
    @Accessor("teleportId")
    void setTeleportId(int teleportId);
}
