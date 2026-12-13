package dev.abstr3act.addon.mixin;

import com.mojang.authlib.GameProfile;
import dev.abstr3act.addon.events.EventAfterRotate;
import dev.abstr3act.addon.events.EventPostSync;
import dev.abstr3act.addon.events.EventSprint;
import dev.abstr3act.addon.events.EventSync;
import dev.abstr3act.addon.events.PlayerUseMultiplierEvent;
import dev.abstr3act.addon.module.BaseModule;
import dev.abstr3act.addon.modules.Amrita.noslow.NoSlowModes;
import dev.abstr3act.addon.modules.Amrita.noslow.NoSlowPlus;
import dev.abstr3act.addon.modules.Seraphim.NoSlowV2;
import dev.abstr3act.addon.modules.Seraphim.NoDeathAnimation;
import dev.abstr3act.addon.mixin.accessor.IClientPlayerEntity;
import dev.abstr3act.addon.utils.MovementUtil;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(
    value = {ClientPlayerEntity.class},
    priority = 900
)
public abstract class ClientPlayerEntityMixin extends PlayerEntity {
    @Final
    @Shadow
    public ClientPlayNetworkHandler networkHandler;
    @Shadow
    public Input input;
    @Shadow
    @Final
    protected MinecraftClient client;
    @Unique
    boolean pre_sprint_state = false;
    @Unique
    private Runnable postAction;
    private boolean hideNextItemUse;

    public ClientPlayerEntityMixin(World world, BlockPos pos, float yaw, GameProfile gameProfile) {
        super(world, gameProfile);
        this.setPosition(pos.getX(), pos.getY(), pos.getZ());
        this.setYaw(yaw);
    }

    @Inject(
        method = {"sendMovementPackets"},
        at = {@At("HEAD")}
    )
    private void sendMovementPacketsPreHook(CallbackInfo info) {
        if (!BaseModule.fullNullCheck()) {
            this.pre_sprint_state = this.isSprinting();
            EventSync event = new EventSync(this.getYaw(), this.getPitch());
            MeteorClient.EVENT_BUS.post(event);
            this.postAction = event.getPostAction();

            EventSprint sprintEvent = new EventSprint(this.pre_sprint_state);
            MeteorClient.EVENT_BUS.post(sprintEvent);
            this.setSprinting(sprintEvent.getSprintState());
            MeteorClient.EVENT_BUS.post(new EventAfterRotate());
        }
    }

    @Inject(
        method = {"sendMovementPackets"},
        at = {@At("RETURN")},
        cancellable = true
    )
    private void sendMovementPacketsPostHook(CallbackInfo info) {
        if (!BaseModule.fullNullCheck()) {
            this.setSprinting(this.pre_sprint_state);
            EventPostSync event = new EventPostSync();
            MeteorClient.EVENT_BUS.post(event);
            Runnable action = this.postAction;
            this.postAction = null;
            if (action != null) {
                action.run();
            }

            if (event.isCancelled()) {
                info.cancel();
            }
        }
    }

    @Inject(
        method = {"tickMovement"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void updateEvent(CallbackInfo ci) {
        if (((ClientPlayerEntity) (Object) (this)) instanceof ClientPlayerEntity) {
            if (MeteorClient.mc.player != null) {
                if (MeteorClient.mc.player.isOnGround()) {
                    MovementUtil.fallTicks = 0;
                } else {
                    MovementUtil.fallTicks++;
                }
            }
        }
    }

    @Redirect(
        method = {"tickMovementInput"},
        at = @At(
            value = "INVOKE",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;applyMovementSpeedFactors(Lnet/minecraft/util/math/Vec2f;)Lnet/minecraft/util/math/Vec2f;"
        )
    )
    private Vec2f applyMovementMultipliers(ClientPlayerEntity player, Vec2f input) {
        PlayerUseMultiplierEvent event = new PlayerUseMultiplierEvent(0.2F, 0.2F);
        MeteorClient.EVENT_BUS.post(event);
        NoSlowPlus noSlowPlus = Modules.get().get(NoSlowPlus.class);
        boolean hasCustomMultiplier = event.getForward() != 0.2F
            || event.getSideways() != 0.2F
            || noSlowPlus.isActive() && noSlowPlus.mode.get() != NoSlowModes.Matrix;

        if (hasCustomMultiplier) {
            Vec2f adjustedInput = input.multiply(0.98F);
            adjustedInput = new Vec2f(
                adjustedInput.x * event.getSideways(),
                adjustedInput.y * event.getForward()
            );
            return acid$applyDirectionalMovementSpeedFactors(adjustedInput);
        }

        NoSlowV2 noSlowV2 = Modules.get().get(NoSlowV2.class);
        if (noSlowV2.isActive() && noSlowV2.canNoSlow() && player.isUsingItem() && !player.hasVehicle()) {
            Vec2f adjustedInput = input.multiply(0.98F);
            if (player.shouldSlowDown()) {
                adjustedInput = adjustedInput.multiply((float) player.getAttributeValue(EntityAttributes.SNEAKING_SPEED));
            }
            return acid$applyDirectionalMovementSpeedFactors(adjustedInput);
        }

        return ((IClientPlayerEntity) (Object) player).invokeApplyMovementSpeedFactors(input);
    }

    @Unique
    private static Vec2f acid$applyDirectionalMovementSpeedFactors(Vec2f input) {
        float length = input.length();
        if (length <= 0.0F) {
            return input;
        }

        Vec2f direction = input.multiply(1.0F / length);
        float sideways = Math.abs(direction.x);
        float forward = Math.abs(direction.y);
        float ratio = forward > sideways ? sideways / forward : forward / sideways;
        float multiplier = MathHelper.sqrt(1.0F + MathHelper.square(ratio));
        return direction.multiply(Math.min(length * multiplier, 1.0F));
    }

    @Inject(
        at = {@At("HEAD")},
        method = {"isUsingItem()Z"},
        cancellable = true
    )
    private void onIsUsingItem(CallbackInfoReturnable<Boolean> cir) {
        if (this.hideNextItemUse) {
            cir.setReturnValue(false);
            this.hideNextItemUse = false;
        }
    }

    @Inject(
        at = {@At(
            value = "FIELD",
            target = "Lnet/minecraft/client/network/ClientPlayerEntity;ticksToNextAutojump:I",
            opcode = 180,
            ordinal = 0
        )},
        method = {"tickMovement()V"}
    )
    private void afterIsUsingItem(CallbackInfo ci) {
        this.hideNextItemUse = false;
    }

    @Inject(
        method = {"updatePostDeath"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void onDeathTicks(CallbackInfo ci) {
        if (((NoDeathAnimation) Modules.get().get(NoDeathAnimation.class)).isActive()) {
            ci.cancel();
            this.deathTime++;
            if (this.deathTime == 22) {
                this.remove(RemovalReason.KILLED);
            }
        }
    }
}
