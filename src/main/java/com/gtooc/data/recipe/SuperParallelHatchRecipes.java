package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTOMaterials;
import com.gtocore.data.techtree.BaseNodes;
import com.gtooc.common.data.GTOOCMachines;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.ForgeRegistries;

import java.util.Locale;

public final class SuperParallelHatchRecipes {
    private SuperParallelHatchRecipes() {}

    public static void register() {
        var hatch = GTOOCMachines.superParallelHatchDefinition();
        int tier = GTValues.UIV;
        var recipe = GTOOCRecipeTypes.builder(GTRecipeTypes.ASSEMBLY_LINE_RECIPES, hatch.getId());
        for (int hatchTier = GTValues.IV; hatchTier <= GTValues.MAX; hatchTier++) {
            recipe.inputItems(new ItemStack(parallelHatch(hatchTier), 64));
        }
        GTOOCRecipeTypes.save(GTOOCRecipeTypes.researchNode(recipe
                .inputItems(GTOItems.INFINITY_SINGULARITY, 64)
                .inputItems(GTOItems.CHAOTIC_ENERGY_CORE, 16)
                .inputItems(GTOItems.CREATE_ULTIMATE_BATTERY, 16)
                .inputItems(CustomTags.MAX_CIRCUITS, 16)
                .inputItems(GTOItems.SUPRACHRONAL_MAINFRAME_COMPLEX, 4)
                .inputItems(Items.REPEATING_COMMAND_BLOCK, 4)
                .inputFluids(GTOMaterials.SpaceTime, 6_553_600)
                .inputFluids(GTOMaterials.TranscendentMetal, 6_553_600)
                .inputFluids(GTOMaterials.WhiteDwarfMatter, 65_536_000)
                .inputFluids(GTOMaterials.BlackDwarfMatter, 65_536_000)
                .outputItems(hatch.asStack())
                .tier(tier).EUt(GTValues.VA[tier]).duration(5120),
                BaseNodes.SuprachronalCircuits));
    }

    private static Item parallelHatch(int tier) {
        ResourceLocation id = GTCEu.id(GTValues.VN[tier].toLowerCase(Locale.ROOT) + "_parallel_hatch");
        Item item = ForgeRegistries.ITEMS.getValue(id);
        if (item == null || item == Items.AIR) {
            throw new IllegalStateException("Missing dev33 parallel hatch: " + id);
        }
        return item;
    }
}
