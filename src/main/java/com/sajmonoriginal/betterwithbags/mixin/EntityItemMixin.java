package com.sajmonoriginal.betterwithbags.mixin;

import com.sajmonoriginal.betterwithbags.item.BackpackTier;
import com.sajmonoriginal.betterwithbags.item.ItemBackpack;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.Entity;
import net.minecraft.core.entity.EntityItem;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = EntityItem.class, remap = false)
public abstract class EntityItemMixin extends Entity {

    @Shadow
    public ItemStack item;

    @Shadow
    public int age;

    protected EntityItemMixin(World world) {
        super(world);
    }

    @Inject(method = "<init>(Lnet/minecraft/core/world/World;DDDLnet/minecraft/core/item/ItemStack;)V", at = @At("RETURN"))
    private void bwb$setFireImmuneForNetherBackpack(World world, double x, double y, double z, ItemStack itemStack, CallbackInfo ci) {
        if (itemStack != null && itemStack.getItem() instanceof ItemBackpack) {
            BackpackTier tier = ((ItemBackpack) itemStack.getItem()).getTier();
            if (tier.isFireResistant()) {
                this.fireImmune = true;
            }
        }
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void bwb$protectDroppedBackpack(CallbackInfo ci) {
        if (this.item != null && this.item.getItem() instanceof ItemBackpack) {
            if (this.age > 100) {
                this.age = 100;
            }
            BackpackTier tier = ((ItemBackpack) this.item.getItem()).getTier();
            if (tier.isFireResistant()) {
                this.fireImmune = true;
                if (this.world != null && this.world.isMaterialInBB(this.bb, Material.lava)) {
                    this.xd *= 0.92;
                    this.zd *= 0.92;
                    this.yd = Math.min(this.yd + 0.04, 0.08);
                }
            }
        }
    }
}
