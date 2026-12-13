package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({EntityVelocityUpdateS2CPacket.class})
public interface ISPacketEntityVelocity {
    @Accessor("velocity")
    Vec3d getVelocity();

    @Mutable
    @Accessor("velocity")
    void setVelocity(Vec3d velocity);

    default void setMotionX(int value) {
        Vec3d velocity = this.getVelocity();
        this.setVelocity(new Vec3d(value, velocity.y, velocity.z));
    }

    default void setMotionY(int value) {
        Vec3d velocity = this.getVelocity();
        this.setVelocity(new Vec3d(velocity.x, value, velocity.z));
    }

    default void setMotionZ(int value) {
        Vec3d velocity = this.getVelocity();
        this.setVelocity(new Vec3d(velocity.x, velocity.y, value));
    }
}
