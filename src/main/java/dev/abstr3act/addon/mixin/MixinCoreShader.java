package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.render.shaders.satin.impl.SamplerAccess;
import net.minecraft.client.gl.GlUniform;
import net.minecraft.client.gl.ShaderProgram;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(ShaderProgram.class)
public abstract class MixinCoreShader implements SamplerAccess {
    @Unique
    private final Map<String, Object> acid$managedSamplers = new HashMap<>();

    @Override
    public boolean hasSampler(String name) {
        return this.acid$getProgram().getUniforms().get(name) instanceof GlUniform.Sampler;
    }

    @Override
    public List<String> getSamplerNames() {
        return this.acid$getProgram().getUniforms().entrySet().stream()
            .filter(entry -> entry.getValue() instanceof GlUniform.Sampler)
            .map(Map.Entry::getKey)
            .toList();
    }

    @Override
    public List<Integer> getSamplerShaderLocs() {
        List<Integer> indices = new ArrayList<>();
        this.acid$getProgram().getUniforms().values().forEach(uniform -> {
            if (uniform instanceof GlUniform.Sampler sampler) indices.add(sampler.samplerIndex());
        });
        return indices;
    }

    @Override
    public void setSampler(String name, Object value) {
        if (!this.hasSampler(name)) {
            throw new IllegalArgumentException("Shader sampler is not declared: " + name);
        }
        this.acid$managedSamplers.put(name, value);
    }

    @Override
    public Object getSamplerValue(String name) {
        return this.acid$managedSamplers.get(name);
    }

    @Unique
    private ShaderProgram acid$getProgram() {
        return (ShaderProgram) (Object) this;
    }
}
