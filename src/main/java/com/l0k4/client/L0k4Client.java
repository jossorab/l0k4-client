package com.l0k4.client;

import com.l0k4.client.fullbright.FullbrightModule;
import com.l0k4.client.hud.HudRenderer;
import com.l0k4.client.keystrokes.KeystrokesModule;
import com.l0k4.client.zoom.ZoomModule;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class L0k4Client implements ClientModInitializer {

    public static final String MOD_ID = "l0k4client";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final FullbrightModule FULLBRIGHT = new FullbrightModule();
    public static final ZoomModule ZOOM = new ZoomModule();
    public static final KeystrokesModule KEYSTROKES = new KeystrokesModule();
    public static final HudRenderer HUD = new HudRenderer();

    @Override
    public void onInitializeClient() {
        LOGGER.info("[L0K4 Client] Initializing...");

        ZOOM.init();
        FULLBRIGHT.init();
        KEYSTROKES.init();

        // Register HUD render callback
        HudRenderCallback.EVENT.register((drawContext, tickDelta) -> {
            HUD.render(drawContext, tickDelta);
            KEYSTROKES.render(drawContext);
        });

        LOGGER.info("[L0K4 Client] Ready!");
    }
}
