package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.render.shaders.satin.impl.SamplerAccess;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Mixin(RenderPipeline.class)
public abstract class MixinCoreShader implements SamplerAccess {
    @Unique
    private final Map<String, Object> acid$managedSamplers = new HashMap<>();

    @Shadow
    public abstract List<String> getSamplers();

    @Override
    public boolean hasSampler(String name) {
        return this.acid$getProgram().getSamplers().contains(name);
    }

    @Override
    public List<String> getSamplerNames() {
        return List.copyOf(this.acid$getProgram().getSamplers());
    }

    @Override
    public List<Integer> getSamplerShaderLocs() {
        List<Integer> indices = new ArrayList<>();
        for (int i = 0; i < this.acid$getProgram().getSamplers().size(); i++) indices.add(i);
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
    private RenderPipeline acid$getProgram() {
        return (RenderPipeline) (Object) this;
    }
}
