package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.events.EventEatFood;
import dev.abstr3act.addon.events.EventPlayerJump;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntity.class)
public abstract class MixinLivingEntity {
    @Inject(method = "jump", at = @At("HEAD"))
    private void acid$onJumpPre(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity) {
            MeteorClient.EVENT_BUS.post(new EventPlayerJump(true));
        }
    }

    @Inject(method = "jump", at = @At("RETURN"))
    private void acid$onJumpPost(CallbackInfo ci) {
        if ((Object) this instanceof PlayerEntity) {
            MeteorClient.EVENT_BUS.post(new EventPlayerJump(false));
        }
    }

    @Redirect(
        method = "consumeItem",
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/item/ItemStack;finishUsing(Lnet/minecraft/world/World;Lnet/minecraft/entity/LivingEntity;)Lnet/minecraft/item/ItemStack;"
        )
    )
    private ItemStack acid$onFinishUsing(ItemStack stack, World world, LivingEntity user) {
        ItemStack result = stack.finishUsing(world, user);
        if (user instanceof PlayerEntity && stack.get(DataComponentTypes.FOOD) != null) {
            MeteorClient.EVENT_BUS.post(new EventEatFood(result));
        }
        return result;
    }
}
