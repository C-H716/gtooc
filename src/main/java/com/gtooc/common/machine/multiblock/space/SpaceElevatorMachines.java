package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.client.renderer.machine.OverlayTieredActiveMachineRenderer;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtocore.common.data.machines.MultiBlockH;
import com.gtolib.\u3164\u08ea\u08ed\u08f0;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;

import java.util.List;
import java.util.function.Function;

public final class SpaceElevatorMachines {
    public static final PartAbility THREAD_MODIFIER =
            new PartAbility("gtooc_thread_modifier", "block.gtooc.thread_modifier_hatch");
    private static final ResourceLocation HATCH_MODEL = GtoocMod.id("block/machine/part/thread_modifier_hatch");
    private static final ResourceLocation CASING = ResourceLocation.fromNamespaceAndPath("gtocore", "block/casings/space_elevator_mechanical_casing");

    private static MachineDefinition threadModifier;
    private static List<MultiblockMachineDefinition> modules = List.of();

    private SpaceElevatorMachines() {}

    public static void register(GTRegistrate registrate) {
        threadModifier = registrate.machine("thread_modifier_hatch", ThreadModifierPartMachine::new)
                .langValue("Thread Modifier Hatch")
                .rotationState(RotationState.ALL)
                .tier(GTValues.ULV)
                .canMultiShared(false)
                .abilities(THREAD_MODIFIER, AdaptiveHatchKind.THREAD.ability())
                .renderer(() -> new OverlayTieredActiveMachineRenderer(GTValues.ULV, HATCH_MODEL, HATCH_MODEL))
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.requirement(Component.translatable("tooltip.gtooc.thread_modifier_hatch.slot")));
                    lines.add(Tips.requirement(Component.translatable("tooltip.gtooc.thread_modifier_hatch.limit")));
                    lines.add(Tips.bonus(Component.translatable("tooltip.gtooc.thread_modifier_hatch.bonus")));
                })
                .register();

        modules = List.of(
                registerModule(registrate, "astral_foundry_nexus", "Astral Foundry Nexus",
                        MultiBlockD.ASSEMBLER_MODULE, SpaceElevatorStructures::pattern, false, false, 8),
                registerModule(registrate, "stellar_prospecting_nexus", "Stellar Domain Prospecting Nexus",
                        MultiBlockD.RESOURCE_COLLECTION_MODULE, SpaceElevatorStructures::pattern, false, true, 32),
                registerModule(registrate, "mega_stellar_prospecting_nexus", "Mega Stellar Domain Prospecting Nexus",
                        MultiBlockH.MEGA_RESOURCE_MINING, SpaceElevatorStructures::megaReaperPattern, true, true, 128),
                registerModule(registrate, "mega_astral_foundry_nexus", "Mega Astral Foundry Nexus",
                        MultiBlockH.MEGA_ASSEMBLER, SpaceElevatorStructures::megaAstralConvergenceNexusPattern,
                        true, false, 16));
    }

    private static MultiblockMachineDefinition registerModule(
            GTRegistrate registrate, String id, String name, MultiblockMachineDefinition original,
            Function<MultiblockMachineDefinition, StructureDefinition> structure, boolean giant, boolean reaper,
            int baseThreads) {
        var builder = registrate.multiblock(id, holder -> new SpaceElevatorModule(holder, reaper, baseThreads))
                .definition(\u3164\u08ea\u08ed\u08f0::\u3164\u08f6\u08fd\u08f0)
                .langValue(name)
                .nonYAxisRotation()
                .recipeTypes(original.getRecipeTypes())
                .appearanceBlock(GTOBlocks.SPACE_ELEVATOR_MECHANICAL_CASING::get)
                .workableCasingRenderer(CASING, ResourceLocation.fromNamespaceAndPath("gtceu", giant
                        ? "block/multiblock/gcym/large_chemical_bath" : "block/multiblock/gcym/large_assembler"))
                .structure(structure)
                .additionalDisplay((controller, lines) -> {
                    if (controller instanceof SpaceElevatorModule module) module.addElevatorReadouts(lines);
                })
                .tips(
                        Tips.summary(Component.translatable("tooltip.gtooc." + id)),
                        Tips.heading(Component.translatable("tooltip.gtooc.elevator_module.operation_heading")),
                        Tips.requirement(Component.translatable("tooltip.gtooc.elevator_module.connection")),
                        !giant ? Tips.requirement(Component.translatable("tooltip.gtooc.elevator_module.standard_power"))
                                : Tips.detail(Component.translatable("tooltip.gtooc.elevator_module.mega_power")),
                        Tips.stat(Component.translatable("tooltip.gtooc.elevator_module.parallel", giant ? 12 : 8)),
                        Tips.bonus(Component.translatable("tooltip.gtooc.elevator_module.threads_hint", baseThreads)),
                        Tips.detail(Component.translatable("tooltip.gtooc.elevator_module." +
                                (giant ? "mega_" : "standard_") + (reaper ? "reaper" : "assembler"))),
                        reaper ? Tips.detail(Component.translatable("tooltip.gtooc.elevator_module.reaper_budget"))
                                : Tips.detail(Component.translatable("tooltip.gtooc.elevator_module.assembler_recipe")));
        original.getMountedOn().forEach(builder::mountedOn);
        return builder.register();
    }

    public static void addModulesToCreativeTab(CreativeModeTab.Output output) {
        modules.forEach(module -> output.accept(module.asStack()));
    }

    public static void addHatchesToCreativeTab(CreativeModeTab.Output output) {
        output.accept(threadModifier.asStack());
    }

    public static void verifyRegistration() {
        if (modules.size() != 4 || threadModifier == null) {
            throw new IllegalStateException("Space elevator modules and their thread components were not registered");
        }
        if (!AdaptiveHatchKind.THREAD.ability().isApplicable(threadModifier.get())) {
            throw new IllegalStateException("Thread modifier hatch failed to register the native thread ability");
        }
        for (var module : modules) {
            if (module.getMountedOn().stream().noneMatch(protocol -> protocol.accepts(module))) {
                throw new IllegalStateException("Space elevator module has no mounting protocol: " + module.getId());
            }
        }
        GtoocMod.LOGGER.info("Registered four space elevator modules and their thread components");
    }
}
