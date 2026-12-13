package dev.abstr3act.addon.utils;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import dev.abstr3act.addon.mixin.accessor.IRenderPhaseMixin;

public final class RenderPipelineCompat {
    private RenderPipelineCompat() {}

    public static String getName(RenderPipeline pipeline) {
        return ((IRenderPhaseMixin) pipeline).getLocation().toString();
    }
}
