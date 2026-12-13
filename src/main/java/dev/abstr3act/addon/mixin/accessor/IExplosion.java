package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.entity.Entity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.explosion.ExplosionImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ExplosionImpl.class})
public interface IExplosion {
    @Accessor("pos")
    Vec3d getPosition();

    @Mutable
    @Accessor("pos")
    void setPosition(Vec3d position);

    @Mutable
    @Accessor("entity")
    void setEntity(Entity entity);

    @Accessor("power")
    float getPower();

    @Accessor("world")
    ServerWorld getWorld();

    @Mutable
    @Accessor("world")
    void setWorld(ServerWorld world);

    @Accessor("damageSource")
    DamageSource getDamageSource();
}
