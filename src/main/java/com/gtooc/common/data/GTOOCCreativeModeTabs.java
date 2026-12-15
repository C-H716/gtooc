package com.gtooc.common.data;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gtooc.GtoocMod;
import com.gtooc.common.item.AdaptiveHatchLinkItem;
import com.gtooc.common.item.AstralArrayItem;
import com.gtooc.common.item.pattern.PatternBufferCutItem;
import com.gtooc.common.item.pattern.PatternGeneratorItem;
import com.gtooc.common.machine.multiblock.space.SpaceElevatorMachines;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class GTOOCCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GtoocMod.MOD_ID);
    private static final ResourceLocation MAIN_ID = GtoocMod.id("main");
    public static final RegistryObject<CreativeModeTab> MAIN = TABS.register("main", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.gtooc.main"))
            .icon(() -> new ItemStack(AdaptiveHatchLinkItem.LINK_FLASH.get()))
            .displayItems(GTOOCCreativeModeTabs::addItems)
            .build());

    private GTOOCCreativeModeTabs() {}

    public static void register(IEventBus bus) {
        TABS.register(bus);
    }

    private static void addItems(CreativeModeTab.ItemDisplayParameters parameters, CreativeModeTab.Output output) {
        List<CreativeTabSections.Section> sections = List.of(
                new CreativeTabSections.Section(
                        Component.translatable("itemGroup.gtooc.section.machines"),
                        CreativeTabSections.collectItems(sectionOutput -> {
                            MachineDefinition flotation = GTOOCMachines.mineralLiberationFlotationDefinition();
                            if (flotation != null) {
                                sectionOutput.accept(flotation.asStack());
                            }
                            MachineDefinition refinery = GTOOCMachines.lanthanideRefiningHubDefinition();
                            if (refinery != null) {
                                sectionOutput.accept(refinery.asStack());
                            }
                            SpaceElevatorMachines.addModulesToCreativeTab(sectionOutput);
                            MachineDefinition astrograph = GTOOCMachines.arcanicAstrographDefinition();
                            if (astrograph != null) {
                                sectionOutput.accept(astrograph.asStack());
                            }
                            MachineDefinition waterGenerator = GTOOCMachines.ultrapureWaterGeneratorDefinition();
                            if (waterGenerator != null) {
                                sectionOutput.accept(waterGenerator.asStack());
                            }
                            MachineDefinition lightningSpire = GTOOCMachines.lightningSpireDefinition();
                            if (lightningSpire != null) {
                                sectionOutput.accept(lightningSpire.asStack());
                            }
                            MachineDefinition laboratory = GTOOCMachines.biologicalSimulationLaboratoryDefinition();
                            if (laboratory != null) {
                                sectionOutput.accept(laboratory.asStack());
                            }
                            MachineDefinition eyeOfWood = GTOOCMachines.eyeOfWoodDefinition();
                            if (eyeOfWood != null) {
                                sectionOutput.accept(eyeOfWood.asStack());
                            }
                            MachineDefinition cleanroom = GTOOCMachines.matrixCleanroomDefinition();
                            if (cleanroom != null) {
                                sectionOutput.accept(cleanroom.asStack());
                            }
                        })),
                new CreativeTabSections.Section(
                        Component.translatable("itemGroup.gtooc.section.blocks"),
                        CreativeTabSections.collectItems(sectionOutput -> {
                            sectionOutput.accept(GTOOCBlocks.teslaBase());
                            sectionOutput.accept(GTOOCBlocks.teslaToroid());
                            sectionOutput.accept(GTOOCBlocks.teslaSecondary());
                            sectionOutput.accept(GTOOCBlocks.teslaPrimary());
                        })),
                new CreativeTabSections.Section(
                        Component.translatable("itemGroup.gtooc.section.hatches"),
                        CreativeTabSections.collectItems(sectionOutput -> {
                            MachineDefinition terminal = GTOOCMachines.terminalDefinition();
                            if (terminal != null) {
                                sectionOutput.accept(terminal.asStack());
                                for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
                                    sectionOutput.accept(kind.definition().asStack());
                                }
                                sectionOutput.accept(GTOOCMachines.adaptiveMaintenanceHatchDefinition().asStack());
                            }
                            MachineDefinition circuitEncoder = GTOOCMachines.circuitEncoderDefinition();
                            if (circuitEncoder != null) {
                                sectionOutput.accept(circuitEncoder.asStack());
                            }
                            MachineDefinition superParallel = GTOOCMachines.superParallelHatchDefinition();
                            if (superParallel != null) {
                                sectionOutput.accept(superParallel.asStack());
                            }
                            MachineDefinition wirelessInput = GTOOCMachines.wirelessEnergyInputTerminal();
                            if (wirelessInput != null) {
                                sectionOutput.accept(wirelessInput.asStack());
                                sectionOutput.accept(GTOOCMachines.wirelessEnergyOutputTerminal().asStack());
                            }
                            SpaceElevatorMachines.addHatchesToCreativeTab(sectionOutput);
                        })),
                new CreativeTabSections.Section(
                        Component.translatable("itemGroup.gtooc.section.items"),
                        CreativeTabSections.collectItems(sectionOutput -> {
                            sectionOutput.accept(AstralArrayItem.ORDINARY.get());
                            sectionOutput.accept(AstralArrayItem.COMPRESSED.get());
                            sectionOutput.accept(PatternGeneratorItem.ITEM.get());
                            sectionOutput.accept(PatternBufferCutItem.ITEM.get());
                            sectionOutput.accept(GTOOCCovers.VACUUM_COVER.get());
                            sectionOutput.accept(AdaptiveHatchLinkItem.LINK_FLASH.get());
                        })));
        CreativeTabSections.registerAndAdd(MAIN_ID, output, sections);
    }
}
