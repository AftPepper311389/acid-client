package net.minecraft.client.render;

import dev.abstr3act.addon.utils.RenderStateCompat;

/** Compatibility entry point for legacy buffer draws on the 1.21.11 GPU render backend. */
public final class BufferRenderer {
    private BufferRenderer() {}

    public static void drawWithGlobalProgram(BuiltBuffer buffer) {
        RenderStateCompat.draw(buffer);
    }

    public static void draw(BuiltBuffer buffer) {
        RenderStateCompat.draw(buffer);
    }
}
