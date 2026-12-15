package com.sajmonoriginal.betterwithbags;

import com.sajmonoriginal.betterwithbags.item.BackpackItems;
import com.sajmonoriginal.betterwithbags.recipe.RecipeEntryBackpackUpgrade;
import net.minecraft.core.block.Blocks;
import net.minecraft.core.data.registry.Registries;
import net.minecraft.core.data.registry.recipe.RecipeGroup;
import net.minecraft.core.data.registry.recipe.RecipeSymbol;
import net.minecraft.core.data.registry.recipe.entry.RecipeEntryCrafting;
import net.minecraft.core.item.IItemConvertible;
import net.minecraft.core.item.Item;
import net.minecraft.core.item.ItemStack;
import net.minecraft.core.item.Items;
import turniplabs.halplibe.helper.RecipeBuilder;
import turniplabs.halplibe.util.RecipeEntrypoint;

import java.util.HashMap;
import java.util.Map;

public class BackpackRecipes implements RecipeEntrypoint {

    @Override
    public void onRecipesReady() {
        String modId = BetterWithBagsMod.MOD_ID;

        RecipeBuilder.Shaped(modId, "CLC", "LSL", "CLC")
            .addInput('L', Items.LEATHER)
            .addInput('C', Items.CLOTH)
            .addInput('S', Items.STRING)
            .create("backpack_small", new ItemStack(BackpackItems.BACKPACK_SMALL, 1));

        Map<Character, IItemConvertible> mediumInputs = new HashMap<>();
        mediumInputs.put('L', Items.LEATHER);
        mediumInputs.put('C', Items.CLOTH);
        mediumInputs.put('I', Items.INGOT_IRON);
        registerUpgrade("backpack_medium", BackpackItems.BACKPACK_SMALL, BackpackItems.BACKPACK_MEDIUM,
            new String[]{"CIC", "LBL", "CIC"}, mediumInputs);

        Map<Character, IItemConvertible> largeInputs = new HashMap<>();
        largeInputs.put('L', Items.LEATHER);
        largeInputs.put('C', Items.CLOTH);
        largeInputs.put('G', Items.INGOT_GOLD);
        registerUpgrade("backpack_large", BackpackItems.BACKPACK_MEDIUM, BackpackItems.BACKPACK_LARGE,
            new String[]{"CGC", "LBL", "CGC"}, largeInputs);

        Map<Character, IItemConvertible> reinforcedInputs = new HashMap<>();
        reinforcedInputs.put('D', Items.DIAMOND);
        reinforcedInputs.put('C', Items.CLOTH);
        reinforcedInputs.put('M', Blocks.MESH);
        registerUpgrade("backpack_reinforced", BackpackItems.BACKPACK_LARGE, BackpackItems.BACKPACK_REINFORCED,
            new String[]{"DCD", "MBM", "DCD"}, reinforcedInputs);

        Map<Character, IItemConvertible> netherInputs = new HashMap<>();
        netherInputs.put('O', Items.OLIVINE);
        netherInputs.put('C', Items.NETHERCOAL);
        netherInputs.put('M', Blocks.MESH_GOLD);
        registerUpgrade("backpack_nether", BackpackItems.BACKPACK_REINFORCED, BackpackItems.BACKPACK_NETHER,
            new String[]{"OCO", "MBM", "OCO"}, netherInputs);

        RecipeBuilder.Shaped(modId, "LWL", "LWL", "LLL")
            .addInput('L', Items.LEATHER)
            .addInput('W', Items.CLOTH)
            .create("bedroll", new ItemStack(BackpackItems.BEDROLL, 1));
    }

    @SuppressWarnings("unchecked")
    private static void registerUpgrade(String key, Item input, Item output, String[] shape, Map<Character, IItemConvertible> ingredients) {
        ItemStack anyInput = new ItemStack(input);
        anyInput.setMetadata(-1);

        RecipeSymbol[] symbols = new RecipeSymbol[9];
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                char symbol = shape[y].charAt(x);
                ItemStack stack = symbol == 'B' ? anyInput : ingredients.get(symbol).getDefaultStack();
                symbols[x + y * 3] = new RecipeSymbol(symbol, stack);
            }
        }

        RecipeGroup<RecipeEntryCrafting<?, ?>> workbench = (RecipeGroup<RecipeEntryCrafting<?, ?>>) RecipeBuilder.getRecipeGroup(
            BetterWithBagsMod.MOD_ID, "workbench", new RecipeSymbol(Blocks.WORKBENCH.getDefaultStack()));
        workbench.register(key, new RecipeEntryBackpackUpgrade(3, 3, symbols, new ItemStack(output), true));
    }

    @Override
    public void initNamespaces() {
        if (Registries.RECIPE_TYPES.getItem(RecipeEntryBackpackUpgrade.TYPE) == null) {
            Registries.RECIPE_TYPES.register(RecipeEntryBackpackUpgrade.TYPE, RecipeEntryBackpackUpgrade.class);
        }
        RecipeBuilder.initNameSpace(BetterWithBagsMod.MOD_ID);
    }
}
