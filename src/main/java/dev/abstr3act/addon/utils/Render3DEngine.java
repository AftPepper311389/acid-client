package dev.abstr3act.addon.utils;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.abstr3act.addon.utils.render.CaptureMark;
import dev.abstr3act.addon.utils.render.Render2DEngine;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.*;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.*;
import org.jetbrains.annotations.NotNull;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL11;

import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class Render3DEngine {
    public static final Matrix4f lastProjMat = new Matrix4f();
    public static final Matrix4f lastModMat = new Matrix4f();
    public static final Matrix4f lastWorldSpaceMatrix = new Matrix4f();
    public static List<FillAction> FILLED_QUEUE = new ArrayList<>();
    public static List<OutlineAction> OUTLINE_QUEUE = new ArrayList<>();
    public static List<FadeAction> FADE_QUEUE = new ArrayList<>();
    public static List<FillSideAction> FILLED_SIDE_QUEUE = new ArrayList<>();
    public static List<OutlineSideAction> OUTLINE_SIDE_QUEUE = new ArrayList<>();
    public static List<DebugLineAction> DEBUG_LINE_QUEUE = new ArrayList<>();
    public static List<LineAction> LINE_QUEUE = new ArrayList<>();
    private static final Renderer3D renderer = new Renderer3D();
    private static float prevCircleStep;
    private static float circleStep;

    public static void drawCircle3D(MatrixStack stack, Entity ent, float radius, int color, int points, boolean hudColor, int colorOffset) {
        Renderer3D circleRenderer = new Renderer3D();
        circleRenderer.begin();
        double tickDelta = MeteorClient.mc.getRenderTickCounter().getTickProgress(true);
        Vec3d camera = MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos();
        double x = ent.lastX + (ent.getX() - ent.lastX) * tickDelta - camera.x;
        double y = ent.lastY + (ent.getY() - ent.lastY) * tickDelta - camera.y;
        double z = ent.lastZ + (ent.getZ() - ent.lastZ) * tickDelta - camera.z;
        for (int i = 0; i < points; i++) {
            double a = i * Math.PI * 2.0 / points;
            double b = (i + 1) * Math.PI * 2.0 / points;
            Color lineColor = hudColor ? CaptureMark.getColor(i * colorOffset) : new Color(color, true);
            circleRenderer.line(x + radius * Math.cos(a), y, z + radius * Math.sin(a),
                x + radius * Math.cos(b), y, z + radius * Math.sin(b),
                new meteordevelopment.meteorclient.utils.render.color.Color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha()));
        }
        circleRenderer.end();
        circleRenderer.render(stack, 1.0F);
    }

    public static void onRender3D(MatrixStack stack) {
        boolean hasWork = !FILLED_QUEUE.isEmpty() || !FADE_QUEUE.isEmpty() || !FILLED_SIDE_QUEUE.isEmpty()
            || !OUTLINE_QUEUE.isEmpty() || !OUTLINE_SIDE_QUEUE.isEmpty() || !DEBUG_LINE_QUEUE.isEmpty() || !LINE_QUEUE.isEmpty();
        if (!hasWork) return;

        Vec3d camera = MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos();
        renderer.begin();

        for (FillAction action : FILLED_QUEUE) {
            renderer.box(relativeBox(action.box(), camera), toRenderColor(action.color()), toRenderColor(action.color()),
                meteordevelopment.meteorclient.renderer.ShapeMode.Sides, 0);
        }
        for (FadeAction action : FADE_QUEUE) {
            renderer.box(relativeBox(action.box(), camera), toRenderColor(action.color()), toRenderColor(action.color2()),
                meteordevelopment.meteorclient.renderer.ShapeMode.Sides, 0);
        }
        for (FillSideAction action : FILLED_SIDE_QUEUE) {
            int bit = directionBit(action.side());
            renderer.box(relativeBox(action.box(), camera), toRenderColor(action.color()), toRenderColor(action.color()),
                meteordevelopment.meteorclient.renderer.ShapeMode.Sides, 126 ^ bit);
        }
        for (OutlineAction action : OUTLINE_QUEUE) {
            renderer.box(relativeBox(action.box(), camera), toRenderColor(action.color()), toRenderColor(action.color()),
                meteordevelopment.meteorclient.renderer.ShapeMode.Lines, 0);
        }
        for (OutlineSideAction action : OUTLINE_SIDE_QUEUE) {
            int bit = directionBit(action.side());
            renderer.box(relativeBox(action.box(), camera), toRenderColor(action.color()), toRenderColor(action.color()),
                meteordevelopment.meteorclient.renderer.ShapeMode.Lines, 126 ^ bit);
        }
        for (DebugLineAction action : DEBUG_LINE_QUEUE) {
            renderer.line(relativeVec(action.start(), camera), relativeVec(action.end(), camera), toRenderColor(action.color()));
        }
        for (LineAction action : LINE_QUEUE) {
            renderer.line(relativeVec(action.start(), camera), relativeVec(action.end(), camera), toRenderColor(action.color()));
        }

        renderer.end();
        renderer.render(stack, 2.0F);
        FILLED_QUEUE.clear();
        FADE_QUEUE.clear();
        FILLED_SIDE_QUEUE.clear();
        OUTLINE_QUEUE.clear();
        OUTLINE_SIDE_QUEUE.clear();
        DEBUG_LINE_QUEUE.clear();
        LINE_QUEUE.clear();
    }

    private static Box relativeBox(Box box, Vec3d camera) {
        return new Box(box.minX - camera.x, box.minY - camera.y, box.minZ - camera.z,
            box.maxX - camera.x, box.maxY - camera.y, box.maxZ - camera.z);
    }

    private static Vec3d relativeVec(Vec3d vec, Vec3d camera) {
        return new Vec3d(vec.x - camera.x, vec.y - camera.y, vec.z - camera.z);
    }

    private static int directionBit(Direction direction) {
        return switch (direction) {
            case UP -> 2;
            case DOWN -> 4;
            case WEST -> 8;
            case EAST -> 16;
            case NORTH -> 32;
            case SOUTH -> 64;
        };
    }

    private static meteordevelopment.meteorclient.utils.render.color.Color toRenderColor(Color color) {
        return new meteordevelopment.meteorclient.utils.render.color.Color(color.getRed(), color.getGreen(), color.getBlue(), color.getAlpha());
    }

    @Deprecated
    public static void drawFilledBox(MatrixStack stack, Box box, Color c) {
        FILLED_QUEUE.add(new FillAction(box, c));
    }

    public static void setFilledBoxVertexes(@NotNull BufferBuilder bufferBuilder, Matrix4f m, @NotNull Box box, @NotNull Color c) {
        float minX = (float) (box.minX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float minY = (float) (box.minY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float minZ = (float) (box.minZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        float maxX = (float) (box.maxX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float maxY = (float) (box.maxY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float maxZ = (float) (box.maxZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        bufferBuilder.vertex(m, minX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, minY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, minY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, minZ).color(c.getRGB());
        bufferBuilder.vertex(m, minX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, maxZ).color(c.getRGB());
        bufferBuilder.vertex(m, maxX, maxY, minZ).color(c.getRGB());
    }

    @NotNull
    public static Box interpolateBox(@NotNull Box from, @NotNull Box to, float delta) {
        double X = Render2DEngine.interpolate(from.maxX, to.maxX, delta);
        double Y = Render2DEngine.interpolate(from.maxY, to.maxY, delta);
        double Z = Render2DEngine.interpolate(from.maxZ, to.maxZ, delta);
        double X1 = Render2DEngine.interpolate(from.minX, to.minX, delta);
        double Y1 = Render2DEngine.interpolate(from.minY, to.minY, delta);
        double Z1 = Render2DEngine.interpolate(from.minZ, to.minZ, delta);
        return new Box(X1, Y1, Z1, X, Y, Z);
    }

    @Deprecated
    public static void drawFilledSide(MatrixStack stack, @NotNull Box box, Color c, Direction dir) {
        FILLED_SIDE_QUEUE.add(new FillSideAction(box, c, dir));
    }

    public static void setFilledSidePoints(BufferBuilder buffer, Matrix4f matrix, Box box, Color c, Direction dir) {
        float minX = (float) (box.minX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float minY = (float) (box.minY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float minZ = (float) (box.minZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        float maxX = (float) (box.maxX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float maxY = (float) (box.maxY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float maxZ = (float) (box.maxZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        if (dir == Direction.DOWN) {
            buffer.vertex(matrix, minX, minY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, minY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, minY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, minX, minY, maxZ).color(c.getRGB());
        }

        if (dir == Direction.NORTH) {
            buffer.vertex(matrix, minX, minY, minZ).color(c.getRGB());
            buffer.vertex(matrix, minX, maxY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, minY, minZ).color(c.getRGB());
        }

        if (dir == Direction.EAST) {
            buffer.vertex(matrix, maxX, minY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, minZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, minY, maxZ).color(c.getRGB());
        }

        if (dir == Direction.SOUTH) {
            buffer.vertex(matrix, minX, minY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, minY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, minX, maxY, maxZ).color(c.getRGB());
        }

        if (dir == Direction.WEST) {
            buffer.vertex(matrix, minX, minY, minZ).color(c.getRGB());
            buffer.vertex(matrix, minX, minY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, minX, maxY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, minX, maxY, minZ).color(c.getRGB());
        }

        if (dir == Direction.UP) {
            buffer.vertex(matrix, minX, maxY, minZ).color(c.getRGB());
            buffer.vertex(matrix, minX, maxY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, maxZ).color(c.getRGB());
            buffer.vertex(matrix, maxX, maxY, minZ).color(c.getRGB());
        }
    }

    @NotNull
    public static Vec3d worldSpaceToScreenSpace(@NotNull Vec3d pos) {
        Camera camera = MeteorClient.mc.getEntityRenderDispatcher().camera;
        int displayHeight = MeteorClient.mc.getWindow().getHeight();
        int[] viewport = new int[4];
        GL11.glGetIntegerv(2978, viewport);
        Vector3f target = new Vector3f();
        double deltaX = pos.x - camera.getCameraPos().x;
        double deltaY = pos.y - camera.getCameraPos().y;
        double deltaZ = pos.z - camera.getCameraPos().z;
        Vector4f transformedCoordinates = new Vector4f((float) deltaX, (float) deltaY, (float) deltaZ, 1.0F).mul(lastWorldSpaceMatrix);
        Matrix4f matrixProj = new Matrix4f(lastProjMat);
        Matrix4f matrixModel = new Matrix4f(lastModMat);
        matrixProj.mul(matrixModel).project(transformedCoordinates.x(), transformedCoordinates.y(), transformedCoordinates.z(), viewport, target);
        return new Vec3d(target.x / getScaleFactor(), (displayHeight - target.y) / getScaleFactor(), target.z);
    }

    public static double getScaleFactor() {
        return MeteorClient.mc.getWindow().getScaleFactor();
    }

    @Deprecated
    public static void drawFilledFadeBox(@NotNull MatrixStack stack, @NotNull Box box, @NotNull Color c, @NotNull Color c1) {
        FADE_QUEUE.add(new FadeAction(box, c, c1));
    }

    public static void setFilledFadePoints(Box box, BufferBuilder buffer, Matrix4f posMatrix, Color c, Color c1) {
        float minX = (float) (box.minX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float minY = (float) (box.minY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float minZ = (float) (box.minZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        float maxX = (float) (box.maxX - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getX());
        float maxY = (float) (box.maxY - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getY());
        float maxZ = (float) (box.maxZ - MeteorClient.mc.getEntityRenderDispatcher().camera.getCameraPos().getZ());
        buffer.vertex(posMatrix, minX, minY, minZ).color(c.getRGB());
        buffer.vertex(posMatrix, minX, maxY, minZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, minZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, minY, minZ).color(c.getRGB());
        buffer.vertex(posMatrix, maxX, minY, minZ).color(c.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, minZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, minY, maxZ).color(c.getRGB());
        buffer.vertex(posMatrix, minX, minY, maxZ).color(c.getRGB());
        buffer.vertex(posMatrix, maxX, minY, maxZ).color(c.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, minX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, minX, minY, minZ).color(c.getRGB());
        buffer.vertex(posMatrix, minX, minY, maxZ).color(c.getRGB());
        buffer.vertex(posMatrix, minX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, minX, maxY, minZ).color(c1.getRGB());
        buffer.vertex(posMatrix, minX, maxY, minZ).color(c1.getRGB());
        buffer.vertex(posMatrix, minX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, maxZ).color(c1.getRGB());
        buffer.vertex(posMatrix, maxX, maxY, minZ).color(c1.getRGB());
    }

    public static void drawLine(@NotNull Vec3d start, @NotNull Vec3d end, @NotNull Color color) {
        LINE_QUEUE.add(new LineAction(start, end, color));
    }

    @Deprecated
    public static void drawBoxOutline(@NotNull Box box, Color color, float lineWidth) {
        OUTLINE_QUEUE.add(new OutlineAction(box, color, lineWidth));
    }

    public static void setOutlinePoints(Box box, MatrixStack matrices, BufferBuilder buffer, Color color) {
        box = box.offset(new Vec3d(box.minX, box.minY, box.minZ).negate());
        float x1 = (float) box.minX;
        float y1 = (float) box.minY;
        float z1 = (float) box.minZ;
        float x2 = (float) box.maxX;
        float y2 = (float) box.maxY;
        float z2 = (float) box.maxZ;
        vertexLine(matrices, buffer, x1, y1, z1, x2, y1, z1, color);
        vertexLine(matrices, buffer, x2, y1, z1, x2, y1, z2, color);
        vertexLine(matrices, buffer, x2, y1, z2, x1, y1, z2, color);
        vertexLine(matrices, buffer, x1, y1, z2, x1, y1, z1, color);
        vertexLine(matrices, buffer, x1, y1, z2, x1, y2, z2, color);
        vertexLine(matrices, buffer, x1, y1, z1, x1, y2, z1, color);
        vertexLine(matrices, buffer, x2, y1, z2, x2, y2, z2, color);
        vertexLine(matrices, buffer, x2, y1, z1, x2, y2, z1, color);
        vertexLine(matrices, buffer, x1, y2, z1, x2, y2, z1, color);
        vertexLine(matrices, buffer, x2, y2, z1, x2, y2, z2, color);
        vertexLine(matrices, buffer, x2, y2, z2, x1, y2, z2, color);
        vertexLine(matrices, buffer, x1, y2, z2, x1, y2, z1, color);
    }

    @Deprecated
    public static void drawSideOutline(@NotNull Box box, Color color, float lineWidth, Direction dir) {
        OUTLINE_SIDE_QUEUE.add(new OutlineSideAction(box, color, lineWidth, dir));
    }

    public static void setSideOutlinePoints(Box box, MatrixStack matrices, BufferBuilder buffer, Color color, Direction dir) {
        box = box.offset(new Vec3d(box.minX, box.minY, box.minZ).negate());
        float x1 = (float) box.minX;
        float y1 = (float) box.minY;
        float z1 = (float) box.minZ;
        float x2 = (float) box.maxX;
        float y2 = (float) box.maxY;
        float z2 = (float) box.maxZ;
        switch (dir) {
            case UP:
                vertexLine(matrices, buffer, x1, y2, z1, x2, y2, z1, color);
                vertexLine(matrices, buffer, x2, y2, z1, x2, y2, z2, color);
                vertexLine(matrices, buffer, x2, y2, z2, x1, y2, z2, color);
                vertexLine(matrices, buffer, x1, y2, z2, x1, y2, z1, color);
                break;
            case DOWN:
                vertexLine(matrices, buffer, x1, y1, z1, x2, y1, z1, color);
                vertexLine(matrices, buffer, x2, y1, z1, x2, y1, z2, color);
                vertexLine(matrices, buffer, x2, y1, z2, x1, y1, z2, color);
                vertexLine(matrices, buffer, x1, y1, z2, x1, y1, z1, color);
                break;
            case EAST:
                vertexLine(matrices, buffer, x2, y1, z1, x2, y2, z1, color);
                vertexLine(matrices, buffer, x2, y1, z2, x2, y2, z2, color);
                vertexLine(matrices, buffer, x2, y2, z2, x2, y2, z1, color);
                vertexLine(matrices, buffer, x2, y1, z2, x2, y1, z1, color);
                break;
            case WEST:
                vertexLine(matrices, buffer, x1, y1, z1, x1, y2, z1, color);
                vertexLine(matrices, buffer, x1, y1, z2, x1, y2, z2, color);
                vertexLine(matrices, buffer, x1, y2, z2, x1, y2, z1, color);
                vertexLine(matrices, buffer, x1, y1, z2, x1, y1, z1, color);
                break;
            case NORTH:
                vertexLine(matrices, buffer, x2, y1, z1, x2, y2, z1, color);
                vertexLine(matrices, buffer, x1, y1, z1, x1, y2, z1, color);
                vertexLine(matrices, buffer, x2, y1, z1, x1, y1, z1, color);
                vertexLine(matrices, buffer, x2, y2, z1, x1, y2, z1, color);
                break;
            case SOUTH:
                vertexLine(matrices, buffer, x1, y1, z2, x1, y2, z2, color);
                vertexLine(matrices, buffer, x2, y1, z2, x2, y2, z2, color);
                vertexLine(matrices, buffer, x1, y1, z2, x2, y1, z2, color);
                vertexLine(matrices, buffer, x1, y2, z2, x2, y2, z2, color);
        }
    }

    public static void vertexLine(
        @NotNull MatrixStack matrices, @NotNull VertexConsumer buffer, float x1, float y1, float z1, float x2, float y2, float z2, @NotNull Color lineColor
    ) {
        Matrix4f model = matrices.peek().getPositionMatrix();
        Entry entry = matrices.peek();
        Vector3f normalVec = getNormal(x1, y1, z1, x2, y2, z2);
        buffer.vertex(model, x1, y1, z1)
            .color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha())
            .normal(entry, normalVec.x(), normalVec.y(), normalVec.z());
        buffer.vertex(model, x2, y2, z2)
            .color(lineColor.getRed(), lineColor.getGreen(), lineColor.getBlue(), lineColor.getAlpha())
            .normal(entry, normalVec.x(), normalVec.y(), normalVec.z());
    }

    @NotNull
    public static Vector3f getNormal(float x1, float y1, float z1, float x2, float y2, float z2) {
        float xNormal = x2 - x1;
        float yNormal = y2 - y1;
        float zNormal = z2 - z1;
        float normalSqrt = MathHelper.sqrt(xNormal * xNormal + yNormal * yNormal + zNormal * zNormal);
        return new Vector3f(xNormal / normalSqrt, yNormal / normalSqrt, zNormal / normalSqrt);
    }

    @NotNull
    public static MatrixStack matrixFrom(double x, double y, double z) {
        MatrixStack matrices = new MatrixStack();
        Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(camera.getPitch()));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(camera.getYaw() + 180.0F));
        matrices.translate(x - camera.getCameraPos().x, y - camera.getCameraPos().y, z - camera.getCameraPos().z);
        return matrices;
    }

    public static void setupRender() {
        dev.abstr3act.addon.utils.RenderStateCompat.enableBlend();
        dev.abstr3act.addon.utils.RenderStateCompat.defaultBlendFunc();
    }

    public static void endRender() {
        dev.abstr3act.addon.utils.RenderStateCompat.disableBlend();
    }

    public static void drawLineDebug(Vec3d start, Vec3d end, Color color) {
        DEBUG_LINE_QUEUE.add(new DebugLineAction(start, end, color));
    }

    public record DebugLineAction(Vec3d start, Vec3d end, Color color) {
    }

    public record FadeAction(Box box, Color color, Color color2) {
    }

    public record FillAction(Box box, Color color) {
    }

    public record FillSideAction(Box box, Color color, Direction side) {
    }

    public record LineAction(Vec3d start, Vec3d end, Color color) {
    }

    public record OutlineAction(Box box, Color color, float lineWidth) {
    }

    public record OutlineSideAction(Box box, Color color, float lineWidth, Direction side) {
    }
}
