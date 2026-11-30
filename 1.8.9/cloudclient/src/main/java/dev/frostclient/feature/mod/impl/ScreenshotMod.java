/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.feature.mod.impl;

import dev.frostclient.Frost;
import dev.frostclient.feature.mod.Mod;
import dev.frostclient.feature.mod.Type;
import dev.frostclient.feature.setting.Setting;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.util.ChatComponentText;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.BufferUtils;
import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;
import java.nio.IntBuffer;

public class ScreenshotMod extends Mod {

    public ScreenshotMod() {
        super(
                "Screenshot",
                "Copies a screenshot of the game window straight to your clipboard.",
                Type.Tweaks
        );

        Frost.INSTANCE.settingManager.addSetting(new Setting("Keybinding", this, Keyboard.KEY_F4));
    }

    @SubscribeEvent
    public void onKey(InputEvent.KeyInputEvent e) {
        if (Keyboard.getEventKeyState() && Keyboard.getEventKey() == getKey()) {
            copyScreenshotToClipboard();
        }
    }

    private void copyScreenshotToClipboard() {
        final BufferedImage image = captureFramebuffer();

        Transferable transferable = new Transferable() {
            @Override
            public DataFlavor[] getTransferDataFlavors() {
                return new DataFlavor[]{DataFlavor.imageFlavor};
            }

            @Override
            public boolean isDataFlavorSupported(DataFlavor flavor) {
                return DataFlavor.imageFlavor.equals(flavor);
            }

            @Override
            public Object getTransferData(DataFlavor flavor) throws UnsupportedFlavorException {
                if (!isDataFlavorSupported(flavor)) {
                    throw new UnsupportedFlavorException(flavor);
                }
                return image;
            }
        };

        String message;
        try {
            Toolkit.getDefaultToolkit().getSystemClipboard().setContents(transferable, null);
            message = "Screenshot copied to clipboard!";
        } catch (IllegalStateException ex) {
            message = "Couldn't copy screenshot: clipboard is busy, try again.";
        }

        if (Frost.INSTANCE.mc.thePlayer != null) {
            Frost.INSTANCE.mc.thePlayer.addChatMessage(new ChatComponentText(message));
        }
    }

    /**
     * Mirrors the capture half of 1.8.9's ScreenShotHelper.saveScreenshot (which has
     * no public capture-only method), so it reads the game framebuffer the same way F2 does.
     */

    private BufferedImage captureFramebuffer() {
        Framebuffer framebuffer = Frost.INSTANCE.mc.getFramebuffer();
        boolean fbo = OpenGlHelper.isFramebufferEnabled();

        int width = fbo ? framebuffer.framebufferTextureWidth : Frost.INSTANCE.mc.displayWidth;
        int height = fbo ? framebuffer.framebufferTextureHeight : Frost.INSTANCE.mc.displayHeight;

        IntBuffer pixelBuffer = BufferUtils.createIntBuffer(width * height);
        int[] pixels = new int[width * height];

        GL11.glPixelStorei(GL11.GL_PACK_ALIGNMENT, 1);
        GL11.glPixelStorei(GL11.GL_UNPACK_ALIGNMENT, 1);

        if (fbo) {
            GlStateManager.bindTexture(framebuffer.framebufferTexture);
            GL11.glGetTexImage(GL11.GL_TEXTURE_2D, 0, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        } else {
            GL11.glReadPixels(0, 0, width, height, GL12.GL_BGRA, GL12.GL_UNSIGNED_INT_8_8_8_8_REV, pixelBuffer);
        }

        pixelBuffer.get(pixels);
        TextureUtil.processPixelValues(pixels, width, height);

        if (!fbo) {
            BufferedImage image = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            image.setRGB(0, 0, width, height, pixels, 0, width);
            return image;
        }

        BufferedImage image = new BufferedImage(framebuffer.framebufferWidth, framebuffer.framebufferHeight, BufferedImage.TYPE_INT_RGB);
        int offset = framebuffer.framebufferTextureHeight - framebuffer.framebufferHeight;
        for (int y = offset; y < framebuffer.framebufferTextureHeight; y++) {
            for (int x = 0; x < framebuffer.framebufferWidth; x++) {
                image.setRGB(x, y - offset, pixels[y * framebuffer.framebufferTextureWidth + x]);
            }
        }
        return image;
    }

    private int getKey() {
        return Frost.INSTANCE.settingManager.getSettingByModAndName(getName(), "Keybinding").getKey();
    }
}
