package dev.abstr3act.addon.mixin;

import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Screen.class})
public abstract class MixinScreen {
    @Inject(
        method = {"renderPanoramaBackground"},
        at = {@At("HEAD")},
        cancellable = true
    )
    public void renderPanoramaBackgroundHook(DrawContext context, float delta, CallbackInfo ci) {
        if (MeteorClient.mc.world == null) {
            float screenWidth = MeteorClient.mc.getWindow().getScaledWidth();
            float screenHeight = MeteorClient.mc.getWindow().getScaledHeight();
            float scaleFactor = 1.2F;
            float scaledWidth = screenWidth * scaleFactor;
            float scaledHeight = screenHeight * scaleFactor;
            float maxOffsetX = (scaledWidth - screenWidth) / 2.0F;
            float maxOffsetY = (scaledHeight - screenHeight) / 2.0F;
            Identifier background = Identifier.of("acid", "gui/bg_7.png");
            context.drawTexture(
                RenderPipelines.GUI_TEXTURED,
                background,
                Math.round(-maxOffsetX),
                Math.round(-maxOffsetY),
                0.0F,
                0.0F,
                Math.round(scaledWidth),
                Math.round(scaledHeight),
                1920,
                1080
            );
            ci.cancel();
        }
    }
}
