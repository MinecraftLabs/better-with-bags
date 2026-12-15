package com.sajmonoriginal.betterwithbags.block;

import com.sajmonoriginal.betterwithbags.item.BackpackItems;
import com.sajmonoriginal.betterwithbags.item.BackpackTier;
import com.sajmonoriginal.betterwithbags.item.ItemBackpack;
import net.minecraft.core.block.Block;
import net.minecraft.core.block.BlockLogic;
import net.minecraft.core.block.entity.TileEntity;
import net.minecraft.core.block.material.Material;
import net.minecraft.core.entity.Mob;
import net.minecraft.core.entity.player.Player;
import net.minecraft.core.enums.EnumDropCause;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.util.helper.Direction;
import net.minecraft.core.util.helper.Side;
import net.minecraft.core.world.World;

public class BlockLogicBackpack extends BlockLogic {

    private final BackpackTier tier;

    public BlockLogicBackpack(Block<?> block, BackpackTier tier) {
        super(block, Material.cloth);
        this.tier = tier;
        setBlockBounds(0.1875, 0.0, 0.1875, 0.8125, 0.625, 0.8125);
    }

    public BackpackTier getTier() {
        return tier;
    }

    @Override
    public boolean isCubeShaped() {
        return false;
    }

    @Override
    public boolean isSolidRender() {
        return false;
    }

    @Override
    public boolean blocksLight() {
        return false;
    }

    @Override
    public void onBlockPlacedByMob(World world, int x, int y, int z, Side side, Mob mob, double xOffset, double yOffset) {
        Direction dir = mob.getHorizontalPlacementDirection(side).getOpposite();
        world.setBlockMetadataWithNotify(x, y, z, dir.getId());
    }

    @Override
    public void onBlockPlacedOnSide(World world, int x, int y, int z, Side side, double xOffset, double yOffset) {
        if (!side.isHorizontal()) {
            side = Side.SOUTH;
        }
        Direction dir = side.getDirection();
        world.setBlockMetadataWithNotify(x, y, z, dir.getId());
    }

    @Override
    public boolean onBlockRightClicked(World world, int x, int y, int z, Player player, Side side, double xOffset, double yOffset) {
        TileEntity te = world.getTileEntity(x, y, z);
        if (!(te instanceof TileEntityBackpack)) {
            return false;
        }
        if (player.distanceToSqr(x + 0.5, y + 0.5, z + 0.5) > 64.0) {
            return false;
        }

        TileEntityBackpack backpackTE = (TileEntityBackpack) te;
        if (backpackTE.getTier() != this.tier) {
            backpackTE.setTier(this.tier);
        }

        if (player.isSneaking()) {
            if (!world.isClientSide) {
                pickUpBackpack(world, x, y, z, player, backpackTE);
            }
            return true;
        }

        if (!world.isClientSide) {
            ((com.sajmonoriginal.betterwithbags.gui.BagScreens) player).betterWithBags$displayBackpackBlockScreen(backpackTE);
        }
        return true;
    }

    private void pickUpBackpack(World world, int x, int y, int z, Player player, TileEntityBackpack backpackTE) {
        ItemStack backpackItem = backpackTE.takeAsItem();
        world.setBlockWithNotify(x, y, z, 0);
        player.inventory.insertItem(backpackItem, false);
        if (backpackItem.stackSize > 0) {
            player.dropPlayerItem(backpackItem);
        }
        world.playSoundAtEntity(null, player, "random.pop", 0.2f,
            ((world.rand.nextFloat() - world.rand.nextFloat()) * 0.7f + 1.0f) * 2.0f);
    }

    @Override
    public ItemStack[] getBreakResult(World world, EnumDropCause cause, int x, int y, int z, int meta, TileEntity tileEntity) {
        if (cause == EnumDropCause.PICK_BLOCK) {
            return new ItemStack[]{new ItemStack(BackpackItems.getItemForTier(this.tier))};
        }
        if (tileEntity == null && world != null) {
            tileEntity = world.getTileEntity(x, y, z);
        }
        if (tileEntity instanceof TileEntityBackpack) {
            TileEntityBackpack backpackTE = (TileEntityBackpack) tileEntity;
            if (backpackTE.isTaken()) {
                return null;
            }
            if (backpackTE.getTier() != this.tier) {
                backpackTE.setTier(this.tier);
            }
            return new ItemStack[]{backpackTE.takeAsItem()};
        }
        return new ItemStack[]{new ItemStack(BackpackItems.getItemForTier(this.tier))};
    }
}
