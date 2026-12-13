package dev.abstr3act.addon.utils;

import dev.abstr3act.addon.mixin.accessor.IPlayerInteractEntityC2SPacketAccessor;
import dev.abstr3act.addon.mixin.accessor.IExplosionS2CPacket;
import dev.abstr3act.addon.mixin.accessor.ISPacketEntityVelocity;
import dev.abstr3act.addon.mixin.accessor.PlayerMoveC2SPacketAccessor;
import dev.abstr3act.addon.mixin.accessor.PlayerPositionLookS2CPacketAccessor;
import meteordevelopment.meteorclient.mixininterface.IPlayerMoveC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInteractEntityC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.util.math.Vec3d;

import java.util.Optional;

public final class PacketCompat {
    private PacketCompat() {}

    public static int getEntityId(Object packet) {
        return ((IPlayerInteractEntityC2SPacketAccessor) packet).getEntityId();
    }

    public static boolean isAttack(PlayerInteractEntityC2SPacket packet) {
        boolean[] attack = {false};
        packet.handle(new PlayerInteractEntityC2SPacket.Handler() {
            @Override
            public void attack() {
                attack[0] = true;
            }

            @Override
            public void interact(net.minecraft.util.Hand hand) {
            }

            @Override
            public void interactAt(net.minecraft.util.Hand hand, Vec3d pos) {
            }
        });
        return attack[0];
    }

    public static int getTag(PlayerMoveC2SPacket packet) {
        return ((IPlayerMoveC2SPacket) packet).meteor$getTag();
    }

    public static void setTag(PlayerMoveC2SPacket packet, int tag) {
        ((IPlayerMoveC2SPacket) packet).meteor$setTag(tag);
    }

    public static void setMotionX(EntityVelocityUpdateS2CPacket packet, int value) {
        ISPacketEntityVelocity accessor = (ISPacketEntityVelocity) packet;
        Vec3d velocity = accessor.getVelocity();
        accessor.setVelocity(new Vec3d(value, velocity.y, velocity.z));
    }

    public static void setMotionY(EntityVelocityUpdateS2CPacket packet, int value) {
        ISPacketEntityVelocity accessor = (ISPacketEntityVelocity) packet;
        Vec3d velocity = accessor.getVelocity();
        accessor.setVelocity(new Vec3d(velocity.x, value, velocity.z));
    }

    public static void setMotionZ(EntityVelocityUpdateS2CPacket packet, int value) {
        ISPacketEntityVelocity accessor = (ISPacketEntityVelocity) packet;
        Vec3d velocity = accessor.getVelocity();
        accessor.setVelocity(new Vec3d(velocity.x, velocity.y, value));
    }

    public static void setVelocityX(ExplosionS2CPacket packet, float value) {
        IExplosionS2CPacket accessor = (IExplosionS2CPacket) (Object) packet;
        Vec3d velocity = accessor.getPlayerKnockback().orElse(Vec3d.ZERO);
        accessor.setPlayerKnockback(Optional.of(new Vec3d(value, velocity.y, velocity.z)));
    }

    public static void setVelocityY(ExplosionS2CPacket packet, float value) {
        IExplosionS2CPacket accessor = (IExplosionS2CPacket) (Object) packet;
        Vec3d velocity = accessor.getPlayerKnockback().orElse(Vec3d.ZERO);
        accessor.setPlayerKnockback(Optional.of(new Vec3d(velocity.x, value, velocity.z)));
    }

    public static void setVelocityZ(ExplosionS2CPacket packet, float value) {
        IExplosionS2CPacket accessor = (IExplosionS2CPacket) (Object) packet;
        Vec3d velocity = accessor.getPlayerKnockback().orElse(Vec3d.ZERO);
        accessor.setPlayerKnockback(Optional.of(new Vec3d(velocity.x, velocity.y, value)));
    }

    public static float getKnockbackX(ExplosionS2CPacket packet) {
        Vec3d velocity = ((IExplosionS2CPacket) (Object) packet).getPlayerKnockback().orElse(Vec3d.ZERO);
        return (float) velocity.x;
    }

    public static float getKnockbackY(ExplosionS2CPacket packet) {
        Vec3d velocity = ((IExplosionS2CPacket) (Object) packet).getPlayerKnockback().orElse(Vec3d.ZERO);
        return (float) velocity.y;
    }

    public static float getKnockbackZ(ExplosionS2CPacket packet) {
        Vec3d velocity = ((IExplosionS2CPacket) (Object) packet).getPlayerKnockback().orElse(Vec3d.ZERO);
        return (float) velocity.z;
    }

    public static void setYaw(PlayerPositionLookS2CPacket packet, float value) {
        PlayerPositionLookS2CPacketAccessor accessor = (PlayerPositionLookS2CPacketAccessor) (Object) packet;
        var change = accessor.getChange();
        accessor.setChange(change.withRotation(value, change.pitch()));
    }

    public static void setPitch(PlayerPositionLookS2CPacket packet, float value) {
        PlayerPositionLookS2CPacketAccessor accessor = (PlayerPositionLookS2CPacketAccessor) (Object) packet;
        var change = accessor.getChange();
        accessor.setChange(change.withRotation(change.yaw(), value));
    }

    public static void setPositionX(PlayerPositionLookS2CPacket packet, double value) {
        setPosition(packet, value, null, null);
    }

    public static void setPositionY(PlayerPositionLookS2CPacket packet, double value) {
        setPosition(packet, null, value, null);
    }

    public static void setPositionZ(PlayerPositionLookS2CPacket packet, double value) {
        setPosition(packet, null, null, value);
    }

    private static void setPosition(PlayerPositionLookS2CPacket packet, Double x, Double y, Double z) {
        PlayerPositionLookS2CPacketAccessor accessor = (PlayerPositionLookS2CPacketAccessor) (Object) packet;
        var change = accessor.getChange();
        Vec3d position = change.position();
        accessor.setChange(new net.minecraft.entity.EntityPosition(
            new Vec3d(x == null ? position.x : x, y == null ? position.y : y, z == null ? position.z : z),
            change.deltaMovement(), change.yaw(), change.pitch()));
    }
}
