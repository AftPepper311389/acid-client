package dev.abstr3act.addon.utils;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.texture.AbstractTexture;
import net.minecraft.client.render.VertexFormats;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ManagedCoreShader;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryUtil;
import java.util.Map;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.concurrent.ConcurrentHashMap;

/** OpenGL state bridge for legacy render helpers on the 1.21.11 render backend. */
public final class RenderStateCompat {
    private static final Map<String, RenderPipeline> PIPELINE_CACHE = new ConcurrentHashMap<>();
    private static final Vector4f SHADER_COLOR = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);
    private static volatile Identifier shaderTexture;
    private static volatile RenderPipeline requestedPipeline;
    private static volatile ManagedCoreShader requestedCoreShader;

    private RenderStateCompat() {}

    public static void setShaderColor(float red, float green, float blue, float alpha) {
        SHADER_COLOR.set(red, green, blue, alpha);
    }

    public static void setShaderTexture(int slot, Identifier texture) {
        if (slot == 0) shaderTexture = texture;
    }

    public static Identifier getShaderTexture() {
        return shaderTexture;
    }

    public static int applyShaderColor(int color) {
        int alpha = (color >>> 24) & 0xFF;
        int red = (color >>> 16) & 0xFF;
        int green = (color >>> 8) & 0xFF;
        int blue = color & 0xFF;
        return (Math.round(alpha * SHADER_COLOR.w) << 24)
            | (Math.round(red * SHADER_COLOR.x) << 16)
            | (Math.round(green * SHADER_COLOR.y) << 8)
            | Math.round(blue * SHADER_COLOR.z);
    }

    public static void setShaderTexture(int slot, int legacyTextureId) {
        if (slot == 0) {
            throw new IllegalArgumentException("Raw OpenGL texture IDs cannot be bound through the GPU render pipeline");
        }
    }

    public static void setPipeline(RenderPipeline pipeline) {
        requestedPipeline = pipeline;
        requestedCoreShader = null;
    }

    public static void setCoreShader(ManagedCoreShader shader) {
        if (shader != null && shader.getProgram() == null) {
            throw new IllegalStateException("Managed shader pipeline is not initialized");
        }
        requestedCoreShader = shader;
        requestedPipeline = shader == null ? null : shader.getProgram();
    }

    public static void copyColorAttachment(Framebuffer source, Framebuffer destination) {
        int width = source.textureWidth;
        int height = source.textureHeight;
        if (destination.textureWidth != width || destination.textureHeight != height) {
            throw new IllegalArgumentException("Framebuffer color attachments must have matching dimensions");
        }

        RenderSystem.getDevice().createCommandEncoder().copyTextureToTexture(
            source.getColorAttachment(),
            destination.getColorAttachment(),
            0,
            0,
            0,
            0,
            0,
            width,
            height
        );
    }

    /**
     * Legacy HUD helpers can be invoked while Minecraft is recording a GUI render pass.
     * Device resource creation and a second RenderPass are illegal in that state. Copy
     * caller-owned CPU vertex data and snapshot shader bindings before scheduling GPU work.
     * The queued task must never dereference a BuiltBuffer or mutable shader owner later.
     */
    public static void draw(BuiltBuffer builtBuffer) {
        if (builtBuffer == null) return;

        // The caller owns BuiltBuffer and may close it as soon as this method returns.
        // Snapshot its data before queuing deferred GPU work; never retain the BuiltBuffer.
        BuiltBuffer.DrawParameters parameters = builtBuffer.getDrawParameters();
        if (parameters.indexCount() <= 0) return;

        ManagedCoreShader coreShader = requestedCoreShader;
        Map<String, GpuBuffer> uniformBuffers = coreShader == null
            ? Map.of() : Map.copyOf(coreShader.getUniformBuffers());
        Map<String, Object> samplerValues = coreShader == null
            ? Map.of() : Map.copyOf(coreShader.getSamplerValues());
        ByteBuffer source = builtBuffer.getBuffer();
        ByteBuffer vertexData = MemoryUtil.memAlloc(source.remaining());
        vertexData.put(source.duplicate()).flip();

        DrawState state = new DrawState(
            requestedPipeline,
            uniformBuffers,
            samplerValues,
            shaderTexture,
            new Vector4f(SHADER_COLOR),
            new Matrix4f(RenderSystem.getModelViewMatrix())
        );
        try {
            RenderSystem.queueFencedTask(() -> drawNow(vertexData, parameters, state));
        } catch (RuntimeException | Error exception) {
            MemoryUtil.memFree(vertexData);
            throw exception;
        }
    }

    private static void drawNow(ByteBuffer vertexData, BuiltBuffer.DrawParameters parameters, DrawState state) {
        GpuBuffer vertexBuffer = null;
        List<GpuTextureView> temporarySamplerViews = new ArrayList<>();
        try {
            RenderPipeline pipeline = compatiblePipeline(parameters.format(), parameters.mode(), state.pipeline);
            vertexBuffer = RenderSystem.getDevice().createBuffer(
                () -> "acid-legacy-vertex-buffer", GpuBuffer.USAGE_VERTEX, vertexData
            );
        var sequential = RenderSystem.getSequentialBuffer(parameters.mode());
        GpuBuffer indexBuffer = sequential.getIndexBuffer(parameters.indexCount());
        Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
        var colorAttachment = RenderSystem.outputColorTextureOverride != null
            ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
        var depthAttachment = RenderSystem.outputDepthTextureOverride != null
            ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView();

        try (RenderPass pass = RenderSystem.getDevice().createCommandEncoder().createRenderPass(
            () -> "acid-legacy-buffer-draw",
            colorAttachment,
            OptionalInt.empty(),
            depthAttachment,
            OptionalDouble.empty()
        )) {
            pass.setPipeline(pipeline);
            RenderSystem.bindDefaultUniforms(pass);
            state.uniformBuffers.forEach(pass::setUniform);
            state.samplerValues.forEach((name, value) ->
                bindSampler(pass, name, value, temporarySamplerViews));
            pass.setUniform("DynamicTransforms", RenderSystem.getDynamicUniforms().write(
                state.modelViewMatrix, state.shaderColor, new Vector3f(), new Matrix4f()
            ));
            pass.setVertexBuffer(0, vertexBuffer);
            pass.setIndexBuffer(indexBuffer, sequential.getIndexType());

            if (pipeline.getSamplers().contains("Sampler0")) {
                AbstractTexture texture = state.texture == null
                    ? null
                    : MinecraftClient.getInstance().getTextureManager().getTexture(state.texture);
                pass.bindTexture("Sampler0",
                    texture == null ? null : texture.getGlTextureView(),
                    texture == null ? null : texture.getSampler());
            }

            pass.drawIndexed(0, 0, parameters.indexCount(), 1);
            }
        } finally {
            // RenderPass submission may outlive the Java scope. Keep GPU resources valid
            // until the following fence confirms that submitted commands no longer use them.
            List<GpuTextureView> retiredViews = List.copyOf(temporarySamplerViews);
            if (!retiredViews.isEmpty()) {
                RenderSystem.queueFencedTask(() -> retiredViews.forEach(GpuTextureView::close));
            }
            GpuBuffer retiredVertexBuffer = vertexBuffer;
            if (retiredVertexBuffer != null) {
                RenderSystem.queueFencedTask(retiredVertexBuffer::close);
            }
            MemoryUtil.memFree(vertexData);
        }
    }

    private static final class DrawState {
        private final RenderPipeline pipeline;
        private final Map<String, GpuBuffer> uniformBuffers;
        private final Map<String, Object> samplerValues;
        private final Identifier texture;
        private final Vector4f shaderColor;
        private final Matrix4f modelViewMatrix;

        private DrawState(RenderPipeline pipeline, Map<String, GpuBuffer> uniformBuffers,
                          Map<String, Object> samplerValues, Identifier texture,
                          Vector4f shaderColor, Matrix4f modelViewMatrix) {
            this.pipeline = pipeline;
            this.uniformBuffers = uniformBuffers;
            this.samplerValues = samplerValues;
            this.texture = texture;
            this.shaderColor = shaderColor;
            this.modelViewMatrix = modelViewMatrix;
        }
    }

    private static void bindSampler(RenderPass pass, String name, Object value, List<GpuTextureView> temporaryViews) {
        if (value == null) {
            pass.bindTexture(name, null, null);
        } else if (value instanceof AbstractTexture texture) {
            pass.bindTexture(name, texture.getGlTextureView(), texture.getSampler());
        } else if (value instanceof Framebuffer framebuffer) {
            pass.bindTexture(name, framebuffer.getColorAttachmentView(),
                RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
        } else if (value instanceof GpuTexture texture) {
            GpuTextureView view = RenderSystem.getDevice().createTextureView(texture);
            temporaryViews.add(view);
            pass.bindTexture(name, view, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
        } else if (value instanceof GpuTextureView view) {
            pass.bindTexture(name, view, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
        } else {
            throw new IllegalArgumentException("Unsupported GPU sampler value for " + name + ": " + value.getClass().getName());
        }
    }

    private static RenderPipeline compatiblePipeline(com.mojang.blaze3d.vertex.VertexFormat format,
                                                      com.mojang.blaze3d.vertex.VertexFormat.DrawMode mode,
                                                      RenderPipeline requested) {
        RenderPipeline base = requested;
        if (base == null || !base.getVertexFormat().equals(format)) {
            base = format.equals(VertexFormats.POSITION_TEXTURE_COLOR)
                ? RenderPipelines.GUI_TEXTURED
                : RenderPipelines.GUI;
        }
        if (base.getVertexFormat().equals(format) && base.getVertexFormatMode() == mode) return base;

        String key = base.getLocation() + "_" + Integer.toHexString(format.hashCode()) + "_" + mode.name();
        RenderPipeline selectedBase = base;
        return PIPELINE_CACHE.computeIfAbsent(key, ignored -> {
            RenderPipeline.Snippet snippet = new RenderPipeline.Snippet(
                Optional.of(selectedBase.getVertexShader()),
                Optional.of(selectedBase.getFragmentShader()),
                Optional.of(selectedBase.getShaderDefines()),
                Optional.of(selectedBase.getSamplers()),
                Optional.of(selectedBase.getUniforms()),
                selectedBase.getBlendFunction(),
                Optional.of(selectedBase.getDepthTestFunction()),
                Optional.of(selectedBase.getPolygonMode()),
                Optional.of(selectedBase.isCull()),
                Optional.of(selectedBase.isWriteColor()),
                Optional.of(selectedBase.isWriteAlpha()),
                Optional.of(selectedBase.isWriteDepth()),
                Optional.of(selectedBase.getColorLogic()),
                Optional.of(format),
                Optional.of(mode)
            );
            return RenderPipeline.builder(snippet)
                .withLocation(Identifier.of("acid", "compat/" + Integer.toHexString(key.hashCode())))
                .build();
        });
    }

    public static void enableBlend() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND); }
    public static void disableBlend() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_BLEND); }
    public static void defaultBlendFunc() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA); }
    public static void enableDepthTest() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST); }
    public static void disableDepthTest() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST); }
    public static void enableCull() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_CULL_FACE); }
    public static void disableCull() { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_CULL_FACE); }
    public static void blendFunc(int source, int destination) { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glBlendFunc(source, destination); }
    public static void blendFuncSeparate(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha) { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL14.glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha); }
    public static void lineWidth(float width) { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glLineWidth(width); }
    public static void depthMask(boolean enabled) { if (!dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) org.lwjgl.opengl.GL11.glDepthMask(enabled); }
    public static void enableScissor(int x, int y, int width, int height) { if (dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) dev.abstr3act.addon.utils.render.MobileHudRenderer.enableScissor(x, y, width, height); else { org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST); org.lwjgl.opengl.GL11.glScissor(x, y, width, height); } }
    public static void disableScissor() { if (dev.abstr3act.addon.utils.render.MobileHudRenderer.isActive()) dev.abstr3act.addon.utils.render.MobileHudRenderer.disableScissor(); else org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST); }
}
