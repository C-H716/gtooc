package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiController;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.handler.IRecipeHandlerHolder;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.recipe.modifier.RecipeModifier;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.block.LampBlock;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gtooc.data.recipe.LanthanideRefiningRecipes;
import com.lowdragmc.lowdraglib.utils.BlockInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.zip.GZIPInputStream;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.gregtechceu.gtceu.api.pattern.Predicates.custom;

/** 结构与控制器行为改编自 GTL-Enhancedcore，来源及许可见 META-INF/NOTICE-GTOOC.txt。 */
public final class LanthanideRefiningHub {
    public static final String ID = "lanthanide_refining_hub";
    private static final int WIDTH = 57;
    private static final int HEIGHT = 45;
    private static final int DEPTH = 71;
    private static final String BLUEPRINT = "/data/gtooc/structures/" + ID + ".pattern.gz";
    private static final String TIP = "tooltip.gtooc." + ID + ".";

    private LanthanideRefiningHub() {}

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, WorkableElectricMultiblockMachine::new)
                .langValue("Lanthanide Co-Extraction Refining Hub")
                .tier(GTValues.LuV)
                .nonYAxisRotation()
                .appearanceBlock(GTBlocks.COMPUTER_CASING::get)
                .recipeType(LanthanideRefiningRecipes.type())
                .recipeModifiers(LanthanideRefiningHub::applyParallelHatch, RecipeModifier.OVERCLOCKING)
                .structure(LanthanideRefiningHub::structure)
                .sidedWorkableCasingRenderer("block/casings/hpca/computer_casing",
                        GTCEu.id("block/multiblock/gcym/large_extractor"))
                .tips(
                        Tips.summary(Component.translatable(TIP + "intro")),
                        Tips.heading(Component.translatable(TIP + "process_heading")),
                        Tips.stat(Component.translatable(TIP + "batch")),
                        Tips.detail(Component.translatable(TIP + "routes")),
                        Tips.heading(Component.translatable(TIP + "operation_heading")),
                        Tips.requirement(Component.translatable(TIP + "parallel")),
                        Tips.detail(Component.translatable(TIP + "hatches")))
                .register();
    }

    private static GTRecipe applyParallelHatch(IRecipeHandlerHolder holder, RecipeHandlerUnit unit, GTRecipe recipe) {
        if (holder instanceof IWorkableMultiController controller) {
            IParallelHatch hatch = controller.getParallelHatch();
            if (hatch != null) {
                return ParallelLogic.accurateParallel(holder, unit, recipe, hatch.getCurrentParallel());
            }
        }
        return recipe;
    }

    private static StructureDefinition structure(MultiblockMachineDefinition definition) {
        Block casing = GTBlocks.COMPUTER_CASING.get();
        var ports = blocks(casing)
                .or(abilities(PartAbility.INPUT_ENERGY).setMaxGlobalLimited(2).setPreviewCount(1))
                .or(abilities(PartAbility.MAINTENANCE).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.PARALLEL_HATCH).setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_FLUIDS).setPreviewCount(1));
        return StructureDefinition.root(readBlueprint())
                .constraints(StructureConstraints.create()
                        .where(' ', any())
                        .where('C', controller(definition))
                        .where('X', ports)
                        .where('A', blocks(casing))
                        .where('B', blocks(GTBlocks.CASING_INVAR_HEATPROOF.get()))
                        .where('D', blocks(GTBlocks.CASING_PTFE_INERT.get()))
                        .where('E', litLamp(DyeColor.ORANGE))
                        .where('F', blocks(GTBlocks.CASING_PALLADIUM_SUBSTATION.get()))
                        .where('G', blocks(GTBlocks.CASING_TUNGSTENSTEEL_ROBUST.get()))
                        .where('H', blocks(GTBlocks.CASING_TEMPERED_GLASS.get()))
                        .where('I', litLamp(DyeColor.WHITE)))
                .build();
    }

    private static StructureCellPredicate litLamp(DyeColor color) {
        LampBlock lamp = GTBlocks.LAMPS.get(color).get();
        var preview = lamp.defaultBlockState()
                .setValue(LampBlock.BLOOM, false)
                .setValue(LampBlock.INVERTED, true)
                .setValue(LampBlock.LIGHT, true)
                .setValue(LampBlock.POWERED, false);
        // 预览和材料候选保留蓝图灯态，成型判定只核对灯方块种类。
        return custom(state -> state.getBlockState().is(lamp), () -> {
            ItemStack stack = new ItemStack(lamp);
            stack.setTag(lamp.getTagFromState(preview));
            return new BlockInfo(preview, false, stack, null);
        }, () -> new Block[]{lamp});
    }

    private static StructureShape readBlueprint() {
        InputStream resource = LanthanideRefiningHub.class.getResourceAsStream(BLUEPRINT);
        if (resource == null) {
            throw new IllegalStateException("Missing multiblock blueprint " + BLUEPRINT);
        }
        var builder = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT);
        try (resource; var reader = new BufferedReader(
                new InputStreamReader(new GZIPInputStream(resource), StandardCharsets.US_ASCII))) {
            if (!(WIDTH + " " + HEIGHT + " " + DEPTH).equals(reader.readLine())) {
                throw new IOException("Invalid blueprint dimensions");
            }
            for (int z = 0; z < DEPTH; z++) {
                String[] rows = new String[HEIGHT];
                for (int y = 0; y < HEIGHT; y++) {
                    String row = reader.readLine();
                    if (row == null || row.length() != WIDTH) {
                        throw new IOException("Invalid blueprint row at " + z + ", " + y);
                    }
                    rows[y] = row;
                }
                builder.aisle(rows);
            }
            if (reader.readLine() != null) {
                throw new IOException("Unexpected extra blueprint rows");
            }
            return builder.build();
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load multiblock blueprint " + BLUEPRINT, e);
        }
    }
}
