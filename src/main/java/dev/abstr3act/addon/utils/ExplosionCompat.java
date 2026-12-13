package dev.abstr3act.addon.utils;

import dev.abstr3act.addon.mixin.accessor.IExplosion;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.ExplosionImpl;

public final class ExplosionCompat {
    private ExplosionCompat() {}

    public static void setX(ExplosionImpl explosion, double value) {
        IExplosion accessor = (IExplosion) explosion;
        Vec3d position = accessor.getPosition();
        accessor.setPosition(new Vec3d(value, position.y, position.z));
    }

    public static void setY(ExplosionImpl explosion, double value) {
        IExplosion accessor = (IExplosion) explosion;
        Vec3d position = accessor.getPosition();
        accessor.setPosition(new Vec3d(position.x, value, position.z));
    }

    public static void setZ(ExplosionImpl explosion, double value) {
        IExplosion accessor = (IExplosion) explosion;
        Vec3d position = accessor.getPosition();
        accessor.setPosition(new Vec3d(position.x, position.y, value));
    }

    public static void setWorld(ExplosionImpl explosion, World world) {
        ((IExplosion) explosion).setWorld((ServerWorld) world);
    }
}
