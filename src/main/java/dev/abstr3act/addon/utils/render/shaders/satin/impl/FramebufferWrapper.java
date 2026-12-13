package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import com.mojang.logging.LogUtils;
import com.mojang.blaze3d.systems.RenderSystem;
import dev.abstr3act.addon.mixin.accessor.IPostEffectProcessor;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ManagedFramebuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;

public final class FramebufferWrapper implements ManagedFramebuffer {
    private final String name;
    private PostEffectProcessor shaderEffect;
    private Identifier targetId;

    FramebufferWrapper(String name) {
        this.name = name;
    }

    void findTarget(PostEffectProcessor shaderEffect) {
        if (shaderEffect == null) {
            this.shaderEffect = null;
            this.targetId = null;
        } else {
            Identifier id = Identifier.of(this.name);
            IPostEffectProcessor access = (IPostEffectProcessor) shaderEffect;
            PostEffectPipeline.Targets targets = access.getInternalTargets().get(id);
            if (targets == null || !targets.persistent()) {
                this.shaderEffect = null;
                this.targetId = null;
                LogUtils.getLogger().warn("No persistent target framebuffer found with name {} in shader effect {}", id, shaderEffect);
            } else {
                this.shaderEffect = shaderEffect;
                this.targetId = id;
            }
        }
    }

    public String getName() {
        return this.name;
    }

    @Override
    public Framebuffer getFramebuffer() {
        if (this.shaderEffect == null || this.targetId == null) return null;
        return ((IPostEffectProcessor) this.shaderEffect).getFramebuffers().get(this.targetId);
    }

    @Override
    public void beginWrite(boolean updateViewport) {
        Framebuffer framebuffer = this.getFramebuffer();
        if (framebuffer != null) {
            RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
            RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
        }
    }

    @Override
    public void draw() {
        Window window = MinecraftClient.getInstance().getWindow();
        this.draw(window.getFramebufferWidth(), window.getFramebufferHeight(), true);
    }

    @Override
    public void draw(int width, int height, boolean disableBlend) {
        Framebuffer framebuffer = this.getFramebuffer();
        if (framebuffer != null) {
            framebuffer.drawBlit(MinecraftClient.getInstance().getFramebuffer().getColorAttachmentView());
        }
    }

    @Override
    public void clear() {
        this.clear((net.minecraft.util.Util.getOperatingSystem() == net.minecraft.util.Util.OperatingSystem.OSX));
    }

    @Override
    public void clear(boolean swallowErrors) {
        Framebuffer framebuffer = this.getFramebuffer();
        if (framebuffer != null) {
            var encoder = RenderSystem.getDevice().createCommandEncoder();
            if (framebuffer.useDepthAttachment) {
                encoder.clearColorAndDepthTextures(
                    framebuffer.getColorAttachment(),
                    0,
                    framebuffer.getDepthAttachment(),
                    1.0
                );
            } else {
                encoder.clearColorTexture(framebuffer.getColorAttachment(), 0);
            }
        }
    }
}
