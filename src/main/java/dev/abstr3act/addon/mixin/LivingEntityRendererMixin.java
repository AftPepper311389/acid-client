package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.RotationUtil;
import dev.abstr3act.addon.utils.render.shaders.AnimationUtility;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public abstract class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState,
    M extends EntityModel<? super S>> {
    @Unique
    float yawA;
    @Unique
    float pitchA;

    @Inject(method = "updateRenderState", at = @At("TAIL"))
    private void acid$applySmoothedRotations(T entity, S state, float tickProgress, CallbackInfo ci) {
        if (entity.equals(MeteorClient.mc.player)) {
            float bodyYaw = this.changeYaw2(state.bodyYaw, entity);
            float headYaw = this.changeHeadYaw2(state.bodyYaw + state.relativeHeadYaw, entity);
            state.bodyYaw = bodyYaw;
            state.relativeHeadYaw = headYaw - bodyYaw;
            state.pitch = this.changePitch2(state.pitch, entity);
        }
    }

    @Unique
    public float changeYaw2(float oldValue, LivingEntity entity) {
        if (RotationUtil.currentYaw == null) {
            return oldValue;
        } else {
            this.yawA = AnimationUtility.ease(this.yawA, RotationUtil.currentYaw, 5.0F);
            return entity.equals(MeteorClient.mc.player) ? this.yawA : oldValue;
        }
    }

    @Unique
    public float changeHeadYaw2(float oldValue, LivingEntity entity) {
        if (RotationUtil.currentYaw == null) {
            return oldValue;
        } else {
            this.yawA = AnimationUtility.ease(this.yawA, RotationUtil.currentYaw, 5.0F);
            return entity.equals(MeteorClient.mc.player) ? this.yawA : oldValue;
        }
    }

    @Unique
    public float changePitch2(float oldValue, LivingEntity entity) {
        if (RotationUtil.currentPitch == null) {
            return oldValue;
        } else {
            this.pitchA = AnimationUtility.ease(this.pitchA, RotationUtil.currentPitch, 5.0F);
            return entity.equals(MeteorClient.mc.player) ? this.pitchA : oldValue;
        }
    }
}
