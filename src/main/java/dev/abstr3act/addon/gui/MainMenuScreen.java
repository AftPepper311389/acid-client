package dev.abstr3act.addon.gui;

import dev.abstr3act.addon.modules.Lacrymira.HUDSetting;
import meteordevelopment.meteorclient.MeteorClient;
import meteordevelopment.meteorclient.gui.GuiThemes;
import meteordevelopment.meteorclient.gui.tabs.Tab;
import meteordevelopment.meteorclient.gui.tabs.Tabs;
import meteordevelopment.meteorclient.systems.modules.Modules;
import meteordevelopment.meteorclient.utils.Utils;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.NotNull;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class MainMenuScreen extends Screen {
    public static int ticksActive;
    private static MainMenuScreen INSTANCE = new MainMenuScreen();
    private final List<MainMenuButton> buttons = new ArrayList<>();
    public boolean confirm = false;

    protected MainMenuScreen() {
        super(Text.of("CMainMenuScreen"));
        INSTANCE = this;
        this.buttons
            .add(
                new MainMenuButton(
                    -110.0F,
                    -50.0F,
                    I18n.translate("menu.singleplayer", new Object[0]).toUpperCase(Locale.ROOT),
                    () -> MeteorClient.mc.setScreen(new SelectWorldScreen(this))
                )
            );
        this.buttons
            .add(
                new MainMenuButton(
                    -110.0F,
                    0.0F,
                    I18n.translate("menu.multiplayer", new Object[0]).toUpperCase(Locale.ROOT),
                    () -> MeteorClient.mc.setScreen(new MultiplayerScreen(this))
                )
            );
        this.buttons
            .add(
                new MainMenuButton(
                    -110.0F,
                    50.0F,
                    I18n.translate("menu.options", new Object[0]).toUpperCase(Locale.ROOT).replace(".", ""),
                    () -> MeteorClient.mc.setScreen(new OptionsScreen(this, MeteorClient.mc.options))
                )
            );
        this.buttons.add(new MainMenuButton(-110.0F, 100.0F, "ClickGUI".toUpperCase(Locale.ROOT), this::toggleGui));
        this.buttons
            .add(
                new MainMenuButton(
                    -110.0F, 150.0F, I18n.translate("menu.quit", new Object[0]).toUpperCase(Locale.ROOT), () -> MeteorClient.mc.setScreen(new ConfirmExitButton())
                )
            );
    }

    public static MainMenuScreen getInstance() {
        ticksActive = 0;
        if (INSTANCE == null) {
            INSTANCE = new MainMenuScreen();
        }

        return INSTANCE;
    }

    private void toggleGui() {
        if (Utils.canCloseGui()) {
            MeteorClient.mc.currentScreen.close();
        } else {
            ((Tab) Tabs.get().get(0)).openScreen(GuiThemes.get());
        }
    }

    public void tick() {
        ticksActive++;
        if (ticksActive > 400) {
            ticksActive = 0;
        }
    }

    public void render(@NotNull DrawContext context, int mouseX, int mouseY, float delta) {
        HUDSetting hudSetting = (HUDSetting) Modules.get().get(HUDSetting.class);
        float screenWidth = MeteorClient.mc.getWindow().getScaledWidth();
        float screenHeight = MeteorClient.mc.getWindow().getScaledHeight();
        float halfOfWidth = screenWidth / 2.0F;
        float halfOfHeight = screenHeight / 2.0F;
        float scaleFactor = (float) (((HUDSetting.bg) hudSetting.background.get()).getScale() * hudSetting.globalFactor.get());
        float imgWidth = ((HUDSetting.bg) hudSetting.background.get()).getWidth();
        float imgHeight = ((HUDSetting.bg) hudSetting.background.get()).getHeight();
        float scaledWidth = imgWidth * scaleFactor;
        float scaledHeight = imgHeight * scaleFactor;
        float maxOffsetX = (scaledWidth - screenWidth) / 2.0F;
        float maxOffsetY = (scaledHeight - screenHeight) / 2.0F;
        float normalizedMouseX = (mouseX - halfOfWidth) / halfOfWidth;
        float normalizedMouseY = (mouseY - halfOfHeight) / halfOfHeight;
        float offsetX = normalizedMouseX * maxOffsetX;
        float offsetY = normalizedMouseY * maxOffsetY;
        offsetX = Math.max(-maxOffsetX, Math.min(maxOffsetX, offsetX));
        offsetY = Math.max(-maxOffsetY, Math.min(maxOffsetY, offsetY));
        Identifier background = Identifier.of("acid", "gui/" + ((HUDSetting.bg) hudSetting.background.get()).getName());
        int backgroundWidth = ((HUDSetting.bg) hudSetting.background.get()).getWidth();
        int backgroundHeight = ((HUDSetting.bg) hudSetting.background.get()).getHeight();
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            background,
            Math.round(-maxOffsetX + offsetX),
            Math.round(-maxOffsetY + offsetY),
            0.0F,
            0.0F,
            Math.round(scaledWidth),
            Math.round(scaledHeight),
            backgroundWidth,
            backgroundHeight
        );
        Identifier foreground = Identifier.of("acid", "gui/lg_3.png");
        context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            foreground,
            Math.round(halfOfWidth - 150.0F),
            Math.round(halfOfHeight - 140.0F),
            0.0F,
            0.0F,
            300,
            70,
            600,
            140
        );
        drawTopFade(context, Math.round(screenWidth), Math.round(screenHeight));
        context.drawText(MeteorClient.mc.textRenderer, Text.literal("Compassion V8 Full Version"), 4, 5, 0xFFFFFFFF, false);
        context.drawText(MeteorClient.mc.textRenderer, Text.literal("Developing by Team Compassion"), 4, 17, 0xFFFFFFFF, false);
        this.buttons.forEach(b -> b.onRender(context, mouseX, mouseY));
    }

    private static void drawTopFade(DrawContext context, int width, int height) {
        int steps = 32;
        for (int step = 0; step < steps; step++) {
            int top = height * step / steps;
            int bottom = height * (step + 1) / steps;
            int alpha = Math.round(170.0F * (1.0F - step / (float) steps));
            context.fill(0, top, width, bottom, alpha << 24);
        }
    }

    public boolean mouseClicked(net.minecraft.client.gui.Click click, boolean doubled) {
        double mouseX = click.x();
        double mouseY = click.y();
        float halfOfWidth = MeteorClient.mc.getWindow().getScaledWidth() / 2.0F;
        float halfOfHeight = MeteorClient.mc.getWindow().getScaledHeight() / 2.0F;
        this.buttons.forEach(b -> b.onClick((int) mouseX, (int) mouseY));
        if (mouseX >= halfOfWidth - 50.0F && mouseX <= halfOfWidth + 50.0F
            && mouseY >= halfOfHeight + 70.0F && mouseY <= halfOfHeight + 80.0F) {
            this.confirm = true;
            MeteorClient.mc.setScreen(new TitleScreen());
            this.confirm = false;
        }

        return super.mouseClicked(click, doubled);
    }
}
