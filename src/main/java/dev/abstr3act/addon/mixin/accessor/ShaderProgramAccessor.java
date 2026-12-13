package dev.abstr3act.addon.mixin.accessor;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin({RenderPipeline.class})
public interface ShaderProgramAccessor {
    @Accessor("uniforms")
    List<RenderPipeline.UniformDescription> getUniformsHook();
}
