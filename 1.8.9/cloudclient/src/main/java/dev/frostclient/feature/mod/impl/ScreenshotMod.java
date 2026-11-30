/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.feature.mod.impl;

import dev.frostclient.Frost;
import dev.frostclient.feature.mod.Mod;
import dev.frostclient.feature.mod.Type;
import dev.frostclient.feature.setting.Setting;
import net.minecraft.util.ChatComponentText;
import net.minecraft.util.ScreenShotHelper;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import org.lwjgl.input.Keyboard;

import java.awt.Toolkit;
import java.awt.datatransfer.DataFlavor;
import java.awt.datatransfer.Transferable;
import java.awt.datatransfer.UnsupportedFlavorException;
import java.awt.image.BufferedImage;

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
        // Same capture path vanilla's F2 uses, so it reads the game framebuffer
        // rather than whatever GL buffer happens to be bound during a key event.
        final BufferedImage image = ScreenShotHelper.createScreenshot(
                Frost.INSTANCE.mc.displayWidth,
                Frost.INSTANCE.mc.displayHeight,
                Frost.INSTANCE.mc.getFramebuffer()
        );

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

    private int getKey() {
        return Frost.INSTANCE.settingManager.getSettingByModAndName(getName(), "Keybinding").getKey();
    }
}
