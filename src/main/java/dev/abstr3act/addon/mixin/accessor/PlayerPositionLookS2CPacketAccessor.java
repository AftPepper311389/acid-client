package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.PositionFlag;
import net.minecraft.entity.EntityPosition;
import net.minecraft.util.math.Vec3d;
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

    default void setYaw(float value) {
        EntityPosition change = this.getChange();
        this.setChange(change.withRotation(value, change.pitch()));
    }

    default void setPitch(float value) {
        EntityPosition change = this.getChange();
        this.setChange(change.withRotation(change.yaw(), value));
    }

    default void setX(double value) {
        EntityPosition change = this.getChange();
        Vec3d position = change.position();
        this.setChange(new EntityPosition(new Vec3d(value, position.y, position.z),
            change.deltaMovement(), change.yaw(), change.pitch()));
    }

    default void setY(double value) {
        EntityPosition change = this.getChange();
        Vec3d position = change.position();
        this.setChange(new EntityPosition(new Vec3d(position.x, value, position.z),
            change.deltaMovement(), change.yaw(), change.pitch()));
    }

    default void setZ(double value) {
        EntityPosition change = this.getChange();
        Vec3d position = change.position();
        this.setChange(new EntityPosition(new Vec3d(position.x, position.y, value),
            change.deltaMovement(), change.yaw(), change.pitch()));
    }

    @Mutable
    @Accessor("teleportId")
    void setTeleportId(int teleportId);
}
