package dev.abstr3act.addon.utils.shader;

import dev.abstr3act.addon.mixin.accessor.IPostEffectProcessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.*;
import net.minecraft.client.util.ObjectAllocator;
import net.minecraft.util.Identifier;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;

public class PostShader {
    protected final MinecraftClient mc = MinecraftClient.getInstance();
    private final Identifier location;
    private final Map<String, Framebuffer> frameMap = new HashMap<>(256);
    public Consumer<PostShader> initCallback;
    protected PostEffectProcessor shader;

    public PostShader(Identifier id, Consumer<PostShader> initCallback) {
        this.initCallback = initCallback;
        this.location = id;
        this.initShader();
    }

    public ShaderUniform set(String name) {
        return this.findUniform(name);
    }

    public void render(float tickDelta) {
        PostEffectProcessor sg = this.getShader();
        dev.abstr3act.addon.utils.RenderStateCompat.disableBlend();
        dev.abstr3act.addon.utils.RenderStateCompat.disableDepthTest();
        try {
            sg.render(this.mc.getFramebuffer(), ObjectAllocator.TRIVIAL);
        } finally {
            dev.abstr3act.addon.utils.RenderStateCompat.disableBlend();
            dev.abstr3act.addon.utils.RenderStateCompat.blendFunc(770, 771);
            dev.abstr3act.addon.utils.RenderStateCompat.enableDepthTest();
        }
    }

    protected void setup() {
        if (this.initCallback != null) {
            this.initCallback.accept(this);
        }

    }

    protected ShaderUniform findUniform(String name) {
        this.getShader();
        return new ShaderUniform(() -> ((IPostEffectProcessor) this.getShader()).getPasses(), name);
    }

    public PostEffectProcessor getShader() {
        this.initShader();
        return this.shader;
    }

    protected PostEffectProcessor parseShader(MinecraftClient mc, Identifier location) throws IOException {
        PostEffectProcessor processor = mc.getShaderLoader().loadPostEffect(location, Set.of(PostEffectProcessor.MAIN));
        if (processor == null) {
            throw new IOException("Unable to load post-effect pipeline " + location);
        }
        return processor;
    }

    private void initShader() {
        try {
            PostEffectProcessor loaded = this.parseShader(this.mc, this.location);
            if (loaded != this.shader) {
                this.shader = loaded;
                this.setup();
            }
        } catch (IOException exception) {
            throw new RuntimeException("Failed to initialize post shader program " + this.location, exception);
        }
    }

    public void set(String name, int value) {
        this.set(name).set(value);
    }

    public void set(String name, float value) {
        this.set(name).set(value);
    }

    public void set(String name, float v0, float v1) {
        this.set(name).set(v0, v1);
    }

    public void set(String name, float v0, float v1, float v2, float v3) {
        this.set(name).set(v0, v1, v2, v3);
    }

    public void set(String name, float v0, float v1, float v2) {
        this.set(name).set(v0, v1, v2);
    }
}
