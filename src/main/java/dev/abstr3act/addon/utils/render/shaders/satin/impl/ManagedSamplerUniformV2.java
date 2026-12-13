package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.SamplerUniformV2;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;

import java.util.function.IntSupplier;

public final class ManagedSamplerUniformV2 extends ManagedSamplerUniformBase implements SamplerUniformV2 {
    public ManagedSamplerUniformV2(String name) {
        super(name);
    }

    @Override
    public void set(AbstractTexture texture) {
        this.set((Object) texture);
    }

    @Override
    public void set(Framebuffer textureFbo) {
        this.set((Object) textureFbo);
    }

    @Override
    public void set(int textureName) {
        this.set((Object) Integer.valueOf(textureName));
    }

    @Override
    protected void set(Object value) {
        SamplerAccess[] targets = this.targets;
        if (targets.length > 0 && this.cachedValue != value) {
            for (SamplerAccess target : targets) {
                target.setSampler(this.name, value);
            }

            this.cachedValue = value;
        }
    }

    @Override
    public void set(IntSupplier value) {
        this.set((Object) value);
    }
}
