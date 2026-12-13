package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Optional;

@Mixin({ExplosionS2CPacket.class})
public interface IExplosionS2CPacket {
    @Accessor("playerKnockback")
    Optional<Vec3d> getPlayerKnockback();

    @Mutable
    @Accessor("playerKnockback")
    void setPlayerKnockback(Optional<Vec3d> knockback);

    default void setVelocityX(float value) {
        Vec3d velocity = this.getPlayerKnockback().orElse(Vec3d.ZERO);
        this.setPlayerKnockback(Optional.of(new Vec3d(value, velocity.y, velocity.z)));
    }

    default void setVelocityY(float value) {
        Vec3d velocity = this.getPlayerKnockback().orElse(Vec3d.ZERO);
        this.setPlayerKnockback(Optional.of(new Vec3d(velocity.x, value, velocity.z)));
    }

    default void setVelocityZ(float value) {
        Vec3d velocity = this.getPlayerKnockback().orElse(Vec3d.ZERO);
        this.setPlayerKnockback(Optional.of(new Vec3d(velocity.x, velocity.y, value)));
    }

    default float getX() {
        return this.getPlayerKnockback().map(velocity -> (float) velocity.x).orElse(0.0F);
    }

    default float getY() {
        return this.getPlayerKnockback().map(velocity -> (float) velocity.y).orElse(0.0F);
    }

    default float getZ() {
        return this.getPlayerKnockback().map(velocity -> (float) velocity.z).orElse(0.0F);
    }
}
