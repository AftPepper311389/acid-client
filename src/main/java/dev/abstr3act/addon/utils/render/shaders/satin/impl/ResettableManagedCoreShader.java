package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import com.google.common.base.Preconditions;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.logging.LogUtils;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ManagedCoreShader;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.SamplerUniform;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import com.mojang.blaze3d.vertex.VertexFormat;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public final class ResettableManagedCoreShader extends ResettableManagedShaderBase<RenderPipeline>
    implements ManagedCoreShader, SamplerAccess {
    private final Consumer<ManagedCoreShader> initCallback;
    private final VertexFormat vertexFormat;
    private final Map<String, ManagedSamplerUniformV1> managedSamplers = new HashMap<>();
    private final Map<String, Object> samplerValues = new HashMap<>();

    public ResettableManagedCoreShader(Identifier location, VertexFormat vertexFormat,
                                       Consumer<ManagedCoreShader> initCallback) {
        super(location);
        this.vertexFormat = vertexFormat;
        this.initCallback = initCallback;
    }

    @Override
    protected RenderPipeline parseShader(ResourceFactory resourceManager, net.minecraft.client.MinecraftClient mc,
                                         Identifier location) throws IOException {
        return this.createPipeline(null);
    }

    private RenderPipeline createPipeline(ManagedUniformBase additionalUniform) {
        Identifier pipelineLocation = this.getLocation().withPath("pipeline/" + this.getLocation().getPath());
        Identifier fragmentLocation = this.getLocation().withPath("core/" + this.getLocation().getPath());
        RenderPipeline.Builder builder = RenderPipeline.builder(RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
            .withLocation(pipelineLocation)
            .withVertexShader("core/position")
            .withFragmentShader(fragmentLocation)
            .withBlend(BlendFunction.TRANSLUCENT)
            .withVertexFormat(this.vertexFormat, VertexFormat.DrawMode.QUADS);

        Set<String> uniforms = new HashSet<>();
        Set<String> samplers = new HashSet<>();
        for (ManagedUniformBase uniform : this.getManagedUniforms()) {
            if (uniform instanceof ManagedUniform managedUniform) {
                if (uniforms.add(managedUniform.getBlockName())) {
                    builder.withUniform(managedUniform.getBlockName(), UniformType.UNIFORM_BUFFER);
                }
            } else if (uniform instanceof ManagedSamplerUniformBase sampler) {
                if (samplers.add(sampler.getName())) {
                    builder.withSampler(sampler.getName());
                }
            }
        }

        if (additionalUniform instanceof ManagedUniform managedUniform) {
            if (uniforms.add(managedUniform.getBlockName())) {
                builder.withUniform(managedUniform.getBlockName(), UniformType.UNIFORM_BUFFER);
            }
        } else if (additionalUniform instanceof ManagedSamplerUniformBase sampler) {
            if (samplers.add(sampler.getName())) {
                builder.withSampler(sampler.getName());
            }
        }

        return RenderPipelines.register(builder.build());
    }

    @Override
    public void setup(int newWidth, int newHeight) {
        Preconditions.checkNotNull(this.shader);
        this.shader = this.createPipeline(null);

        for (ManagedUniformBase uniform : this.getManagedUniforms()) {
            this.setupUniform(uniform, this.shader);
        }

        this.initCallback.accept(this);
    }

    @Override
    public RenderPipeline getProgram() {
        return this.shader;
    }

    @Override
    public Map<String, GpuBuffer> getUniformBuffers() {
        Map<String, GpuBuffer> buffers = new HashMap<>();
        for (ManagedUniformBase uniform : this.getManagedUniforms()) {
            if (uniform instanceof ManagedUniform managedUniform && managedUniform.getGpuBuffer() != null) {
                buffers.put(managedUniform.getBlockName(), managedUniform.getGpuBuffer());
            }
        }
        return buffers;
    }

    @Override
    public Map<String, Object> getSamplerValues() {
        return Map.copyOf(this.samplerValues);
    }

    protected boolean setupUniform(ManagedUniformBase uniform, RenderPipeline ignored) {
        this.shader = this.createPipeline(uniform);
        return uniform.findUniformTarget(this);
    }

    @Override
    public SamplerUniform findSampler(String samplerName) {
        return this.manageUniform(this.managedSamplers, ManagedSamplerUniformV1::new, samplerName, "sampler");
    }

    @Override
    public boolean hasSampler(String name) {
        return this.shader != null && this.shader.getSamplers().contains(name);
    }

    @Override
    public List<String> getSamplerNames() {
        return this.shader == null ? List.of() : this.shader.getSamplers();
    }

    @Override
    public List<Integer> getSamplerShaderLocs() {
        List<Integer> locations = new ArrayList<>();
        for (int i = 0; i < this.getSamplerNames().size(); i++) {
            locations.add(i);
        }
        return locations;
    }

    @Override
    public void setSampler(String name, Object value) {
        if (!this.hasSampler(name)) {
            throw new IllegalArgumentException("Shader sampler is not declared: " + name);
        }
        this.samplerValues.put(name, value);
    }

    @Override
    public Object getSamplerValue(String name) {
        return this.samplerValues.get(name);
    }

    @Override
    protected void logInitError(IOException e) {
        LogUtils.getLogger().error("Could not create shader pipeline {}", this.getLocation(), e);
    }
}
