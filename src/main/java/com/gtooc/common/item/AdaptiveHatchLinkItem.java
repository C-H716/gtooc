package com.gtooc.common.item;

import com.gtooc.GtoocMod;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public final class AdaptiveHatchLinkItem extends Item {
    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    // 保留既有物品注册 ID，使存档中的绑定卡及终端地址继续有效。
    public static final RegistryObject<Item> LINK_FLASH = ITEMS.register("adaptive_hatch_link_card",
            AdaptiveHatchLinkItem::new);

    public AdaptiveHatchLinkItem() {
        super(new Properties().stacksTo(1));
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        AdaptiveHatchLink.appendFlashTooltip(stack, tooltip);
    }
}
