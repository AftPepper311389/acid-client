package dev.abstr3act.addon.utils.render;

import dev.abstr3act.addon.utils.RenderStateCompat;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

import java.awt.image.BufferedImage;

public class ImageRenderer {
    private static final Identifier TEXTURE_ID = Identifier.of("acid", "dynamic/image");
    private static NativeImageBackedTexture texture;

    public static void uploadImageToTexture(BufferedImage image) {
        NativeImage nativeImage = new NativeImage(image.getWidth(), image.getHeight(), true);
        for (int y = 0; y < image.getHeight(); y++) {
            for (int x = 0; x < image.getWidth(); x++) {
                nativeImage.setColorArgb(x, y, image.getRGB(x, y));
            }
        }

        if (texture == null) {
            texture = new NativeImageBackedTexture(() -> "acid dynamic image", nativeImage);
            MinecraftClient.getInstance().getTextureManager().registerTexture(TEXTURE_ID, texture);
        } else {
            texture.setImage(nativeImage);
            texture.upload();
        }
    }

    public static void drawImage(MatrixStack matrices, int x, int y, int width, int height) {
        if (texture == null) return;
        RenderStateCompat.setShaderTexture(0, TEXTURE_ID);
        Render2DEngine.renderTexture(matrices, x, y, width, height, 0.0F, 0.0F, width, height, width, height);
    }
}
