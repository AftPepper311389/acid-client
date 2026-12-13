package dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

public interface SamplerUniformV2 extends SamplerUniform {
    void set(IntSupplier var1);

    void set(Supplier<?> sampler);
}
