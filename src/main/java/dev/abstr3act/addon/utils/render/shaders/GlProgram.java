package dev.abstr3act.addon.utils.render.shaders;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat;
import dev.abstr3act.addon.utils.RenderStateCompat;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ManagedCoreShader;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ShaderEffectManager;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.Uniform1f;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.resource.ResourceFactory;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.ApiStatus.Internal;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class GlProgram {
    private static final List<GlProgram> REGISTERED_PROGRAMS = new ArrayList<>();
    private final ManagedCoreShader managedShader;
    public RenderPipeline backingProgram;

    public GlProgram(Identifier id, VertexFormat vertexFormat) {
        this.managedShader = ShaderEffectManager.getInstance().manageCoreShader(id, vertexFormat, shader -> {
            this.backingProgram = shader.getProgram();
            this.setup();
        });
        REGISTERED_PROGRAMS.add(this);
    }

    public static void setUpProgram() {
        ShaderEffectManager.getInstance();
        dev.abstr3act.addon.utils.render.shaders.satin.impl.ReloadableShaderEffectManager.INSTANCE
            .reload(MinecraftClient.getInstance().getResourceManager());
    }

    @Internal
    public static void forEachProgram(Consumer<GlProgram> loader) {
        REGISTERED_PROGRAMS.forEach(loader);
    }

    public void use() {
        RenderStateCompat.setCoreShader(this.managedShader);
        this.backingProgram = this.managedShader.getProgram();
    }

    protected void setup() {
    }

    protected Uniform1f findUniform(String name) {
        return this.managedShader.findUniform1f(name);
    }

    public static class THShaderProgram {
        private final RenderPipeline pipeline;

        private THShaderProgram(ResourceFactory factory, String name, VertexFormat format) throws IOException {
            Identifier id = Identifier.of(name);
            this.pipeline = RenderPipelines.register(
                RenderPipeline.builder(RenderPipelines.TRANSFORMS_AND_PROJECTION_SNIPPET)
                    .withLocation(id.withPath("pipeline/" + id.getPath()))
                    .withVertexShader("core/position")
                    .withFragmentShader(id.withPath("core/" + id.getPath()))
                    .withBlend(BlendFunction.TRANSLUCENT)
                    .withVertexFormat(format, VertexFormat.DrawMode.QUADS)
                    .build()
            );
        }

        public RenderPipeline getPipeline() {
            return this.pipeline;
        }
    }
}
