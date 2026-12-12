package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import java.util.Collections;
import java.util.Map;
import java.util.WeakHashMap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({PlayerMoveC2SPacket.class})
public interface PlayerMoveC2SPacketAccessor {
    Map<PlayerMoveC2SPacket, Integer> ACID_PACKET_TAGS = Collections.synchronizedMap(new WeakHashMap<>());

    default int getTag() {
        return ACID_PACKET_TAGS.getOrDefault((PlayerMoveC2SPacket) (Object) this, 0);
    }

    default void setTag(int tag) {
        ACID_PACKET_TAGS.put((PlayerMoveC2SPacket) (Object) this, tag);
    }

    @Mutable
    @Accessor("x")
    void setX(double var1);

    @Mutable
    @Accessor("y")
    void setY(double var1);

    @Mutable
    @Accessor("z")
    void setZ(double var1);

    @Mutable
    @Accessor("yaw")
    void setYaw(float var1);

    @Mutable
    @Accessor("pitch")
    void setPitch(float var1);

    @Mutable
    @Accessor("onGround")
    void setOnGround(boolean var1);
}
