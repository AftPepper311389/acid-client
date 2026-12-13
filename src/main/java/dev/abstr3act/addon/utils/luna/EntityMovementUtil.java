package dev.abstr3act.addon.utils.luna;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;

public class EntityMovementUtil {
    public static Vec3d getPrevPos(Entity entity, double prev) {
        return new Vec3d(
            entity.getX() + (entity.getX() - entity.lastX) * prev,
            entity.getY() + (entity.getY() - entity.lastY) * prev,
            entity.getZ() + (entity.getZ() - entity.lastZ) * prev
        );
    }
}
