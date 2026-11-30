/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.config;

import com.google.gson.Gson;
import dev.frostclient.Frost;
import dev.frostclient.feature.mod.Mod;
import dev.frostclient.feature.option.Option;
import dev.frostclient.feature.setting.Setting;
import dev.frostclient.gui.Style;
import dev.frostclient.helpers.OSHelper;

import java.awt.*;
import java.io.FileNotFoundException;
import java.io.FileReader;

public class ConfigLoader {

    /**
     * Loads the config from .minecraft/frostclient/config.json
     */

    /**
     * Mods, settings and options are matched by name rather than list position, so adding,
     * removing or reordering them in an update doesn't apply saved values to the wrong thing.
     * Anything missing from the file keeps its default; anything no longer in the client is ignored.
     */

    public static void loadConfig() throws FileNotFoundException {
        FileReader reader = new FileReader(OSHelper.getFrostDirectory() + "config.json");

        Config config = new Gson().fromJson(reader, Config.class);
        if (config == null) {
            return;
        }

        if (config.getConfig() != null) {
            for (ModConfig modConfig : config.getConfig()) {
                if (modConfig == null || modConfig.getName() == null) {
                    continue;
                }

                Mod mod = Frost.INSTANCE.modManager.getMod(modConfig.getName());
                if (mod == null) {
                    continue;
                }

                mod.setToggled(modConfig.isToggled());

                if (modConfig.getSettings() != null) {
                    for (Setting configSetting : modConfig.getSettings()) {
                        if (configSetting == null || configSetting.getName() == null) {
                            continue;
                        }
                        Setting clientSetting = Frost.INSTANCE.settingManager.getSettingByModAndName(mod.getName(), configSetting.getName());
                        if (clientSetting != null && configSetting.getMode() != null && configSetting.getMode().equals(clientSetting.getMode())) {
                            applySetting(configSetting, clientSetting);
                        }
                    }
                }

                if (Frost.INSTANCE.hudEditor.getHudMod(mod.getName()) != null && modConfig.getPositions() != null && modConfig.getPositions().length >= 2) {
                    Frost.INSTANCE.hudEditor.getHudMod(mod.getName()).setX(modConfig.getPositions()[0]);
                    Frost.INSTANCE.hudEditor.getHudMod(mod.getName()).setY(modConfig.getPositions()[1]);
                    Frost.INSTANCE.hudEditor.getHudMod(mod.getName()).setSize(modConfig.getSize());
                }
            }
        }

        if (config.getOptionsConfigList() != null) {
            for (Option configOption : config.getOptionsConfigList()) {
                if (configOption == null || configOption.getName() == null) {
                    continue;
                }
                Option clientOption = Frost.INSTANCE.optionManager.getOptionByName(configOption.getName());
                if (clientOption != null && configOption.getMode() != null && configOption.getMode().equals(clientOption.getMode())) {
                    applyOption(configOption, clientOption);
                }
            }
        }

        Style.setDarkMode(config.isDarkMode());
        Style.setSnapping(config.isSnapping());
    }

    private static void applySetting(Setting configSetting, Setting clientSetting) {
        switch (configSetting.getMode()) {
            case "CheckBox":
                clientSetting.setCheckToggled(configSetting.isCheckToggled());
                break;
            case "Slider":
                clientSetting.setCurrentNumber(configSetting.getCurrentNumber());
                break;
            case "ModePicker":
                clientSetting.setCurrentMode(configSetting.getCurrentMode());
                clientSetting.setModeIndex(configSetting.getModeIndex());
                break;
            case "ColorPicker":
                clientSetting.setColor(configSetting.getColor());
                clientSetting.setSideColor(configSetting.getSideColor());
                clientSetting.setSideSlider(configSetting.getSideSlider());
                clientSetting.setMainSlider(configSetting.getMainSlider());
                break;
            case "CellGrid":
                clientSetting.setCells(configSetting.getCells());
                break;
            case "Keybinding":
                clientSetting.setKey(configSetting.getKey());
                break;
            case "TextBox":
                if (configSetting.getText() != null) {
                    clientSetting.setText(configSetting.getText());
                    clientSetting.setCursorPosition(configSetting.getText().length());
                }
                break;
        }
    }

    private static void applyOption(Option configOption, Option clientOption) {
            switch (configOption.getMode()) {
                case "CheckBox":
                    boolean toggled = configOption.isCheckToggled();
                    clientOption.setCheckToggled(toggled);
                    break;
                case "Slider":
                    float amount = configOption.getCurrentNumber();
                    clientOption.setCurrentNumber(amount);
                    break;
                case "ModePicker":
                    String mode = configOption.getCurrentMode();
                    int index = configOption.getModeIndex();
                    clientOption.setCurrentMode(mode);
                    clientOption.setModeIndex(index);
                    break;
                case "ColorPicker":
                    Color color = configOption.getColor();
                    Color sideColor = configOption.getSideColor();
                    float sideSlider = configOption.getSideSlider();
                    float[] mainSlider = configOption.getMainSlider();
                    clientOption.setColor(color);
                    clientOption.setSideColor(sideColor);
                    clientOption.setSideSlider(sideSlider);
                    clientOption.setMainSlider(mainSlider);
                    break;
                case "CellGrid":
                    boolean[][] cells = configOption.getCells();
                    clientOption.setCells(cells);
                    break;
                case "Keybinding":
                    int key = configOption.getKey();
                    clientOption.setKey(key);
                    break;
                case "TextBox":
                    if (configOption.getText() != null) {
                        clientOption.setText(configOption.getText());
                    }
                    break;
            }
    }
}
