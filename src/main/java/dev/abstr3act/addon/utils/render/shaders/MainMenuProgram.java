package dev.abstr3act.addon.utils.render.shaders;

import dev.abstr3act.addon.utils.render.CaptureMark;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ManagedCoreShader;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.ShaderEffectManager;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.Uniform1f;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.Uniform2f;
import dev.abstr3act.addon.utils.render.shaders.satin.api.managed.uniform.Uniform4f;
import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.SimpleFramebuffer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.Window;
import net.minecraft.util.Identifier;

public class MainMenuProgram {
    public static final ManagedCoreShader MAIN_MENU = ShaderEffectManager.getInstance()
        .manageCoreShader(Identifier.of("acid", "mainmenu"), VertexFormats.POSITION);
    public static float time_ = 10000.0F;
    private Uniform1f Time;
    private Uniform2f uSize;
    private Uniform4f color;
    private Framebuffer input;

    public MainMenuProgram() {
        this.setup();
    }

    public void setParameters(float x, float y, float width, float height) {
        float i = (float) MeteorClient.mc.getWindow().getScaleFactor();
        this.uSize.set(width * i, height * i);
        time_ = time_ + (float) (0.55 * AnimationUtility.deltaTime());
        this.Time.set(time_);
        java.awt.Color menuColor = CaptureMark.getColor(0);
        this.color.set(
            menuColor.getRed() / 255.0F,
            menuColor.getGreen() / 255.0F,
            menuColor.getBlue() / 255.0F,
            menuColor.getAlpha() / 255.0F
        );
    }

    public void use() {
        Framebuffer buffer = MinecraftClient.getInstance().getFramebuffer();
        if (this.input.textureWidth != buffer.textureWidth || this.input.textureHeight != buffer.textureHeight) {
            this.input.resize(buffer.textureWidth, buffer.textureHeight);
        }
        dev.abstr3act.addon.utils.RenderStateCompat.copyColorAttachment(buffer, this.input);
        dev.abstr3act.addon.utils.RenderStateCompat.setCoreShader(MAIN_MENU);
    }

    protected void setup() {
        this.uSize = MAIN_MENU.findUniform2f("uSize");
        this.Time = MAIN_MENU.findUniform1f("Time");
        this.color = MAIN_MENU.findUniform4f("color");
        Window window = MinecraftClient.getInstance().getWindow();
        this.input = new SimpleFramebuffer("MainMenuProgram", window.getFramebufferWidth(), window.getFramebufferHeight(), false);
    }
}
