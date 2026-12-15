package com.sajmonoriginal.betterwithbags.mixin.client;

import com.sajmonoriginal.betterwithbags.item.ItemBackpack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.lang.I18n;
import net.minecraft.core.player.inventory.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Environment(EnvType.CLIENT)
@Mixin(value = TooltipElement.class, remap = false)
public abstract class TooltipElementMixin {

    @Inject(
        method = "getTooltipText(Lnet/minecraft/core/item/ItemStack;ZLnet/minecraft/core/player/inventory/slot/Slot;)Ljava/lang/String;",
        at = @At("RETURN"),
        cancellable = true
    )
    private void bwb$appendBackpackSummary(ItemStack stack, boolean showDescription, Slot slot, CallbackInfoReturnable<String> cir) {
        if (stack == null || !(stack.getItem() instanceof ItemBackpack)) {
            return;
        }
        String text = cir.getReturnValue();
        if (text == null || text.isEmpty()) {
            return;
        }

        I18n i18n = I18n.getInstance();
        ItemBackpack backpack = (ItemBackpack) stack.getItem();
        int occupied = ItemBackpack.getOccupiedSlotCount(stack);
        int capacity = backpack.getCapacity();

        StringBuilder sb = new StringBuilder(text);
        sb.append('\n');
        if (occupied > 0) {
            sb.append('\u00a7').append('7').append(i18n.translateKeyAndFormat("tooltip.betterwithbags.contents", occupied, capacity));
        } else {
            sb.append('\u00a7').append('7').append(i18n.translateKey("tooltip.betterwithbags.empty"));
        }
        if (ItemBackpack.hasAttachment(stack)) {
            sb.append('\n').append('\u00a7').append('e').append(i18n.translateKey("tooltip.betterwithbags.bedroll_attached"));
        }
        cir.setReturnValue(sb.toString());
    }
}
