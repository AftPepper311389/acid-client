package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.shader.IShaderEffect;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.PostEffectPipeline;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Mixin(PostEffectProcessor.class)
public class MixinShaderEffect implements IShaderEffect {
    @Unique
    private final List<Identifier> acid$fakedBufferIds = new ArrayList<>();

    @Final
    @Mutable
    @Shadow
    private Map<Identifier, Framebuffer> framebuffers;

    @Final
    @Mutable
    @Shadow
    private Map<Identifier, PostEffectPipeline.Targets> internalTargets;

    @Override
    public void testify$addFakeTargetHook(String name, Framebuffer buffer) {
        Identifier id = Identifier.of(name);
        Framebuffer previousFramebuffer = this.framebuffers.get(id);
        if (previousFramebuffer != buffer) {
            if (previousFramebuffer != null) {
                this.acid$fakedBufferIds.remove(id);
            }

            this.framebuffers = new HashMap<>(this.framebuffers);
            this.internalTargets = new HashMap<>(this.internalTargets);
            this.framebuffers.put(id, buffer);
            this.internalTargets.put(id, new PostEffectPipeline.Targets(
                Optional.of(buffer.textureWidth),
                Optional.of(buffer.textureHeight),
                true,
                0
            ));
            this.acid$fakedBufferIds.add(id);
        }
    }

    @Inject(method = "close", at = @At("HEAD"))
    private void deleteFakeBuffersHook(CallbackInfo ci) {
        for (Identifier fakedBufferId : this.acid$fakedBufferIds) {
            this.framebuffers.remove(fakedBufferId);
            this.internalTargets.remove(fakedBufferId);
        }
        this.acid$fakedBufferIds.clear();
    }
}
