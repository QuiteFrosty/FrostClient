/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.feature.mod.impl;

import dev.frostclient.Frost;
import dev.frostclient.feature.mod.Mod;
import dev.frostclient.feature.mod.Type;
import dev.frostclient.feature.setting.Setting;
import net.minecraft.client.gui.GuiGameOver;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.client.event.ClientChatReceivedEvent;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class AutoGGMod extends Mod {

    /**
     * Lines minigame servers (Hypixel and similar) print in the end-of-game summary.
     * These summary lines are centred with leading spaces, which player chat never
     * starts with, so matching only space-prefixed lines keeps chat from triggering it.
     */
    private static final String[] GAME_END_TRIGGERS = {
            "1st Killer -",
            "1st Place -",
            "1st Place:",
            "Winner:",
            "Winner -",
            "Winners:",
            "Winners -",
            "Winning Team -",
            "Winning Team:",
            "Top Seeker:",
            "Top Survivors",
            "Last team standing!",
            "Most Kills:",
            "Damage Dealt -"
    };

    private static final long COOLDOWN_MS = 10000;

    private int ticksUntilSend = -1;
    private long lastSentAt = 0;

    public AutoGGMod() {
        super(
                "AutoGG",
                "Says gg automatically when a minigame ends, and can respawn you instantly on death.",
                Type.Mechanic
        );

        Frost.INSTANCE.settingManager.addSetting(new Setting("Send Message", this, true));
        Frost.INSTANCE.settingManager.addSetting(new Setting("Message", this, "gg", "gg", 2));
        Frost.INSTANCE.settingManager.addSetting(new Setting("Auto Respawn", this, true));
        // Appended after the original three so configs saved by 1.5.0 still line up
        // (ConfigLoader matches settings by position, not by name).
        Frost.INSTANCE.settingManager.addSetting(new Setting("Send On", this, "Game End", 0, new String[]{"Game End", "Death", "Both"}));
        Frost.INSTANCE.settingManager.addSetting(new Setting("Delay (Seconds)", this, 5, 1));
    }

    @Override
    public void onDisable() {
        super.onDisable();
        ticksUntilSend = -1;
    }

    @SubscribeEvent
    public void onChat(ClientChatReceivedEvent e) {
        // type 2 is the action bar, never part of the end-of-game summary
        if (e.type == 2 || !sendsOn("Game End")) {
            return;
        }

        String line = EnumChatFormatting.getTextWithoutFormattingCodes(e.message.getUnformattedText());
        if (line == null || !line.startsWith(" ")) {
            return;
        }

        String trimmed = line.trim();
        for (String trigger : GAME_END_TRIGGERS) {
            if (trimmed.startsWith(trigger) || trimmed.contains(" - " + trigger)) {
                queueMessage();
                return;
            }
        }
    }

    @SubscribeEvent
    public void onGuiOpen(GuiOpenEvent e) {
        if (!(e.gui instanceof GuiGameOver) || Frost.INSTANCE.mc.thePlayer == null) {
            return;
        }

        if (sendsOn("Death")) {
            queueMessage();
        }

        if (getSetting("Auto Respawn").isCheckToggled()) {
            Frost.INSTANCE.mc.thePlayer.respawnPlayer();
            // Mirror vanilla's Respawn button, which also closes the death screen.
            e.gui = null;
        }
    }

    @SubscribeEvent
    public void onTick(TickEvent.ClientTickEvent e) {
        if (e.phase != TickEvent.Phase.END || ticksUntilSend < 0) {
            return;
        }

        if (ticksUntilSend-- > 0) {
            return;
        }

        ticksUntilSend = -1;
        String message = getSetting("Message").getText();
        if (Frost.INSTANCE.mc.thePlayer != null && message != null && !message.trim().isEmpty()) {
            Frost.INSTANCE.mc.thePlayer.sendChatMessage(message);
            lastSentAt = System.currentTimeMillis();
        }
    }

    /**
     * Several summary lines arrive per game, so only the first one in the cooldown window
     * (and only one pending at a time) actually queues a message.
     */

    private void queueMessage() {
        if (!getSetting("Send Message").isCheckToggled()
                || ticksUntilSend >= 0
                || System.currentTimeMillis() - lastSentAt < COOLDOWN_MS) {
            return;
        }

        ticksUntilSend = Math.round(getSetting("Delay (Seconds)").getCurrentNumber() * 20);
    }

    private boolean sendsOn(String trigger) {
        String mode = getSetting("Send On").getCurrentMode();
        return "Both".equals(mode) || trigger.equals(mode);
    }

    private Setting getSetting(String name) {
        return Frost.INSTANCE.settingManager.getSettingByModAndName(getName(), name);
    }
}
