package dev.abstr3act.addon.gui;

import meteordevelopment.meteorclient.MeteorClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.jetbrains.annotations.NotNull;

public class MainMenuButton {
    public static boolean locked = false;
    private final float posX;
    private final float posY;
    private final float width;
    private final float height;
    private final String name;
    private final Runnable action;
    private final boolean isExit;
    private final float animationSpeed = 0.05F;
    private float animationProgress = 0.0F;

    public MainMenuButton(float posX, float posY, @NotNull String name, Runnable action, boolean isExit) {
        this.name = name;
        this.posX = posX;
        this.posY = posY;
        this.action = action;
        this.width = 214.0F;
        this.height = 38.0F;
        this.isExit = isExit;
    }

    public MainMenuButton(float posX, float posY, float width, float height, @NotNull String name, Runnable action, boolean isExit) {
        this.name = name;
        this.posX = posX;
        this.posY = posY;
        this.action = action;
        this.width = width;
        this.height = height;
        this.isExit = isExit;
    }

    public MainMenuButton(float posX, float posY, @NotNull String name, Runnable action) {
        this(posX, posY, name, action, false);
    }

    public void onRender(DrawContext context, float mouseX, float mouseY) {
        float halfOfWidth = MeteorClient.mc.getWindow().getScaledWidth() / 2.0F;
        float halfOfHeight = MeteorClient.mc.getWindow().getScaledHeight() / 2.0F;
        float x = halfOfWidth + this.posX;
        float y = halfOfHeight + this.posY;
        boolean hovered = mouseX >= x && mouseX <= x + this.width && mouseY >= y && mouseY <= y + this.height;
        this.animationProgress = hovered ? Math.min(1.0F, this.animationProgress + 0.05F) : Math.max(0.0F, this.animationProgress - 0.05F);
        int left = Math.round(x);
        int top = Math.round(y);
        int right = Math.round(x + this.width);
        int bottom = Math.round(y + this.height);
        int accent = this.isExit ? 0xFFE56B65 : 0xFFBABABA;
        int outlineAlpha = Math.round(80.0F + 175.0F * this.animationProgress);
        int backgroundAlpha = Math.round(24.0F + 72.0F * this.animationProgress);
        int outline = (outlineAlpha << 24) | (accent & 0x00FFFFFF);
        int background = (backgroundAlpha << 24) | (accent & 0x00FFFFFF);

        context.fill(left, top, right, bottom, background);
        context.fill(left, top, right, top + 1, outline);
        context.fill(left, bottom - 1, right, bottom, outline);
        context.fill(left, top + 1, left + 1, bottom - 1, outline);
        context.fill(right - 1, top + 1, right, bottom - 1, outline);

        int textColor = hovered ? 0xFFFFFFFF : 0xB3FFFFFF;
        int textX = Math.round(halfOfWidth + this.posX + this.width / 2.0F)
            - MeteorClient.mc.textRenderer.getWidth(this.name) / 2;
        int textY = Math.round(halfOfHeight + this.posY + this.height / 2.0F - 4.0F - this.animationProgress * 3.0F);
        context.drawText(MeteorClient.mc.textRenderer, Text.literal(this.name), textX, textY, textColor, false);
    }

    public void onClick(int mouseX, int mouseY) {
        float halfOfWidth = MeteorClient.mc.getWindow().getScaledWidth() / 2.0F;
        float halfOfHeight = MeteorClient.mc.getWindow().getScaledHeight() / 2.0F;
        float x = halfOfWidth + this.posX;
        float y = halfOfHeight + this.posY;
        boolean hovered = mouseX >= x && mouseX <= x + this.width && mouseY >= y && mouseY <= y + this.height;
        if (hovered) {
            this.action.run();
        }
    }
}
