package com.sajmonoriginal.betterwithbags.mixin.client;

import com.sajmonoriginal.betterwithbags.client.BackpackTooltipRenderer;
import com.sajmonoriginal.betterwithbags.slot.SlotBackpack;
import com.sajmonoriginal.betterwithbags.slot.SlotBackpackAttachment;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.Screen;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.core.player.inventory.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(value = ScreenContainerAbstract.class, remap = false)
public abstract class ScreenContainerAbstractMixin extends Screen {

    @Shadow
    TooltipElement tooltipElement;

    @Shadow
    ItemElement itemElement;

    @Shadow
    public abstract Slot getSlotAtPosition(int mouseX, int mouseY);

    @Inject(method = "getSlotId", at = @At("RETURN"), cancellable = true)
    private void bwb$allowBackpackSlotClicks(int mouseX, int mouseY, CallbackInfoReturnable<Integer> cir) {
        if (cir.getReturnValue() == -999) {
            Slot slot = getSlotAtPosition(mouseX, mouseY);
            if (slot instanceof SlotBackpack || slot instanceof SlotBackpackAttachment) {
                cir.setReturnValue(slot.index);
            }
        }
    }

    @Inject(method = "render", at = @At("RETURN"))
    private void bwb$renderBackpackHoverPreview(int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        BackpackTooltipRenderer.renderHoverPreview(
            (ScreenContainerAbstract) (Object) this,
            this.mc,
            this.font,
            this.tooltipElement,
            this.itemElement,
            mouseX,
            mouseY
        );
    }
}
