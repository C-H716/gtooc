package com.gtooc.data.recipe;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.recipe.GTRecipeBuilder;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gtocore.common.data.GTOMachines;
import com.gtooc.common.data.GTOOCCovers;

public final class VacuumCoverRecipes {
    private VacuumCoverRecipes() {}

    public static void register() {
        GTOOCRecipeTypes.save(new GTRecipeBuilder(GTOOCCovers.VACUUM_COVER_ID, GTRecipeTypes.ASSEMBLER_RECIPES)
                .EUt(GTValues.VA[GTValues.HV]).tier(GTValues.HV).duration(200)
                .inputItems(GTOMachines.STEAM_VACUUM_PUMP.right())
                .inputItems(GTItems.ELECTRIC_PUMP_HV)
                .inputItems(TagPrefix.pipeLargeFluid, GTMaterials.Steel, 4)
                .inputItems(TagPrefix.plate, GTMaterials.Iron, 4)
                .inputFluids(GTMaterials.SolderingAlloy, 144)
                .outputItems(GTOOCCovers.VACUUM_COVER.get()));
    }
}
