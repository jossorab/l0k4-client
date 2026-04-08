package com.l0k4.client.keystrokes;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class KeystrokesModule {

    // Position à l'écran (bas-droite)
    private static final int KEY_W = 28;
    private static final int KEY_H = 14;
    private static final int GAP = 2;

    public void init() {
        // Rien à enregistrer, on lit directement l'état des touches GLFW
    }

    public void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.currentScreen != null) return;

        int screenW = mc.getWindow().getScaledWidth();
        int screenH = mc.getWindow().getScaledHeight();

        // Coin bas-droit, 5px de marge
        int baseX = screenW - (KEY_W * 3 + GAP * 2) - 5;
        int baseY = screenH - (KEY_H * 3 + GAP * 2) - 20;

        long handle = mc.getWindow().getHandle();

        boolean w     = isKeyDown(handle, GLFW.GLFW_KEY_W);
        boolean a     = isKeyDown(handle, GLFW.GLFW_KEY_A);
        boolean s     = isKeyDown(handle, GLFW.GLFW_KEY_S);
        boolean d     = isKeyDown(handle, GLFW.GLFW_KEY_D);
        boolean space = isKeyDown(handle, GLFW.GLFW_KEY_SPACE);
        boolean lmb   = isMouseDown(handle, GLFW.GLFW_MOUSE_BUTTON_LEFT);
        boolean rmb   = isMouseDown(handle, GLFW.GLFW_MOUSE_BUTTON_RIGHT);

        // Ligne 1 : W centré
        int row1Y = baseY;
        int wX = baseX + KEY_W + GAP;
        drawKey(ctx, mc, "W", wX, row1Y, w);

        // Ligne 2 : A S D
        int row2Y = baseY + KEY_H + GAP;
        drawKey(ctx, mc, "A", baseX, row2Y, a);
        drawKey(ctx, mc, "S", baseX + KEY_W + GAP, row2Y, s);
        drawKey(ctx, mc, "D", baseX + (KEY_W + GAP) * 2, row2Y, d);

        // Ligne 3 : SPACE (large)
        int row3Y = baseY + (KEY_H + GAP) * 2;
        int spaceW = KEY_W * 3 + GAP * 2;
        drawKeyCustom(ctx, mc, "SPACE", baseX, row3Y, spaceW, KEY_H, space);

        // CPS counters (LMB / RMB) au-dessus du W
        int cpsY = baseY - KEY_H - GAP;
        drawKey(ctx, mc, lmb ? "§cLMB" : "LMB", baseX, cpsY, lmb);
        drawKey(ctx, mc, rmb ? "§cRMB" : "RMB", baseX + KEY_W + GAP, cpsY, rmb);
    }

    private void drawKey(DrawContext ctx, MinecraftClient mc,
                         String label, int x, int y, boolean pressed) {
        drawKeyCustom(ctx, mc, label, x, y, KEY_W, KEY_H, pressed);
    }

    private void drawKeyCustom(DrawContext ctx, MinecraftClient mc,
                                String label, int x, int y,
                                int w, int h, boolean pressed) {
        // Fond
        int bg = pressed ? 0xBB44FF88 : 0x88111111;
        int border = pressed ? 0xFF44FF88 : 0xFF444444;

        ctx.fill(x, y, x + w, y + h, bg);
        // Bordure (4 lignes)
        ctx.fill(x,         y,         x + w,     y + 1,     border);
        ctx.fill(x,         y + h - 1, x + w,     y + h,     border);
        ctx.fill(x,         y,         x + 1,     y + h,     border);
        ctx.fill(x + w - 1, y,         x + w,     y + h,     border);

        // Texte centré
        int textColor = pressed ? 0xFF000000 : 0xFFCCCCCC;
        int textW = mc.textRenderer.getWidth(label);
        int tx = x + (w - textW) / 2;
        int ty = y + (h - 8) / 2;
        ctx.drawText(mc.textRenderer, label, tx, ty, textColor, false);
    }

    private boolean isKeyDown(long handle, int key) {
        return InputUtil.isKeyPressed(handle, key);
    }

    private boolean isMouseDown(long handle, int button) {
        return GLFW.glfwGetMouseButton(handle, button) == GLFW.GLFW_PRESS;
    }
}
