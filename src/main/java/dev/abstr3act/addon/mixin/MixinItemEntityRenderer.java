package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.modules.Amrita.TwoDItem;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.EntityRendererFactory.Context;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RotationAxis;
import net.minecraft.util.math.random.Random;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemEntityRenderer.class)
public abstract class MixinItemEntityRenderer extends EntityRenderer<ItemEntity, ItemEntityRenderState> {
    @Final
    @Shadow
    private Random random;

    protected MixinItemEntityRenderer(Context ctx) {
        super(ctx);
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void acid$renderDroppedItem(ItemEntityRenderState state, MatrixStack matrices,
                                        OrderedRenderCommandQueue queue, CameraRenderState cameraState,
                                        CallbackInfo ci) {
        if (!((TwoDItem) Modules.get().get(TwoDItem.class)).isActive()) return;

        ci.cancel();
        matrices.push();
        int amount = Math.max(1, state.renderedAmount);
        this.random.setSeed(state.seed);

        float bob = MathHelper.sin(state.age / 10.0F + state.uniqueOffset) * 0.1F + 0.1F;
        matrices.translate(0.0F, bob + 0.25F, 0.0F);

        double dx = state.x - cameraState.pos.x;
        double dy = state.y - cameraState.pos.y;
        double dz = state.z - cameraState.pos.z;
        double horizontalDistance = Math.sqrt(dx * dx + dz * dz);
        float pitch = (float) MathHelper.wrapDegrees(-Math.toDegrees(Math.atan2(dy, horizontalDistance)));
        float yaw = (float) (Math.atan2(dz, -dx) * (180.0 / Math.PI) - 90.0);
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(yaw));
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(pitch));

        matrices.scale(1.1F, 1.1F, 1.1F);
        boolean sideLit = state.itemRenderState.isSideLit();
        for (int index = 0; index < amount; index++) {
            matrices.push();
            if (index > 0) {
                float offset = sideLit ? 0.15F : 0.075F;
                matrices.translate(
                    (this.random.nextFloat() * 2.0F - 1.0F) * offset,
                    (this.random.nextFloat() * 2.0F - 1.0F) * offset,
                    sideLit ? (this.random.nextFloat() * 2.0F - 1.0F) * offset : 0.0F
                );
            }
            state.itemRenderState.render(matrices, queue, state.light, OverlayTexture.DEFAULT_UV, state.seed + index);
            matrices.pop();
        }
        matrices.pop();
    }
}
