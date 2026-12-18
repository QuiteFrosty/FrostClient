/*
 * Copyright (c) 2022 DupliCAT
 * GNU Lesser General Public License v3.0
 */

package dev.frostclient.helpers.render;

import dev.frostclient.Frost;
import dev.frostclient.helpers.ResolutionHelper;
import org.lwjgl.opengl.GL11;

import static org.lwjgl.opengl.GL11.GL_SCISSOR_TEST;

public class GLHelper {

    /**
     * Scissors out everything outside a rectangle using GL_SCISSOR_TEST
     *
     * @param x      Left X coordinate of the rectangle
     * @param y      Top Y coordinate of the rectangle
     * @param width  The width of the rectangle
     * @param height The height of the rectangle
     */

    public static void startScissor(int x, int y, int width, int height) {
        float scale = ResolutionHelper.getPixelScale();
        GL11.glEnable(GL_SCISSOR_TEST);
        GL11.glScissor(
                (int) (x * scale),
                (int) (Frost.INSTANCE.mc.displayHeight - (y + height) * scale),
                (int) (width * scale),
                (int) (height * scale)
        );
    }

    /**
     * Stops the scissors
     */

    public static void endScissor() {
        GL11.glDisable(GL_SCISSOR_TEST);
    }

    /**
     * Scales everything with the given scale amount
     *
     * @param x X Position of the Object
     * @param y Y Position of the Object
     * @param scale The Amount the Object should be scaled
     */

    public static void startScale(int x, int y, float scale) {
        GL11.glPushMatrix();
        GL11.glTranslatef(x, y, 1);
        GL11.glScalef(scale, scale, 1);
        GL11.glTranslatef(-x, -y, -1);
    }

    /**
     * Stops scaling
     */

    public static void endScale() {
        GL11.glPopMatrix();
    }
}
