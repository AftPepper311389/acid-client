package dev.abstr3act.addon.utils;

/** OpenGL state bridge for legacy render helpers on the 1.21.11 render backend. */
public final class RenderStateCompat {
    private RenderStateCompat() {}

    public static void enableBlend() { org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_BLEND); }
    public static void disableBlend() { org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_BLEND); }
    public static void defaultBlendFunc() { org.lwjgl.opengl.GL11.glBlendFunc(org.lwjgl.opengl.GL11.GL_SRC_ALPHA, org.lwjgl.opengl.GL11.GL_ONE_MINUS_SRC_ALPHA); }
    public static void enableDepthTest() { org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST); }
    public static void disableDepthTest() { org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_DEPTH_TEST); }
    public static void enableCull() { org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_CULL_FACE); }
    public static void disableCull() { org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_CULL_FACE); }
    public static void blendFunc(int source, int destination) { org.lwjgl.opengl.GL11.glBlendFunc(source, destination); }
    public static void blendFuncSeparate(int srcRgb, int dstRgb, int srcAlpha, int dstAlpha) { org.lwjgl.opengl.GL14.glBlendFuncSeparate(srcRgb, dstRgb, srcAlpha, dstAlpha); }
    public static void lineWidth(float width) { org.lwjgl.opengl.GL11.glLineWidth(width); }
    public static void depthMask(boolean enabled) { org.lwjgl.opengl.GL11.glDepthMask(enabled); }
    public static void enableScissor(int x, int y, int width, int height) { org.lwjgl.opengl.GL11.glEnable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST); org.lwjgl.opengl.GL11.glScissor(x, y, width, height); }
    public static void disableScissor() { org.lwjgl.opengl.GL11.glDisable(org.lwjgl.opengl.GL11.GL_SCISSOR_TEST); }
}
