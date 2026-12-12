package dev.abstr3act.addon.utils.render;

import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix3x2fStack;

/**
 * Bridges the 2D matrix stack exposed by the 1.21.11 HUD renderer to the
 * legacy MatrixStack-based addon drawing helpers. The caller's transform is
 * copied into a temporary 4x4 stack; drawing helpers do not mutate the
 * original HUD stack.
 */
public final class MatrixStackCompat {
    private MatrixStackCompat() {
    }

    public static MatrixStack from(Matrix3x2fStack matrices) {
        MatrixStack stack = new MatrixStack();
        stack.peek().getPositionMatrix().set(matrices);
        return stack;
    }
}
