package com.gtooc.client;

import com.gregtechceu.gtceu.client.util.TooltipHelper;
import com.gtooc.GtoocMod;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import com.gtooc.common.machine.multiblock.BiologicalSimulationLaboratory;
import com.gtooc.common.machine.multiblock.EyeOfWoodMachine;
import com.gtooc.common.machine.multiblock.LanthanideRefiningHub;
import com.gtooc.common.machine.multiblock.LightningSpireMachine;
import com.gtooc.common.machine.multiblock.MatrixCleanroomMachine;
import com.gtooc.common.machine.multiblock.MineralLiberationFlotationMachine;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.ForgeRegistries;

@Mod.EventBusSubscriber(modid = GtoocMod.MOD_ID, value = Dist.CLIENT)
public final class MachineStructureSourceTooltip {
    private MachineStructureSourceTooltip() {}

    @SubscribeEvent
    public static void addStructureSource(ItemTooltipEvent event) {
        ResourceLocation itemId = ForgeRegistries.ITEMS.getKey(event.getItemStack().getItem());
        if (itemId == null || !GtoocMod.MOD_ID.equals(itemId.getNamespace())) return;

        String path = itemId.getPath();
        boolean chinese = "zh_cn".equals(Minecraft.getInstance().options.languageCode);
        var label = switch (path) {
            case LanthanideRefiningHub.ID, MineralLiberationFlotationMachine.ID ->
                    Component.literal((chinese ? "结构来源：" : "Structure source: ") + "GTL-Enhancedcore");
            case ArcanicAstrographMachine.ID -> Component.literal(chinese
                    ? "结构来源：GTLAdditions；鸿蒙之眼 MBS 布局参考 GTOCore/GTOLib"
                    : "Structure source: GTLAdditions; Eye of Harmony MBS layout references GTOCore/GTOLib");
            case LightningSpireMachine.ID -> Component.translatable("tooltip.gtooc.lightning_spire.structure_source");
            case EyeOfWoodMachine.ID -> Component.translatable("tooltip.gtooc.eye_of_wood.structure_source");
            case MatrixCleanroomMachine.ID -> Component.translatable("tooltip.gtooc.matrix_cleanroom.structure_source");
            case BiologicalSimulationLaboratory.ID ->
                    Component.translatable("tooltip.gtooc.biological_simulation_laboratory.structure_source");
            default -> null;
        };
        if (label == null) return;
        event.getToolTip().add(label.withStyle(TooltipHelper.RAINBOW_HSL_SLOW));
    }
}
