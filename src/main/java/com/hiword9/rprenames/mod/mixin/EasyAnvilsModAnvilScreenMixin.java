package com.hiword9.rprenames.mod.mixin;

import com.hiword9.rprenames.mod.gui.RPRAnvilScreen;
import fuzs.easyanvils.common.client.gui.screens.inventory.ModAnvilScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ModAnvilScreen.class)
abstract class EasyAnvilsModAnvilScreenMixin {
    @Inject(method = "subInit", at = @At("TAIL"))
    private void rprenames$init(CallbackInfo ci) {
        ((RPRAnvilScreen) this).rprenames$init();
    }

    @Inject(method = "onNameChanged", at = @At("RETURN"))
    private void rprenames$updatedName(String name, CallbackInfo ci) {
        ((RPRAnvilScreen) this).rprenames$updatedName();
    }
}
