package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.Structure;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.client.renderer.machine.OverlayTieredActiveMachineRenderer;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.machines.MultiBlockD;
import com.gtocore.common.data.machines.MultiBlockH;
import com.gtolib.\u3164\u08ea\u08ee\u08f1;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.AdaptiveHatchKind;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;
import java.util.function.Function;

public final class SpaceElevatorMachines {
    static final PartAbility THREAD_MODIFIER =
            new PartAbility("gtooc_thread_modifier", "block.gtooc.thread_modifier_hatch");
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    static final RegistryObject<Item> ASTRAL_ARRAY = ITEMS.register("astral_array", () -> new Item(new Item.Properties()));
    private static final ResourceLocation HATCH_MODEL = GtoocMod.id("block/machine/part/thread_modifier_hatch");
    private static final ResourceLocation CASING = new ResourceLocation("gtocore", "block/casings/space_elevator_mechanical_casing");

    private static MachineDefinition threadModifier;
    private static List<MultiblockMachineDefinition> modules = List.of();

    private SpaceElevatorMachines() {}

    public static void registerItems(IEventBus bus) {
        ITEMS.register(bus);
    }

    public static void register(GTRegistrate registrate) {
        threadModifier = registrate.machine("thread_modifier_hatch", ThreadModifierPartMachine::new)
                .langValue("Thread Modifier Hatch")
                .rotationState(RotationState.ALL)
                .tier(GTValues.ULV)
                .canMultiShared(false)
                .abilities(THREAD_MODIFIER, AdaptiveHatchKind.THREAD.ability())
                .renderer(() -> new OverlayTieredActiveMachineRenderer(GTValues.ULV, HATCH_MODEL, HATCH_MODEL))
                .tooltipBuilder((stack, lines) -> lines.add(Component.translatable("tooltip.gtooc.thread_modifier_hatch")))
                .register();

        modules = List.of(
                registerModule(registrate, "astral_convergence_nexus", "Space Elevator Assembly Module",
                        MultiBlockD.ASSEMBLER_MODULE, SpaceElevatorStructures::pattern, false, false),
                registerModule(registrate, "nebula_reaper", "Space Elevator Resource Collection Module",
                        MultiBlockD.RESOURCE_COLLECTION_MODULE, SpaceElevatorStructures::pattern, false, true),
                registerModule(registrate, "giant_nebula_reaper", "Mega Space Elevator Resource Collection Module",
                        MultiBlockH.MEGA_RESOURCE_MINING, SpaceElevatorStructures::megaReaperPattern, true, true),
                registerModule(registrate, "giant_astral_convergence_nexus", "Mega Space Elevator Assembly Module",
                        MultiBlockH.MEGA_ASSEMBLER, SpaceElevatorStructures::megaAstralConvergenceNexusPattern, true, false));
    }

    private static MultiblockMachineDefinition registerModule(
            GTRegistrate registrate, String id, String name, MultiblockMachineDefinition original,
            Function<MultiblockMachineDefinition, Structure> structure, boolean giant, boolean reaper) {
        var builder = registrate.multiblock(id, holder -> new SpaceElevatorModule(holder, reaper))
                .definition(\u3164\u08ea\u08ee\u08f1::\u3164\u08f5\u08e5\u08e6)
                .langValue(name)
                .nonYAxisRotation()
                .recipeTypes(original.getRecipeTypes())
                .appearanceBlock(GTOBlocks.SPACE_ELEVATOR_MECHANICAL_CASING::get)
                .workableCasingRenderer(CASING, new ResourceLocation("gtceu", giant
                        ? "block/multiblock/gcym/large_chemical_bath" : "block/multiblock/gcym/large_assembler"))
                .structure(structure)
                .additionalDisplay((controller, lines) -> {
                    if (controller instanceof SpaceElevatorModule module) module.addElevatorReadouts(lines);
                })
                .tips(Component.translatable("tooltip.gtooc." + id),
                        Component.translatable("tooltip.gtooc.elevator_module.threads_hint"));
        original.getMountedOn().forEach(builder::mountedOn);
        return builder.register();
    }

    public static void addToCreativeTab(CreativeModeTab.Output output) {
        modules.forEach(module -> output.accept(module.asStack()));
        output.accept(threadModifier.asStack());
        output.accept(ASTRAL_ARRAY.get());
    }

    public static void verifyRegistration() {
        if (modules.size() != 4 || threadModifier == null || !ASTRAL_ARRAY.isPresent()) {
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
