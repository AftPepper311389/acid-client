package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.gl.PostEffectProcessor;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import net.minecraft.util.Identifier;

import java.util.List;
import java.util.Map;

@Mixin({PostEffectProcessor.class})
public interface IPostEffectProcessor {
    @Accessor("passes")
    List<PostEffectPass> getPasses();

    @Accessor("framebuffers")
    Map<Identifier, Framebuffer> getFramebuffers();

    @Accessor("internalTargets")
    Map<Identifier, PostEffectPipeline.Targets> getInternalTargets();
}
