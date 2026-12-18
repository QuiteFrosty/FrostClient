package dev.frostclient.helpers;

import dev.frostclient.Frost;
import net.minecraft.client.gui.ScaledResolution;

public class ResolutionHelper {

    private static ScaledResolution scaledResolution;

    /**
     * Extra scale applied on top of Minecraft's GUI scale. Screens that don't fit at the
     * player's GUI scale (the mod menu) set this while they draw or handle input, and reset
     * it to 1 afterwards, so everything else keeps using normal GUI coordinates.
     */
    private static float guiZoom = 1f;

    public static int getHeight() {
        scaledResolution = new ScaledResolution(Frost.INSTANCE.mc);
        return (int) (scaledResolution.getScaledHeight() / guiZoom);
    }

    public static int getWidth() {
        scaledResolution = new ScaledResolution(Frost.INSTANCE.mc);
        return (int) (scaledResolution.getScaledWidth() / guiZoom);
    }

    public static int getFactor() {
        scaledResolution = new ScaledResolution(Frost.INSTANCE.mc);
        return scaledResolution.getScaleFactor();
    }

    /**
     * @return Screen pixels per GUI unit, including the current GUI zoom
     */

    public static float getPixelScale() {
        return getFactor() * guiZoom;
    }

    public static float getGuiZoom() {
        return guiZoom;
    }

    public static void setGuiZoom(float zoom) {
        guiZoom = zoom;
    }
}
