package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.modules.Compassion.AutoLag;
import meteordevelopment.meteorclient.systems.modules.Modules;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntityRenderer.class})
public abstract class ItemEntityRendererMixin {
    @Inject(
        method = {"render"},
        at = {@At("HEAD")},
        cancellable = true
    )
    private void cancelRender(ItemEntityRenderState state, MatrixStack matrices, OrderedRenderCommandQueue queue,
                              CameraRenderState cameraState, CallbackInfo ci) {
        if (((AutoLag) Modules.get().get(AutoLag.class)).isActive()) {
            ci.cancel();
        }
    }
}
