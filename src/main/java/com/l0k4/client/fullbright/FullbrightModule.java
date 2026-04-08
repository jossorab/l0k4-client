package com.l0k4.client.fullbright;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

@Environment(EnvType.CLIENT)
public class FullbrightModule {

    private static KeyBinding toggleKey;
    private static boolean enabled = false;
    private static double savedGamma = 1.0;

    private static final double FULLBRIGHT_GAMMA = 16.0;

    public void init() {
        toggleKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.l0k4client.fullbright",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_F7,
                "category.l0k4client"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) return;

            while (toggleKey.wasPressed()) {
                enabled = !enabled;

                SimpleOption<Double> gammaOption = client.options.getGamma();

                if (enabled) {
                    savedGamma = gammaOption.getValue();
                    gammaOption.setValue(FULLBRIGHT_GAMMA);
                    client.player.sendMessage(
                            net.minecraft.text.Text.literal("§a[L0K4] §fFullbright §aON"),
                            true
                    );
                } else {
                    gammaOption.setValue(savedGamma);
                    client.player.sendMessage(
                            net.minecraft.text.Text.literal("§a[L0K4] §fFullbright §cOFF"),
                            true
                    );
                }
            }
        });
    }

    public static boolean isEnabled() {
        return enabled;
    }
}
