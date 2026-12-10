package com.gtooc.client;

import com.gregtechceu.gtceu.client.util.TooltipHelper;
import com.gtooc.GtoocMod;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import com.gtooc.common.machine.multiblock.LanthanideRefiningHub;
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
        String label = switch (path) {
            case LanthanideRefiningHub.ID, MineralLiberationFlotationMachine.ID ->
                    (chinese ? "结构来源：" : "Structure source: ") + "GTL-Enhancedcore";
            case ArcanicAstrographMachine.ID -> chinese
                    ? "结构来源：GTLAdditions；鸿蒙之眼 MBS 布局参考 GTOCore/GTOLib"
                    : "Structure source: GTLAdditions; Eye of Harmony MBS layout references GTOCore/GTOLib";
            case "astral_foundry_nexus", "stellar_prospecting_nexus",
                    "mega_stellar_prospecting_nexus", "mega_astral_foundry_nexus" ->
                    (chinese ? "结构来源：" : "Structure source: ") + "GTLAdditions";
            default -> null;
        };
        if (label == null) return;
        event.getToolTip().add(Component.literal(label).withStyle(TooltipHelper.RAINBOW_HSL_SLOW));
    }
}
