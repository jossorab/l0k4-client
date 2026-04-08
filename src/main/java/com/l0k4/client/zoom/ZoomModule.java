package com.l0k4.client.zoom;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class ZoomModule {

    private static KeyBinding zoomKey;
    private static boolean zooming = false;

    // FOV par défaut sauvegardé
    private static double originalFov = 70.0;

    // FOV cible en zoom
    private static final double ZOOM_FOV = 10.0;

    // Smooth transition
    private static double currentFov = 70.0;
    private static final double TRANSITION_SPEED = 0.25;

    public void init() {
        zoomKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.l0k4client.zoom",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_C,
                "category.l0k4client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            boolean wasZooming = zooming;
            zooming = zoomKey.isPressed();

            // Sauvegarde du FOV original quand on commence à zoomer
            if (zooming && !wasZooming) {
                originalFov = client.options.getFov().getValue();
            }
        });
    }

    /**
     * Appelé depuis le MixinGameRenderer pour modifier le FOV.
     */
    public static double getModifiedFov(double baseFov) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null) return baseFov;

        double target = zooming ? ZOOM_FOV : baseFov;
        currentFov += (target - currentFov) * TRANSITION_SPEED;

        // Snap si très proche
        if (Math.abs(currentFov - target) < 0.1) currentFov = target;

        return currentFov;
    }

    public static boolean isZooming() {
        return zooming;
    }
}
