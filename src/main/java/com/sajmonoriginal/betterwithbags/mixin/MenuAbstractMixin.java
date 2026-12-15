package com.sajmonoriginal.betterwithbags.mixin;

import net.minecraft.core.player.inventory.menu.MenuAbstract;
import net.minecraft.core.player.inventory.menu.MenuInventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MenuAbstract.class, remap = false)
public abstract class MenuAbstractMixin {
    @Unique
    private static final int BWB_INVENTORY_HOTBAR_START = 36;

    @Inject(method = "getHotbarSlotId", at = @At("HEAD"), cancellable = true)
    private void bwb$skipBackpackSlotsInHotbarId(int number, CallbackInfoReturnable<Integer> cir) {
        if ((Object) this instanceof MenuInventory) {
            cir.setReturnValue(BWB_INVENTORY_HOTBAR_START + number - 1);
        }
    }
}
