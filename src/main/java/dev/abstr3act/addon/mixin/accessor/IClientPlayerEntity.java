package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin({ClientPlayerEntity.class})
public interface IClientPlayerEntity {
    @Accessor("mountJumpStrength")
    void setMountJumpStrength(float var1);

    @Invoker("applyMovementSpeedFactors")
    Vec2f invokeApplyMovementSpeedFactors(Vec2f input);
}
