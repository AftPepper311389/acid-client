package dev.abstr3act.addon.utils.render.shaders.satin.api.managed;

import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.UniformFinder;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;

import java.util.Map;

public interface ManagedCoreShader extends UniformFinder {
    RenderPipeline getProgram();

    Map<String, GpuBuffer> getUniformBuffers();

    Map<String, Object> getSamplerValues();

    void release();
}
