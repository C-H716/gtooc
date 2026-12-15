package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.data.recipe.CustomTags;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCMachines;
import com.gtooc.common.machine.multiblock.EyeOfWoodMachine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.Nullable;

public final class EyeOfWoodRecipes {
    private static GTRecipeType type;
    private static ResourceLocation cycleId;

    private EyeOfWoodRecipes() {}

    static void registerType() {
        type = GTOOCRecipeTypes.register(GtoocMod.id("eye_of_wood_cycle"), 0, 0, 0, 0)
                .setXEIVisible(false);
    }

    public static GTRecipeType type() {
        return type;
    }

    @Nullable
    public static GTRecipeDefinition cycle() {
        return cycleId == null ? null : type.recipes.get(cycleId);
    }

    public static void register() {
        cycleId = GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("eye_of_wood"), type)
                .duration(EyeOfWoodMachine.CYCLE_TICKS)).id;
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GtoocMod.id("equipment/eye_of_wood"), GTRecipeTypes.ASSEMBLER_RECIPES)
                .inputItems(Items.BRICKS, 4)
                .inputItems(ItemTags.PLANKS, 4)
                .inputItems(Items.ENCHANTED_GOLDEN_APPLE)
                .inputItems(GTItems.EMITTER_LV, 64)
                .inputItems(GTItems.FIELD_GENERATOR_LV, 64)
                .inputItems(CustomTags.LV_CIRCUITS, 64)
                .circuitMeta(17)
                .outputItems(GTOOCMachines.eyeOfWoodDefinition())
                .tier(GTValues.LV).EUt(GTValues.VA[GTValues.LV]).duration(2_280));
    }
}
