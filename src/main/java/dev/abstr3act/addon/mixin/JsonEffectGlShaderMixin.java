package dev.abstr3act.addon.mixin;

import dev.abstr3act.addon.utils.render.shaders.satin.impl.SamplerAccess;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.util.Handle;
import net.minecraft.util.Identifier;
import net.minecraft.client.render.FramePass;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

@Mixin(PostEffectPass.class)
public abstract class JsonEffectGlShaderMixin implements SamplerAccess {
    @Accessor("samplers")
    public abstract List<PostEffectPass.Sampler> acid$getSamplers();

    @Override
    public boolean hasSampler(String name) {
        return this.getSamplerNames().contains(name);
    }

    @Override
    public List<String> getSamplerNames() {
        return this.acid$getSamplers().stream().map(PostEffectPass.Sampler::samplerName).toList();
    }

    @Override
    public List<Integer> getSamplerShaderLocs() {
        List<PostEffectPass.Sampler> samplers = this.acid$getSamplers();
        List<Integer> indices = new ArrayList<>(samplers.size());
        for (int i = 0; i < samplers.size(); i++) indices.add(i);
        return indices;
    }

    @Override
    public void setSampler(String name, Object value) {
        for (int i = 0; i < this.acid$getSamplers().size(); i++) {
            PostEffectPass.Sampler sampler = this.acid$getSamplers().get(i);
            if (!sampler.samplerName().equals(name)) continue;

            PostEffectPass.Sampler delegate = sampler instanceof ManagedSampler managedSampler
                ? managedSampler.delegate
                : sampler;
            this.acid$getSamplers().set(i, new ManagedSampler(delegate, value));
            return;
        }

        throw new IllegalArgumentException("Post-effect sampler is not declared: " + name);
    }

    @Override
    public Object getSamplerValue(String name) {
        for (PostEffectPass.Sampler sampler : this.acid$getSamplers()) {
            if (sampler.samplerName().equals(name) && sampler instanceof ManagedSampler managedSampler) {
                return managedSampler.value;
            }
        }
        return null;
    }

    private record ManagedSampler(PostEffectPass.Sampler delegate, Object value) implements PostEffectPass.Sampler {
        @Override
        public void preRender(FramePass pass, Map<Identifier, Handle<Framebuffer>> internalTargets) {
            this.delegate.preRender(pass, internalTargets);
        }

        @Override
        public GpuTextureView getTexture(Map<Identifier, Handle<Framebuffer>> internalTargets) {
            Object texture = this.value instanceof java.util.function.IntSupplier supplier
                ? supplier.getAsInt()
                : this.value;
            if (texture instanceof AbstractTexture abstractTexture) {
                return abstractTexture.getGlTextureView();
            }
            if (texture instanceof Framebuffer framebuffer) {
                GpuTextureView view = framebuffer.getColorAttachmentView();
                if (view == null) throw new IllegalStateException("Framebuffer has no color attachment");
                return view;
            }
            if (texture instanceof GpuTextureView view) return view;
            if (texture instanceof Integer) {
                throw new IllegalArgumentException("Integer OpenGL texture IDs are not valid GPU texture handles");
            }
            throw new IllegalArgumentException("Unsupported managed sampler value: " + Objects.toString(texture));
        }

        @Override
        public String samplerName() {
            return this.delegate.samplerName();
        }

        @Override
        public boolean bilinear() {
            return this.delegate.bilinear();
        }
    }
}
