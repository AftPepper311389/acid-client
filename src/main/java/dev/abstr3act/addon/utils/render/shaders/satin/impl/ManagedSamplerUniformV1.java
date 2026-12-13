package dev.abstr3act.addon.utils.render.shaders.satin.impl;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;

public final class ManagedSamplerUniformV1 extends ManagedSamplerUniformBase {
    public ManagedSamplerUniformV1(String name) {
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
        this.set(Integer.valueOf(textureName));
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
}
