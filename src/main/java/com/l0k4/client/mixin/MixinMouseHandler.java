package com.l0k4.client.mixin;

import com.l0k4.client.zoom.ZoomModule;
import net.minecraft.client.Mouse;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(Mouse.class)
public class MixinMouseHandler {

    /**
     * Réduit la sensibilité de la souris pendant le zoom pour un mouvement fluide.
     */
    @ModifyArg(
            method = "updateMouse",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
            ),
            index = 0
    )
    private double l0k4_reduceMouseSensitivityX(double deltaX) {
        if (ZoomModule.isZooming()) return deltaX * 0.15;
        return deltaX;
    }

    @ModifyArg(
            method = "updateMouse",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/network/ClientPlayerEntity;changeLookDirection(DD)V"
            ),
            index = 1
    )
    private double l0k4_reduceMouseSensitivityY(double deltaY) {
        if (ZoomModule.isZooming()) return deltaY * 0.15;
        return deltaY;
    }
}
