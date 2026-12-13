package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({Entity.class})
public interface IEntity {
    @Invoker("setFlag")
    void invokeSetFlag(int index, boolean value);

    @Accessor("lastYaw")
    float getLastYaw();

    @Mutable
    @Accessor("lastYaw")
    void setLastYaw(float yaw);

    @Accessor("lastPitch")
    float getLastPitch();

    @Mutable
    @Accessor("lastPitch")
    void setLastPitch(float pitch);

    @Mutable
    @Accessor("pos")
    void setPos(Vec3d var1);

    @Mutable
    @Accessor("blockPos")
    void setBlockPos(BlockPos var1);

    @Accessor("dimensions")
    EntityDimensions getDimensions();
}
