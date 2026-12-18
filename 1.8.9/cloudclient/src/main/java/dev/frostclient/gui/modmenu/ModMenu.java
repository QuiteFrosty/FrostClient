/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.gui.modmenu;

import dev.frostclient.Frost;
import dev.frostclient.gui.Style;
import dev.frostclient.gui.modmenu.impl.Panel;
import dev.frostclient.helpers.ResolutionHelper;
import dev.frostclient.helpers.TimeHelper;
import dev.frostclient.helpers.render.Helper2D;
import dev.frostclient.helpers.MathHelper;
import dev.frostclient.helpers.animation.Animate;
import dev.frostclient.helpers.animation.Easing;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;

import java.io.IOException;

public class ModMenu extends GuiScreen {

    // Panel (500x300) plus the sidebar left of it and room for the clock.
    private static final float FIT_WIDTH = 610f;
    private static final float FIT_HEIGHT = 330f;

    private final Panel panel = new Panel();

    private final Animate animateModMenu = new Animate();
    private final Animate animateClock = new Animate();
    private final Animate animateSnapping = new Animate();

    public ModMenu() {
        animateModMenu.setEase(Easing.CUBIC_OUT).setMin(0).setSpeed(1000).setReversed(false);
        animateClock.setEase(Easing.CUBIC_OUT).setMin(0).setMax(50).setSpeed(100).setReversed(false);
        animateSnapping.setEase(Easing.CUBIC_IN).setMin(0).setMax(50).setSpeed(100).setReversed(false);
    }

    /**
     * Draws the panel of the modmenu used to toggle mods and change settings
     *
     * @param mouseX The current X position of the mouse
     * @param mouseY The current Y position of the mouse
     * @param partialTicks The partial ticks used for rendering
     */

    @Override
    public void drawScreen(int mouseX, int mouseY, float partialTicks) {
        Helper2D.drawRectangle(0, 0, width, height, 0x70000000);

        float zoom = beginZoom();
        GlStateManager.pushMatrix();
        GlStateManager.scale(zoom, zoom, 1);
        try {
            int w = ResolutionHelper.getWidth();
            int h = ResolutionHelper.getHeight();
            int mx = (int) (mouseX / zoom);
            int my = (int) (mouseY / zoom);

            boolean roundedCorners = Frost.INSTANCE.optionManager.getOptionByName("Rounded Corners").isCheckToggled();
            int color = Frost.INSTANCE.optionManager.getOptionByName("Color").getColor().getRGB();

            float max = h / 2f + 150;
            animateModMenu.setMax(max).update();
            if (!animateModMenu.hasFinished()) {
                panel.setY(h - animateModMenu.getValueI());
            }
            panel.renderPanel(mx, my);
            panel.updatePosition(mx, my);

            /*
            Draws the time at the top right
             */

            animateClock.update();

            Helper2D.drawRoundedRectangle(w - 130, animateClock.getValueI() - 60, 140, 60, 10, Style.getColor(50).getRGB(), roundedCorners ? 0 : -1);
            Helper2D.drawPicture(w - 50, 5 - 50 + animateClock.getValueI(), 40, 40, color, "icon/clock.png");

            Frost.INSTANCE.fontHelper.size40.drawString(TimeHelper.getFormattedTimeMinute(), w - 120, 10 - 50 + animateClock.getValueI(), color);
            Frost.INSTANCE.fontHelper.size20.drawString(TimeHelper.getFormattedDate(), w - 120, 30 - 50 + animateClock.getValueI(), color);

            /*
            Draws the dark and light mode button on the bottom left
             */

            animateSnapping.update();
            Helper2D.drawRoundedRectangle(10, h - 50, 40, 40, 2, Style.getColor(40).getRGB(), roundedCorners ? 0 : -1);
            Helper2D.drawPicture(15, h - 45, 30, 30, color, Style.isDarkMode() ? "icon/dark.png" : "icon/light.png");
            Helper2D.drawRoundedRectangle(60, h - 50 + animateSnapping.getValueI(), 40, 40, 2, Style.getColor(40).getRGB(), roundedCorners ? 0 : -1);
            Helper2D.drawPicture(65, h - 45 + animateSnapping.getValueI(), 30, 30, color, Style.isSnapping() ? "icon/grid.png" : "icon/nogrid.png");
        } finally {
            GlStateManager.popMatrix();
            endZoom();
        }
    }

    /**
     * The panel is a fixed 500x300 GUI units, which doesn't fit at larger GUI scales on
     * smaller windows (e.g. GUI scale Auto on 854x480 or 1080p). When it wouldn't fit, the
     * menu is drawn zoomed out so it always fits on screen, with mouse input converted to match.
     */

    private float beginZoom() {
        float zoom = Math.min(1f, Math.min(width / FIT_WIDTH, height / FIT_HEIGHT));
        ResolutionHelper.setGuiZoom(zoom);
        return zoom;
    }

    private void endZoom() {
        ResolutionHelper.setGuiZoom(1f);
    }

    /**
     * Sets different values of the panel when any mouse button is clicked
     * Changes the darkMode boolean if the button in the bottom left is pressed
     *
     * @param mouseX The current X position of the mouse
     * @param mouseY The current Y position of the mouse
     * @param mouseButton The current mouse button which is pressed
     */

    @Override
    public void mouseClicked(int mouseX, int mouseY, int mouseButton) throws IOException {
        float zoom = beginZoom();
        try {
            int mx = (int) (mouseX / zoom);
            int my = (int) (mouseY / zoom);

            panel.mouseClicked(mx, my, mouseButton);
            if (mouseButton == 0) {
                if (MathHelper.withinBox(
                        panel.getX(), panel.getY(),
                        panel.getW(), panel.getH(),
                        mx, my
                )) {
                    panel.setDragging(true);
                    panel.setOffsetX(mx - panel.getX());
                    panel.setOffsetY(my - panel.getY());
                }

                if (MathHelper.withinBox(10, ResolutionHelper.getHeight() - 50, 40, 40, mx, my)) {
                    Style.setDarkMode(!Style.isDarkMode());
                }
            }
        } finally {
            endZoom();
        }
        super.mouseClicked(mouseX, mouseY, mouseButton);
    }

    @Override
    public void mouseReleased(int mouseX, int mouseY, int state) {
        float zoom = beginZoom();
        try {
            panel.setDragging(false);
            panel.mouseReleased((int) (mouseX / zoom), (int) (mouseY / zoom), state);
        } finally {
            endZoom();
        }
        super.mouseReleased(mouseX, mouseY, state);
    }

    @Override
    public void keyTyped(char typedChar, int keyCode) throws IOException {
        beginZoom();
        try {
            panel.keyTyped(typedChar, keyCode);
        } finally {
            endZoom();
        }
        super.keyTyped(typedChar, keyCode);
    }

    /**
     * Loads a shader to blur the screen when the gui is opened
     */

    @Override
    public void initGui() {
        beginZoom();
        try {
            panel.initGui();
        } finally {
            endZoom();
        }
        mc.entityRenderer.loadShader(new ResourceLocation("shaders/post/blur.json"));
        super.initGui();
    }

    /**
     * Deleted all shaderGroups in order to remove the screen blur when the gui is closed
     */

    @Override
    public void onGuiClosed() {
        // A click can open another screen mid-input; make sure it starts with no zoom.
        endZoom();
        if (mc.entityRenderer.getShaderGroup() != null) {
            mc.entityRenderer.getShaderGroup().deleteShaderGroup();
        }
        super.onGuiClosed();
    }
}
