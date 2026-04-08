package com.l0k4.client.mixin;

import com.l0k4.client.zoom.ZoomModule;
import net.minecraft.client.render.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(GameRenderer.class)
public class MixinGameRenderer {

    /**
     * Intercept the FOV value passed to the projection matrix.
     * Works by modifying the double arg in the getFov() pipeline.
     */
    @ModifyArg(
            method = "renderWorld",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/render/GameRenderer;getFov(Lnet/minecraft/client/render/Camera;FZ)D"
            ),
            index = 1
    )
    private float l0k4_modifyFovArg(float tickDelta) {
        return tickDelta; // passthrough — le vrai travail est dans getFov
    }

    @ModifyArg(
            method = "getFov(Lnet/minecraft/client/render/Camera;FZ)D",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/option/SimpleOption;getValue()Ljava/lang/Object;"
            ),
            index = 0,
            remap = false
    )
    private Object l0k4_unused(Object obj) {
        return obj;
    }
}
