package dev.abstr3act.addon.mixin.accessor;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(RenderPipeline.class)
public interface IRenderPhaseMixin {
    @Accessor("location")
    Identifier getLocation();

    default String getName() {
        return this.getLocation().toString();
    }
}
