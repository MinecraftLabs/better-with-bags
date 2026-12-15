package com.sajmonoriginal.betterwithbags.client;

import com.sajmonoriginal.betterwithbags.item.BackpackTier;
import com.sajmonoriginal.betterwithbags.item.ItemBackpack;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ItemElement;
import net.minecraft.client.gui.TooltipElement;
import net.minecraft.client.gui.container.ScreenContainerAbstract;
import net.minecraft.client.gui.container.ScreenInventory;
import net.minecraft.client.option.enums.DescriptionPromptEnum;
import net.minecraft.client.render.Font;
import net.minecraft.client.render.Lighting;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.player.inventory.slot.Slot;
import org.lwjgl.opengl.GL11;

@Environment(EnvType.CLIENT)
public final class BackpackTooltipRenderer {
    private static final int SLOT_SIZE = 18;
    private static final int ATTACHMENT_GAP = 4;

    private BackpackTooltipRenderer() {
    }

    public static void renderHoverPreview(
        ScreenContainerAbstract screen,
        Minecraft mc,
        Font font,
        TooltipElement tooltipElement,
        ItemElement itemElement,
        int mouseX,
        int mouseY
    ) {
        if (screen == null || mc == null || mc.thePlayer == null || font == null || tooltipElement == null || itemElement == null) {
            return;
        }
        if (mc.thePlayer.inventory.getHeldItemStack() != null) {
            return;
        }

        Slot hoveredSlot = screen.getSlotAtPosition(mouseX, mouseY);
        if (hoveredSlot == null || !hoveredSlot.hasItem()) {
            return;
        }

        ItemStack stack = hoveredSlot.getItemStack();
        if (stack == null || !(stack.getItem() instanceof ItemBackpack)) {
            return;
        }

        // Player inventory already expands the worn chestplate backpack panel below the inventory.
        if (screen instanceof ScreenInventory && stack == mc.thePlayer.inventory.armorInventory[2]) {
            return;
        }

        ItemBackpack backpack = (ItemBackpack) stack.getItem();
        BackpackTier tier = backpack.getTier();
        ItemStack[] contents = ItemBackpack.getBackpackContents(stack);
        ItemStack attachment = ItemBackpack.getAttachment(stack);

        boolean hasAnyItem = attachment != null;
        if (!hasAnyItem && contents != null) {
            for (ItemStack content : contents) {
                if (content != null) {
                    hasAnyItem = true;
                    break;
                }
            }
        }
        if (!hasAnyItem) {
            return;
        }

        int rows = tier.getRows();
        int cols = 9;
        boolean showAttachment = attachment != null
            && (tier == BackpackTier.LARGE || tier == BackpackTier.REINFORCED || tier == BackpackTier.NETHER);

        int gridWidth = cols * SLOT_SIZE;
        int innerWidth = gridWidth + (showAttachment ? ATTACHMENT_GAP + SLOT_SIZE : 0);
        int innerHeight = rows * SLOT_SIZE;

        int tipPad = tooltipElement.getPadding();
        int scaledW = mc.resolution.getScaledWidthScreenCoords();
        int scaledH = mc.resolution.getScaledHeightScreenCoords();

        String tooltipText = tooltipElement.getTooltipText(stack, DescriptionPromptEnum.showDescription(mc), hoveredSlot);
        if (tooltipText == null || tooltipText.isEmpty()) {
            return;
        }
        String[] lines = tooltipText.split("\n");
        int textWidth = 0;
        for (String line : lines) {
            textWidth = Math.max(textWidth, font.getStringWidth(line));
        }
        int textHeight = lines.length * 8 + Math.max(0, lines.length - 1) * 3;

        int offX = 8;
        int offY = -8;
        if (mouseX + offX + textWidth + 6 > scaledW) {
            offX = -offX - textWidth;
        }
        offY -= Math.max(0, mouseY + textHeight + offY + 6 - scaledH);

        int tipLeft = mouseX + offX;
        int tipTop = mouseY + offY;
        int tipBottom = tipTop + textHeight + tipPad * 2;

        int boxWidth = innerWidth + tipPad * 2;
        int boxHeight = innerHeight + tipPad * 2;

        int panelX = tipLeft;
        if (panelX + boxWidth + 4 > scaledW) {
            panelX = Math.max(2, scaledW - boxWidth - 4);
        }
        if (panelX < 2) {
            panelX = 2;
        }

        int panelY = tipBottom + 2;
        if (panelY + boxHeight + 2 > scaledH) {
            int aboveY = tipTop - boxHeight - 2;
            if (aboveY >= 2) {
                panelY = aboveY;
            } else {
                panelY = Math.max(2, scaledH - boxHeight - 2);
            }
        }

        GL11.glPushMatrix();
        GL11.glTranslatef(0.0F, 0.0F, 350.0F);
        Lighting.disable();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);

        tooltipElement.drawBackground(panelX, panelY, 0, 0, innerWidth, innerHeight);

        int originX = panelX + tipPad;
        int originY = panelY + tipPad;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = row * cols + col;
                if (slotIndex >= tier.getSlots()) {
                    continue;
                }
                int sx = originX + col * SLOT_SIZE;
                int sy = originY + row * SLOT_SIZE;
                drawSlotWell(screen, sx, sy, 0x70000000, 0x45FFFFFF);
            }
        }

        if (showAttachment) {
            int ax = originX + gridWidth + ATTACHMENT_GAP;
            int ay = originY;
            drawSlotWell(screen, ax, ay, 0x80C89628, 0x55F0C850);
        }

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < cols; col++) {
                int slotIndex = row * cols + col;
                if (slotIndex >= tier.getSlots() || contents == null) {
                    continue;
                }
                ItemStack content = contents[slotIndex];
                if (content != null) {
                    int sx = originX + col * SLOT_SIZE + 1;
                    int sy = originY + row * SLOT_SIZE + 1;
                    itemElement.render(content, sx, sy);
                }
            }
        }

        if (showAttachment && attachment != null) {
            int ax = originX + gridWidth + ATTACHMENT_GAP + 1;
            int ay = originY + 1;
            itemElement.render(attachment, ax, ay);
        }

        Lighting.disable();
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glColor4f(1.0F, 1.0F, 1.0F, 1.0F);
        GL11.glPopMatrix();
    }

    private static void drawSlotWell(ScreenContainerAbstract screen, int x, int y, int darkEdge, int lightEdge) {
        screen.drawRect(x + 1, y + 1, x + 17, y + 17, 0x55222222);
        screen.drawRect(x + 1, y + 1, x + 17, y + 2, darkEdge);
        screen.drawRect(x + 1, y + 1, x + 2, y + 17, darkEdge);
        screen.drawRect(x + 2, y + 16, x + 17, y + 17, lightEdge);
        screen.drawRect(x + 16, y + 2, x + 17, y + 17, lightEdge);
    }
}
