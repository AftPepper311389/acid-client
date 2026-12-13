package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.client.network.ClientPlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ClientPlayerEntity.class})
public interface IClientPlayerEntity {
    @Accessor("mountJumpStrength")
    void setMountJumpStrength(float var1);
}
