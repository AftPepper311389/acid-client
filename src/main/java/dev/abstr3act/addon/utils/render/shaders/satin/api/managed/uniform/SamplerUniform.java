package dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform;

import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.texture.GlTexture;
import com.mojang.blaze3d.textures.GpuTexture;

public interface SamplerUniform {
    void set(AbstractTexture var1);

    default void set(GpuTexture texture) { this.set(((GlTexture) texture).getGlId()); }

    void set(Framebuffer var1);

    void set(int var1);
}
