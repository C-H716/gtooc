package com.gtooc.common.data;

import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gtooc.GtoocMod;
import com.gtooc.common.item.AdaptiveHatchLinkItem;
import com.gtooc.common.item.AstralArrayItem;
import com.gtooc.common.item.pattern.PatternBufferCutItem;
import com.gtooc.common.machine.multiblock.space.SpaceElevatorMachines;
import com.gtooc.common.item.pattern.PatternGeneratorItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public final class GTOOCCreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, GtoocMod.MOD_ID);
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
        MachineDefinition terminal = GTOOCMachines.terminalDefinition();
        if (terminal != null) {
            output.accept(terminal.asStack());
            for (AdaptiveHatchKind kind : AdaptiveHatchKind.values()) {
                output.accept(kind.definition().asStack());
            }
            output.accept(GTOOCMachines.adaptiveMaintenanceHatchDefinition().asStack());
        }
        output.accept(AdaptiveHatchLinkItem.LINK_FLASH.get());
        MachineDefinition circuitEncoder = GTOOCMachines.circuitEncoderDefinition();
        if (circuitEncoder != null) {
            output.accept(circuitEncoder.asStack());
        }
        MachineDefinition flotation = GTOOCMachines.mineralLiberationFlotationDefinition();
        if (flotation != null) {
            output.accept(flotation.asStack());
        }
        MachineDefinition refinery = GTOOCMachines.lanthanideRefiningHubDefinition();
        if (refinery != null) {
            output.accept(refinery.asStack());
        }
        SpaceElevatorMachines.addToCreativeTab(output);
        output.accept(AstralArrayItem.ORDINARY.get());
        MachineDefinition astrograph = GTOOCMachines.arcanicAstrographDefinition();
        if (astrograph != null) {
            output.accept(astrograph.asStack());
        }
        output.accept(AstralArrayItem.COMPRESSED.get());
        output.accept(PatternGeneratorItem.ITEM.get());
        output.accept(PatternBufferCutItem.ITEM.get());
    }
}
