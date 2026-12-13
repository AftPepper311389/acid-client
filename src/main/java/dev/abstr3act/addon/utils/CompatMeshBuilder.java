package dev.abstr3act.addon.utils;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import meteordevelopment.meteorclient.renderer.MeshBuilder;
import meteordevelopment.meteorclient.renderer.MeshRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.math.MatrixStack;

public final class CompatMeshBuilder extends MeshBuilder {
    private final RenderPipeline pipeline;

    public CompatMeshBuilder(RenderPipeline pipeline) {
        super(pipeline);
        this.pipeline = pipeline;
    }

    @Override
    public CompatMeshBuilder vec2(double x, double y) {
        ensureCapacity(1, 0);
        super.vec2(x, y);
        return this;
    }

    @Override
    public CompatMeshBuilder vec3(double x, double y, double z) {
        ensureCapacity(1, 0);
        super.vec3(x, y, z);
        return this;
    }

    @Override
    public CompatMeshBuilder color(meteordevelopment.meteorclient.utils.render.color.Color color) {
        super.color(color);
        return this;
    }

    @Override
    public void line(int i1, int i2) {
        ensureCapacity(0, 2);
        super.line(i1, i2);
    }

    @Override
    public void quad(int i1, int i2, int i3, int i4) {
        ensureCapacity(0, 6);
        super.quad(i1, i2, i3, i4);
    }

    @Override
    public void triangle(int i1, int i2, int i3) {
        ensureCapacity(0, 3);
        super.triangle(i1, i2, i3);
    }

    public void growIfNeeded() {
        ensureCapacity(0, 0);
    }

    public void render(MatrixStack matrices) {
        MeshRenderer.begin()
            .attachments(MinecraftClient.getInstance().getFramebuffer())
            .pipeline(pipeline)
            .mesh(this, matrices)
            .end();
    }
}
