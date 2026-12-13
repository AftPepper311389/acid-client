package dev.abstr3act.addon.mixin.accessor;

import net.minecraft.client.gl.PostEffectPass;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.List;

@Mixin({PostEffectPass.class})
public interface IPostProcessShader {
    @Mutable
    @Accessor("samplers")
    void setInput(List<PostEffectPass.Sampler> samplers);

    @Mutable
    @Accessor("outputTargetId")
    void setOutput(Identifier targetId);

    @Accessor("samplers")
    List<PostEffectPass.Sampler> getInput();

    @Accessor("outputTargetId")
    Identifier getOutput();
}
