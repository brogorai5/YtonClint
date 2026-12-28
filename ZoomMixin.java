package com.ytonclient.mixin;

import com.ytonclient.ModuleManager;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public class ZoomMixin {
    @Inject(method = "getFov", at = @At("RETURN"), cancellable = true)
    private void yton$zoom(CallbackInfoReturnable<Float> cir) {
        cir.setReturnValue(ModuleManager.ZOOM.apply(cir.getReturnValueF()));
    }
}
