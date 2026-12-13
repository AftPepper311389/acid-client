package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.SamplerUniformV2;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;

import java.util.function.IntSupplier;
import java.util.function.Supplier;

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
    public void set(GpuTexture texture) {
        this.set((Object) texture);
    }

    @Override
    public void set(GpuTextureView textureView) {
        this.set((Object) textureView);
    }

    @Override
    public void set(int textureName) {
        this.set((Object) Integer.valueOf(textureName));
    }

    @Override
    protected void set(Object value) {
        SamplerAccess[] targets = this.targets;
        if (this.cachedValue != value) {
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

    @Override
    public void set(Supplier<?> value) {
        this.set((Object) value);
    }
}
