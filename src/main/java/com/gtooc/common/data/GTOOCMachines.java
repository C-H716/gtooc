package com.gtooc.common.data;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.data.RotationState;
import com.gregtechceu.gtceu.api.gui.GuiTextures;
import com.gregtechceu.gtceu.api.gui.editor.EditableMachineUI;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.client.renderer.machine.MachineRenderer;
import com.gregtechceu.gtceu.client.renderer.machine.OverlayTieredMachineRenderer;
import com.gregtechceu.gtceu.client.renderer.machine.WorkableTieredHullMachineRenderer;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gtocore.common.data.GTOMachines;
import com.gtooc.GtoocMod;
import com.gtooc.client.renderer.machine.AdaptiveHatchRenderer;
import com.gtooc.client.renderer.machine.CircuitEncoderHatchRenderer;
import com.gtooc.client.renderer.machine.WirelessEnergyTerminalRenderer;
import com.gtooc.common.item.AdaptiveHatchLinkItem;
import com.gtooc.common.item.AstralArrayItem;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import com.gtooc.common.machine.multiblock.BiologicalSimulationLaboratory;
import com.gtooc.common.machine.multiblock.EyeOfWoodMachine;
import com.gtooc.common.machine.multiblock.LanthanideRefiningHub;
import com.gtooc.common.machine.multiblock.LightningSpireMachine;
import com.gtooc.common.machine.multiblock.MatrixCleanroomMachine;
import com.gtooc.common.machine.multiblock.MineralLiberationFlotationMachine;
import com.gtooc.common.machine.multiblock.UltrapureWaterGeneratorMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveAccelerationHatchMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveHatchTerminalMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveIntegralFrameworkMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveMaintenanceHatchMachine;
import com.gtooc.common.machine.multiblock.part.AdaptiveParallelHatchMachine;
import com.gtooc.common.machine.multiblock.part.CircuitEncoderHatchMachine;
import com.gtooc.common.machine.multiblock.part.WirelessEnergyTerminalMachine;
import com.gtooc.common.machine.multiblock.part.SuperParallelHatchMachine;
import com.gtooc.common.machine.multiblock.space.SpaceElevatorMachines;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import com.gtooc.data.recipe.BiologicalSimulationRecipes;
import com.gtooc.data.recipe.EyeOfWoodRecipes;
import com.gtooc.data.recipe.LanthanideRefiningRecipes;
import com.gtooc.data.recipe.MineralLiberationFlotationRecipes;
import com.lowdragmc.lowdraglib.gui.widget.ComponentPanelWidget;
import com.lowdragmc.lowdraglib.gui.widget.WidgetGroup;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;

import java.util.function.Function;

public final class GTOOCMachines {
    private static final GTRegistrate REGISTRATE = GTRegistrate.create(GtoocMod.MOD_ID);
    private static MachineDefinition terminal;
    private static MachineDefinition adaptiveIntegralFramework;
    private static MachineDefinition adaptiveMaintenanceHatch;
    private static MachineDefinition circuitEncoder;
    private static MachineDefinition wirelessEnergyInputTerminal;
    private static MachineDefinition wirelessEnergyOutputTerminal;
    private static MachineDefinition superParallelHatch;
    private static MultiblockMachineDefinition mineralLiberationFlotation;
    private static MultiblockMachineDefinition lanthanideRefiningHub;
    private static MultiblockMachineDefinition arcanicAstrograph;
    private static MultiblockMachineDefinition ultrapureWaterGenerator;
    private static MultiblockMachineDefinition lightningSpire;
    private static MultiblockMachineDefinition matrixCleanroom;
    private static MultiblockMachineDefinition biologicalSimulationLaboratory;
    private static MultiblockMachineDefinition eyeOfWood;

    private GTOOCMachines() {}

    public static void registerEventListeners(IEventBus bus) {
        REGISTRATE.registerEventListeners(bus);
        AdaptiveHatchLinkItem.ITEMS.register(bus);
        AstralArrayItem.register(bus);
    }

    public static synchronized void register() {
        if (terminal != null) return;
        terminal = REGISTRATE.machine("adaptive_hatch_terminal", AdaptiveHatchTerminalMachine::new)
                .langValue("Adaptive Hatch Terminal")
                .tier(GTValues.IV)
                .rotationState(RotationState.ALL)
                .renderer(() -> new WorkableTieredHullMachineRenderer(GTValues.MAX,
                        hatchFront("gtmthings", "wireless_energy_monitor")))
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.summary(Component.translatable("tooltip.gtooc.adaptive_hatch.terminal_summary")));
                    lines.add(Tips.requirement(Component.translatable("tooltip.gtooc.adaptive_hatch.terminal")));
                    lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.adaptive_hatch.terminal_link",
                            AdaptiveHatchLinkItem.LINK_FLASH.get().getDescription())));
                })
                .register();
        register(AdaptiveHatchKind.PARALLEL, AdaptiveParallelHatchMachine::new);
        register(AdaptiveHatchKind.OVERCLOCK, nativeFactory(GTOMachines.OVERCLOCK_HATCH));
        register(AdaptiveHatchKind.THREAD, nativeFactory(GTOMachines.THREAD_HATCH));
        register(AdaptiveHatchKind.ACCELERATE, AdaptiveAccelerationHatchMachine::new);
        adaptiveIntegralFramework = REGISTRATE.machine(
                        AdaptiveHatchKind.INTEGRAL_FRAMEWORK.id(), holder -> {
                            AdaptiveIntegralFrameworkMachine machine = new AdaptiveIntegralFrameworkMachine(holder);
                            new AdaptiveHatchLink(machine, AdaptiveHatchKind.INTEGRAL_FRAMEWORK);
                            return machine;
                        })
                .langValue(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.displayName())
                .rotationState(RotationState.ALL)
                .tier(GTValues.MAX)
                .canMultiShared(false)
                .editableUI(new EditableMachineUI(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.id(),
                        GtoocMod.id(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.id()),
                        () -> new WidgetGroup(0, 0, 176, 25), GTOOCMachines::attachLinkPanel))
                .renderer(() -> new MachineRenderer(AdaptiveHatchKind.INTEGRAL_FRAMEWORK.front()))
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.adaptive_hatch.link",
                            AdaptiveHatchLinkItem.LINK_FLASH.get().getDescription())));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_hatch.link_equipped",
                            AdaptiveHatchLinkItem.LINK_FLASH.get().getDescription())));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_hatch.integral_framework")));
                    lines.add(Tips.requirement(Component.translatable(
                            "tooltip.gtooc.adaptive_hatch.integral_framework_template")));
                })
                .register();
        AdaptiveHatchKind.INTEGRAL_FRAMEWORK.setDefinition(adaptiveIntegralFramework);
        adaptiveMaintenanceHatch = REGISTRATE.machine("adaptive_maintenance_hatch", AdaptiveMaintenanceHatchMachine::new)
                .langValue("Adaptive Maintenance Hatch")
                .rotationState(RotationState.ALL)
                .tier(GTValues.MAX)
                .canMultiShared(false)
                .abilities(PartAbility.MAINTENANCE)
                .renderer(() -> new OverlayTieredMachineRenderer(GTValues.MAX,
                        GtoocMod.id("block/machine/part/adaptive_maintenance_hatch")))
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.summary(Component.translatable("tooltip.gtooc.adaptive_maintenance_hatch.intro")));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_maintenance_hatch.cleanroom")));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_maintenance_hatch.gravity")));
                })
                .register();
        circuitEncoder = REGISTRATE.machine("circuit_encoder_hatch", CircuitEncoderHatchMachine::new)
                .langValue("Circuit Encoder Hatch")
                .rotationState(RotationState.ALL)
                .tier(GTValues.ULV)
                .abilities(PartAbility.IMPORT_ITEMS)
                .renderer(CircuitEncoderHatchRenderer::new)
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.summary(Component.translatable("tooltip.gtooc.circuit_encoder_hatch.intro")));
                    lines.add(Tips.control(Component.translatable("tooltip.gtooc.circuit_encoder_hatch.mechanism")));
                    lines.add(Tips.detail(Component.translatable("tooltip.gtooc.circuit_encoder_hatch.limit")));
                })
                .register();
        superParallelHatch = REGISTRATE.machine(SuperParallelHatchMachine.ID, SuperParallelHatchMachine::new)
                .langValue("Super Parallel Hatch")
                .rotationState(RotationState.ALL)
                .tier(GTValues.MAX)
                .canMultiShared(true)
                .abilities(PartAbility.PARALLEL_HATCH)
                .workableCasingRenderer(ResourceLocation.fromNamespaceAndPath("gtocore", "block/casings/create_casing"),
                        GTCEu.id("block/machines/parallel_hatch_mk10"), false)
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.summary(Component.translatable("tooltip.gtooc.super_parallel_hatch.intro")));
                    lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.super_parallel_hatch.control")));
                    lines.add(Tips.stat(Component.translatable("tooltip.gtooc.super_parallel_hatch.range",
                            SuperParallelHatchMachine.MIN_PARALLEL, SuperParallelHatchMachine.MAX_PARALLEL)));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.super_parallel_hatch.shared")));
                    lines.add(Tips.detail(Component.translatable("tooltip.gtooc.super_parallel_hatch.guide")));
                })
                .register();
        wirelessEnergyInputTerminal = registerWirelessEnergyTerminal("input", IO.IN,
                PartAbility.INPUT_ENERGY, PartAbility.INPUT_LASER);
        wirelessEnergyOutputTerminal = registerWirelessEnergyTerminal("output", IO.OUT,
                PartAbility.OUTPUT_ENERGY, PartAbility.OUTPUT_LASER);
        SpaceElevatorMachines.register(REGISTRATE);
        mineralLiberationFlotation = MineralLiberationFlotationMachine.register(REGISTRATE);
        lanthanideRefiningHub = LanthanideRefiningHub.register(REGISTRATE);
        arcanicAstrograph = ArcanicAstrographMachine.register(REGISTRATE);
        ultrapureWaterGenerator = UltrapureWaterGeneratorMachine.register(REGISTRATE);
        GTOOCBlocks.register(REGISTRATE);
        lightningSpire = LightningSpireMachine.register(REGISTRATE);
        biologicalSimulationLaboratory = BiologicalSimulationLaboratory.register(REGISTRATE);
        eyeOfWood = EyeOfWoodMachine.register(REGISTRATE);
        matrixCleanroom = MatrixCleanroomMachine.register(REGISTRATE);
    }

    public static MultiblockMachineDefinition ultrapureWaterGeneratorDefinition() {
        return ultrapureWaterGenerator;
    }

    public static MultiblockMachineDefinition lightningSpireDefinition() {
        return lightningSpire;
    }

    public static MultiblockMachineDefinition matrixCleanroomDefinition() {
        return matrixCleanroom;
    }

    public static MultiblockMachineDefinition biologicalSimulationLaboratoryDefinition() {
        return biologicalSimulationLaboratory;
    }

    public static MultiblockMachineDefinition eyeOfWoodDefinition() {
        return eyeOfWood;
    }

    public static MachineDefinition wirelessEnergyInputTerminal() {
        return wirelessEnergyInputTerminal;
    }

    public static MachineDefinition wirelessEnergyOutputTerminal() {
        return wirelessEnergyOutputTerminal;
    }

    private static MachineDefinition registerWirelessEnergyTerminal(String direction, IO io,
                                                                     PartAbility energy, PartAbility laser) {
        return REGISTRATE.machine("wireless_energy_network_" + direction + "_terminal",
                        holder -> new WirelessEnergyTerminalMachine(holder, io))
                .langValue(io == IO.IN ? "Wireless Energy Network Input Terminal" : "Wireless Energy Network Output Terminal")
                .rotationState(RotationState.ALL)
                .tier(GTValues.MAX)
                .canMultiShared(false)
                .abilities(energy, laser)
                .renderer(WirelessEnergyTerminalRenderer::new)
                .tooltipBuilder((stack, lines) -> {
                    String prefix = "tooltip.gtooc.wireless_energy_terminal.";
                    var dataStick = GTItems.TOOL_DATA_STICK.asStack().getHoverName();
                    lines.add(Tips.summary(Component.translatable(prefix + direction)));
                    lines.add(Tips.feature(Component.translatable(prefix + direction + "_abilities")));
                    lines.add(Tips.stat(Component.translatable(prefix + "power",
                            FormattingUtil.formatNumbers(WirelessEnergyTerminalMachine.POWER))));
                    lines.add(Tips.control(Component.translatable(prefix + "placement")));
                    lines.add(Tips.rightClick(Component.translatable(prefix + "bind", dataStick)));
                    lines.add(Tips.control(Component.translatable(prefix + "unbind", dataStick)));
                    lines.add(Tips.detail(Component.translatable(prefix + "guide")));
                })
                .register();
    }

    private static Function<MetaMachineBlockEntity, MultiblockPartMachine> nativeFactory(
            MachineDefinition[] definitions) {
        // 原生部件类型用于跨配方控制器的扫描。使用最高等级的工厂以覆盖终端的完整模板范围。
        MachineDefinition definition = definitions[GTValues.MAX];
        return holder -> (MultiblockPartMachine) definition.createMetaMachine(holder);
    }

    private static void register(AdaptiveHatchKind kind,
                                 Function<MetaMachineBlockEntity, MultiblockPartMachine> factory) {
        kind.setAbility(kind.resolveAbility());
        kind.setDefinition(REGISTRATE.machine(kind.id(), holder -> {
                    MultiblockPartMachine machine = factory.apply(holder);
                    new AdaptiveHatchLink(machine, kind);
                    return machine;
                })
                .langValue(kind.displayName())
                .rotationState(RotationState.ALL)
                .tier(GTValues.MAX)
                .canMultiShared(false)
                .abilities(kind.ability())
                .editableUI(new EditableMachineUI(kind.id(), GtoocMod.id(kind.id()),
                        () -> new WidgetGroup(0, 0, 176, 25), GTOOCMachines::attachLinkPanel))
                .renderer(() -> new AdaptiveHatchRenderer(kind.front()))
                .tooltipBuilder((stack, lines) -> {
                    lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.adaptive_hatch.link",
                            AdaptiveHatchLinkItem.LINK_FLASH.get().getDescription())));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_hatch.link_equipped",
                            AdaptiveHatchLinkItem.LINK_FLASH.get().getDescription())));
                    lines.add(Tips.feature(Component.translatable("tooltip.gtooc.adaptive_hatch." + kind.kindName())));
                })
                .register());
    }

    private static ResourceLocation hatchFront(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "block/machines/" + path);
    }

    private static void attachLinkPanel(WidgetGroup group, MetaMachine machine) {
        group.setBackground(GuiTextures.BACKGROUND);
        AdaptiveHatchLink link = AdaptiveHatchLink.find(machine);
        if (link != null) {
            group.addWidget(new ComponentPanelWidget(6, 8, lines -> lines.add(link.status())));
        }
    }

    public static MachineDefinition terminalDefinition() {
        return terminal;
    }

    public static MachineDefinition adaptiveIntegralFrameworkDefinition() {
        return adaptiveIntegralFramework;
    }

    public static Block adaptiveIntegralFrameworkBlock() {
        return adaptiveIntegralFramework == null ? null : adaptiveIntegralFramework.get();
    }

    public static MachineDefinition adaptiveMaintenanceHatchDefinition() {
        return adaptiveMaintenanceHatch;
    }

    public static MachineDefinition circuitEncoderDefinition() {
        return circuitEncoder;
    }

    public static MachineDefinition superParallelHatchDefinition() {
        return superParallelHatch;
    }

    public static MultiblockMachineDefinition mineralLiberationFlotationDefinition() {
        return mineralLiberationFlotation;
    }

    public static MultiblockMachineDefinition lanthanideRefiningHubDefinition() {
        return lanthanideRefiningHub;
    }

    public static MultiblockMachineDefinition arcanicAstrographDefinition() {
        return arcanicAstrograph;
    }

    public static void verifyRegistration() {
        if (adaptiveMaintenanceHatch == null || !PartAbility.MAINTENANCE.isApplicable(adaptiveMaintenanceHatch.get())) {
            throw new IllegalStateException("Adaptive maintenance hatch failed to register its maintenance ability");
        }
        if (circuitEncoder == null || !PartAbility.IMPORT_ITEMS.isApplicable(circuitEncoder.get())) {
            throw new IllegalStateException("Circuit encoder hatch failed to register its item input ability");
        }
        if (superParallelHatch == null || !PartAbility.PARALLEL_HATCH.isApplicable(superParallelHatch.get())) {
            throw new IllegalStateException("Super parallel hatch failed to register its parallel hatch ability");
        }
        SpaceElevatorMachines.verifyRegistration();
        if (mineralLiberationFlotation == null || MineralLiberationFlotationRecipes.type() == null) {
            throw new IllegalStateException("Mineral Liberation-Flotation Complex failed to register");
        }
        if (lanthanideRefiningHub == null || LanthanideRefiningRecipes.type() == null) {
            throw new IllegalStateException("Lanthanide Co-Extraction Refining Hub failed to register");
        }
        if (biologicalSimulationLaboratory == null || BiologicalSimulationRecipes.type() == null) {
            throw new IllegalStateException("Biological Simulation Laboratory failed to register");
        }
        if (eyeOfWood == null || EyeOfWoodRecipes.type() == null) {
            throw new IllegalStateException("Eye of Wood failed to register");
        }
        if (arcanicAstrograph == null || !AstralArrayItem.ORDINARY.isPresent() || !AstralArrayItem.COMPRESSED.isPresent()) {
            throw new IllegalStateException("Arcanic Astrograph or its Astral Arrays failed to register");
        }
        if (terminal == null || !AdaptiveHatchLinkItem.LINK_FLASH.isPresent()) {
            throw new IllegalStateException("Adaptive hatch terminal or link flash was not registered");
        }
        for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
            if (kind.definition() == null) {
                throw new IllegalStateException("Adaptive hatch failed to register: " + kind.id());
            }
            if (kind != AdaptiveHatchKind.INTEGRAL_FRAMEWORK
                    && !kind.ability().isApplicable(kind.definition().get())) {
                throw new IllegalStateException("Adaptive hatch failed to register its ability: " + kind.id());
            }
        }
    }
}
