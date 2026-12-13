package dev.abstr3act.addon.utils.render;

import dev.abstr3act.addon.utils.RenderStateCompat;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.util.Identifier;

import java.awt.Color;
import java.util.ArrayDeque;

/**
 * Native GUI submission bridge for HUD rendering on Minecraft 1.21.11.
 *
 * All methods in this class record GUI elements through DrawContext. They do not
 * create GPU buffers, map buffers, or open nested render passes.
 */
public final class MobileHudRenderer {
    private static final ThreadLocal<ArrayDeque<DrawContext>> ACTIVE = ThreadLocal.withInitial(ArrayDeque::new);

    private MobileHudRenderer() {}

    public static void begin(DrawContext context) {
        ACTIVE.get().push(context);
    }

    public static void end() {
        ArrayDeque<DrawContext> stack = ACTIVE.get();
        if (!stack.isEmpty()) stack.pop();
        if (stack.isEmpty()) ACTIVE.remove();
    }

    public static boolean isActive() {
        return !ACTIVE.get().isEmpty();
    }

    private static DrawContext context() {
        ArrayDeque<DrawContext> stack = ACTIVE.get();
        return stack.isEmpty() ? null : stack.peek();
    }

    private static int left(double x) { return (int) Math.floor(x); }
    private static int top(double y) { return (int) Math.floor(y); }
    private static int right(double x) { return (int) Math.ceil(x); }
    private static int bottom(double y) { return (int) Math.ceil(y); }

    public static void rect(double x, double y, double width, double height, int color) {
        DrawContext ctx = context();
        if (ctx == null || width <= 0 || height <= 0) return;
        ctx.fill(left(x), top(y), right(x + width), bottom(y + height), color);
    }

    public static void gradient(double x, double y, double width, double height, Color start, Color end, boolean horizontal) {
        DrawContext ctx = context();
        if (ctx == null || width <= 0 || height <= 0) return;
        int steps = Math.max(1, Math.min(64, (int) Math.ceil(horizontal ? width : height)));
        for (int i = 0; i < steps; i++) {
            float t0 = i / (float) steps;
            float t1 = (i + 1) / (float) steps;
            Color c = mix(start, end, (t0 + t1) * 0.5f);
            if (horizontal) {
                double x0 = x + width * t0;
                double x1 = x + width * t1;
                rect(x0, y, Math.max(1, x1 - x0), height, c.getRGB());
            } else {
                double y0 = y + height * t0;
                double y1 = y + height * t1;
                rect(x, y0, width, Math.max(1, y1 - y0), c.getRGB());
            }
        }
    }

    public static void rounded(double x, double y, double width, double height, double radius, int color) {
        if (width <= 0 || height <= 0) return;
        double r = Math.max(0, Math.min(radius, Math.min(width, height) / 2.0));
        if (r < 0.75) {
            rect(x, y, width, height, color);
            return;
        }
        int rows = Math.max(1, Math.min(48, (int) Math.ceil(height)));
        double rowHeight = height / rows;
        for (int row = 0; row < rows; row++) {
            double py = (row + 0.5) * rowHeight;
            double inset = 0;
            if (py < r) {
                double dy = r - py;
                inset = r - Math.sqrt(Math.max(0, r * r - dy * dy));
            } else if (py > height - r) {
                double dy = py - (height - r);
                inset = r - Math.sqrt(Math.max(0, r * r - dy * dy));
            }
            rect(x + inset, y + row * rowHeight, Math.max(0, width - inset * 2), rowHeight + 0.25, color);
        }
    }

    public static void outline(double x, double y, double width, double height, double radius, int color, double thickness) {
        double t = Math.max(1, thickness);
        // Use native GUI edge strips; never paint a filled rectangle underneath the outline.
        rect(x, y, width, t, color);
        rect(x, y + height - t, width, t, color);
        rect(x, y + t, t, Math.max(0, height - 2 * t), color);
        rect(x + width - t, y + t, t, Math.max(0, height - 2 * t), color);
    }

    public static void shadow(double x, double y, double width, double height, int radius, Color color) {
        int layers = Math.max(1, Math.min(10, radius));
        for (int i = layers; i >= 1; i--) {
            float fade = (layers - i + 1) / (float) (layers * layers) * 2.0f;
            int alpha = Math.min(255, Math.round(color.getAlpha() * fade));
            Color layer = new Color(color.getRed(), color.getGreen(), color.getBlue(), alpha);
            rounded(x - i, y - i, width + i * 2.0, height + i * 2.0, Math.max(0, i * 0.65), layer.getRGB());
        }
    }

    public static void roundedBlur(double x, double y, double width, double height, double radius, Color color, float strength, float opacity) {
        int spread = Math.max(0, Math.min(24, Math.round(strength)));
        if (spread > 0 && opacity > 0) {
            Color blur = new Color(color.getRed(), color.getGreen(), color.getBlue(),
                Math.max(0, Math.min(255, Math.round(color.getAlpha() * opacity * 0.16f))));
            shadow(x, y, width, height, spread, blur);
        }
        rounded(x, y, width, height, radius, color.getRGB());
    }

    public static void circle(double centerX, double centerY, double radius, int color) {
        rounded(centerX - radius, centerY - radius, radius * 2, radius * 2, radius, color);
    }

    public static void enableScissor(int x, int y, int width, int height) {
        DrawContext ctx = context();
        if (ctx != null) ctx.enableScissor(x, y, x + width, y + height);
    }

    public static void disableScissor() {
        DrawContext ctx = context();
        if (ctx != null) ctx.disableScissor();
    }

    public static double text(String value, double x, double y, int color, boolean shadow, float scale) {
        DrawContext ctx = context();
        if (ctx == null || value == null || value.isEmpty()) return 0;
        net.minecraft.client.font.TextRenderer renderer = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        org.joml.Matrix3x2fStack matrices = ctx.getMatrices();
        matrices.pushMatrix();
        try {
            matrices.translate((float) x, (float) y);
            matrices.scale(scale, scale);
            ctx.drawText(renderer, value, 0, 0, color, shadow);
        } finally {
            matrices.popMatrix();
        }
        return renderer.getWidth(value) * scale;
    }

    public static void texture(double x, double y, double width, double height, float u, float v,
                               double regionWidth, double regionHeight, double textureWidth, double textureHeight, int color) {
        texture(RenderStateCompat.getShaderTexture(), x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight, color);
    }

    public static void texture(Identifier texture, double x, double y, double width, double height, float u, float v,
                               double regionWidth, double regionHeight, double textureWidth, double textureHeight, int color) {
        DrawContext ctx = context();
        if (ctx == null || texture == null || width == 0 || height == 0) {
            rect(x, y, width, height, color);
            return;
        }
        if (width < 0) {
            x += width;
            width = -width;
            u += (float) regionWidth;
            regionWidth = -regionWidth;
        }
        if (height < 0) {
            y += height;
            height = -height;
            v += (float) regionHeight;
            regionHeight = -regionHeight;
        }
        color = RenderStateCompat.applyShaderColor(color);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, texture,
            left(x), top(y), u, v, right(width), bottom(height),
            right(regionWidth), bottom(regionHeight), right(textureWidth), bottom(textureHeight), color);
    }

    public static void textureGradient(double x, double y, double width, double height, float u, float v,
                                       double regionWidth, double regionHeight, double textureWidth, double textureHeight,
                                       Color topLeft, Color topRight, Color bottomRight, Color bottomLeft) {
        Color average = new Color(
            (topLeft.getRed() + topRight.getRed() + bottomRight.getRed() + bottomLeft.getRed()) / 4,
            (topLeft.getGreen() + topRight.getGreen() + bottomRight.getGreen() + bottomLeft.getGreen()) / 4,
            (topLeft.getBlue() + topRight.getBlue() + bottomRight.getBlue() + bottomLeft.getBlue()) / 4,
            (topLeft.getAlpha() + topRight.getAlpha() + bottomRight.getAlpha() + bottomLeft.getAlpha()) / 4);
        texture(x, y, width, height, u, v, regionWidth, regionHeight, textureWidth, textureHeight, average.getRGB());
    }

    public static void gradientRect(double left, double top, double right, double bottom,
                                    Color leftBottom, Color leftTop, Color rightBottom, Color rightTop) {
        DrawContext ctx = context();
        if (ctx == null || right <= left || bottom <= top) return;
        int steps = Math.max(1, Math.min(32, (int) Math.ceil(right - left)));
        for (int i = 0; i < steps; i++) {
            float t0 = i / (float) steps;
            float t1 = (i + 1) / (float) steps;
            float tm = (t0 + t1) * 0.5f;
            Color upper = mix(leftTop, rightTop, tm);
            Color lower = mix(leftBottom, rightBottom, tm);
            int x1 = (int) Math.floor(left + (right - left) * t0);
            int x2 = (int) Math.ceil(left + (right - left) * t1);
            ctx.fillGradient(x1, (int) Math.floor(top), x2, (int) Math.ceil(bottom), upper.getRGB(), lower.getRGB());
        }
    }

    private static Color mix(Color a, Color b, float t) {
        t = Math.max(0, Math.min(1, t));
        return new Color(
            Math.round(a.getRed() + (b.getRed() - a.getRed()) * t),
            Math.round(a.getGreen() + (b.getGreen() - a.getGreen()) * t),
            Math.round(a.getBlue() + (b.getBlue() - a.getBlue()) * t),
            Math.round(a.getAlpha() + (b.getAlpha() - a.getAlpha()) * t));
    }
}