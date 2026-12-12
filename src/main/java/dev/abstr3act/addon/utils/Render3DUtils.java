package dev.abstr3act.addon.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.abstr3act.addon.enums.ColorMode;
import dev.abstr3act.addon.utils.color.Color;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.utils.render.color.SettingColor;
import net.minecraft.client.render.*;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public class Render3DUtils {
    private static float prevCircleStep;
    private static float circleStep;

    public static void updateJello(float step) {
        prevCircleStep = circleStep;
        circleStep += step;
    }

    public static void drawJello(MatrixStack matrix, Entity target, SettingColor color, int segments) {
        drawJelloStrip(matrix, target, segments, i -> color);
    }

    public static void drawCircle(MatrixStack matrix, Entity target, int segments, double customRadius) {
        double tickDelta = MeteorClient.mc.getRenderTickCounter().getTickProgress(true);
        Vec3d camera = MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos();
        double x = target.lastX + (target.getX() - target.lastX) * tickDelta - camera.x;
        double y = target.lastY + (target.getY() - target.lastY) * tickDelta - camera.y;
        double z = target.lastZ + (target.getZ() - target.lastZ) * tickDelta - camera.z;
        double radius = customRadius > 0.0 ? customRadius :
            (target.getBoundingBox().maxX - target.getBoundingBox().minX + target.getBoundingBox().maxZ - target.getBoundingBox().minZ) * 0.5;
        Renderer3D renderer = new Renderer3D();
        renderer.begin();
        for (int i = 0; i < segments; i++) {
            double a = i * Math.PI * 2.0 / segments;
            double b = (i + 1) * Math.PI * 2.0 / segments;
            renderer.line(x + Math.cos(a) * radius, y, z + Math.sin(a) * radius,
                x + Math.cos(b) * radius, y, z + Math.sin(b) * radius,
                new meteordevelopment.meteorclient.utils.render.color.Color(255, 255, 255, 255));
        }
        renderer.end();
        renderer.render(matrix, 1.0F);
    }

    public static void drawJelloRainbow(MatrixStack matrix, Entity target, SettingColor color, int segments) {
        drawJelloStrip(matrix, target, segments, i -> {
            float angle = (float) (i * Math.PI * 2.0 / segments);
            float red = (float) (Math.sin(angle) * 0.5 + 0.5);
            float green = (float) (Math.sin(angle + 2.0F) * 0.5 + 0.5);
            float blue = (float) (Math.sin(angle + 4.0F) * 0.5 + 0.5);
            return new SettingColor((int) (red * 255.0F), (int) (green * 255.0F), (int) (blue * 255.0F), color.a);
        });
    }

    public static void drawJello(MatrixStack matrix, Entity target, SettingColor colorStart, SettingColor colorEnd, int segments) {
        drawJelloStrip(matrix, target, segments, i -> {
            float half = Math.max(1.0F, segments / 2.0F);
            float t = i <= segments / 2 ? i / half : (segments - i) / half;
            t = MathHelper.clamp(t, 0.0F, 1.0F);
            return new SettingColor(
                (int) (colorStart.r + t * (colorEnd.r - colorStart.r)),
                (int) (colorStart.g + t * (colorEnd.g - colorStart.g)),
                (int) (colorStart.b + t * (colorEnd.b - colorStart.b)),
                (int) (colorStart.a + t * (colorEnd.a - colorStart.a))
            );
        });
    }

    private static void drawJelloStrip(MatrixStack matrix, Entity target, int segments, java.util.function.IntFunction<SettingColor> colorAt) {
        double tickDelta = MeteorClient.mc.getRenderTickCounter().getTickProgress(true);
        Vec3d camera = MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos();
        double x = target.lastX + (target.getX() - target.lastX) * tickDelta - camera.x;
        double baseY = target.lastY + (target.getY() - target.lastY) * tickDelta - camera.y;
        double z = target.lastZ + (target.getZ() - target.lastZ) * tickDelta - camera.z;
        double previous = prevCircleStep + (circleStep - prevCircleStep) * tickDelta;
        double bottomY = baseY + absSinAnimation(previous - 0.45F) * target.getHeight();
        double topY = baseY + absSinAnimation(previous) * target.getHeight();
        double radius = (target.getBoundingBox().maxX - target.getBoundingBox().minX
            + target.getBoundingBox().maxZ - target.getBoundingBox().minZ) * 0.5;
        Renderer3D renderer = new Renderer3D();
        renderer.begin();
        for (int i = 0; i < segments; i++) {
            double a = i * Math.PI * 2.0 / segments;
            double b = (i + 1) * Math.PI * 2.0 / segments;
            double x1 = x + Math.cos(a) * radius;
            double z1 = z + Math.sin(a) * radius;
            double x2 = x + Math.cos(b) * radius;
            double z2 = z + Math.sin(b) * radius;
            SettingColor ca = colorAt.apply(i);
            SettingColor cb = colorAt.apply(i + 1);
            meteordevelopment.meteorclient.utils.render.color.Color topLeft =
                new meteordevelopment.meteorclient.utils.render.color.Color(ca.r, ca.g, ca.b, ca.a);
            meteordevelopment.meteorclient.utils.render.color.Color topRight =
                new meteordevelopment.meteorclient.utils.render.color.Color(cb.r, cb.g, cb.b, cb.a);
            meteordevelopment.meteorclient.utils.render.color.Color fadeLeft =
                new meteordevelopment.meteorclient.utils.render.color.Color(ca.r, ca.g, ca.b, 0);
            meteordevelopment.meteorclient.utils.render.color.Color fadeRight =
                new meteordevelopment.meteorclient.utils.render.color.Color(cb.r, cb.g, cb.b, 0);
            renderer.quad(x1, bottomY, z1, x1, topY, z1, x2, topY, z2, x2, bottomY, z2,
                topLeft, topRight, fadeRight, fadeLeft);
        }
        renderer.end();
        renderer.render(matrix, 1.0F);
    }

    public static int getColor(ColorMode.ColorSettings settings, int stage) {
        return switch ((ColorMode) settings.mode.get()) {
            case Custom -> ((SettingColor) settings.color.get()).getPacked();
            case Rainbow -> rainbow(stage, 1.0F, 1.0F).getPacked();
            case TwoColor -> getColor2(settings, stage).getPacked();
        };
    }

    public static Color TwoColoreffect(SettingColor cl1, SettingColor cl2, double speed) {
        double thing = speed / 4.0 % 1.0;
        float val = MathHelper.clamp((float) Math.sin((Math.PI * 6) * thing) / 2.0F + 0.5F, 0.0F, 1.0F);
        return new Color(
            (int) lerp(cl1.r / 255.0F, cl2.r / 255.0F, val),
            (int) lerp(cl1.g / 255.0F, cl2.g / 255.0F, val),
            (int) lerp(cl1.b / 255.0F, cl2.b / 255.0F, val)
        );
    }

    public static float lerp(float a, float b, float f) {
        return a + f * (b - a);
    }

    public static Color getColor2(ColorMode.ColorSettings settings, int offset) {
        return TwoColoreffect(
            (SettingColor) settings.color.get(),
            (SettingColor) settings.color2.get(),
            Math.abs(System.currentTimeMillis() / 10L) / 100.0 + offset * ((20.0F - (settings.colorOffset.get()).intValue()) / 200.0F)
        );
    }

    public static Color rainbow(int delay, float saturation, float brightness) {
        double rainbow = Math.ceil((float) (System.currentTimeMillis() + delay) / 16.0F);
        rainbow %= 360.0;
        return new Color(java.awt.Color.HSBtoRGB((float) (rainbow / 360.0), saturation, brightness));
    }

    public static Color rainbow(int speed, int index, float saturation, float brightness, float opacity) {
        int angle = (int) ((System.currentTimeMillis() / speed + index) % 360L);
        float hue = angle / 360.0F;
        Color color = new Color(java.awt.Color.HSBtoRGB(hue, saturation, brightness));
        return new Color(color.r, color.g, color.b, Math.max(0, Math.min(255, (int) (opacity * 255.0F))));
    }

    private static double absSinAnimation(double input) {
        return Math.abs(1.0 + Math.sin(input)) / 2.0;
    }
}
