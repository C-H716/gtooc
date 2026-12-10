package com.gtooc.common.item;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gtooc.GtoocMod;
import com.gtooc.common.machine.multiblock.ArcanicAstrographMachine;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

import java.util.List;

public final class AstralArrayItem extends Item {
    public static final int COMPRESSION_RATIO = 1024;
    private static final DeferredRegister<Item> ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, GtoocMod.MOD_ID);
    public static final RegistryObject<Item> ORDINARY = ITEMS.register("astral_array", () -> new AstralArrayItem(false));
    public static final RegistryObject<Item> COMPRESSED = ITEMS.register(
            "compressed_astral_array", () -> new AstralArrayItem(true));

    private final boolean compressed;

    private AstralArrayItem(boolean compressed) {
        super(new Properties());
        this.compressed = compressed;
    }

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        var level = context.getLevel();
        if (player == null || !player.isShiftKeyDown()
                || !(level.getBlockEntity(context.getClickedPos()) instanceof MetaMachineBlockEntity holder)
                || !(holder.getMetaMachine() instanceof ArcanicAstrographMachine controller)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }
        ItemStack stack = context.getItemInHand();
        int installed = controller.installArrays(player.getUUID(), stack.getCount(), compressed);
        if (installed == 0) {
            return InteractionResult.FAIL;
        }
        stack.shrink(installed);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, Level level, List<Component> lines, TooltipFlag flag) {
        lines.add(Tips.summary(Component.translatable(compressed
                ? "tooltip.gtooc.compressed_astral_array.summary"
                : "tooltip.gtooc.astral_array.summary")));
        lines.add(Tips.rightClick(Component.translatable("tooltip.gtooc.astral_array.install")));
        if (compressed) {
            lines.add(Tips.stat(Component.translatable("tooltip.gtooc.compressed_astral_array.equivalent")));
            lines.add(Tips.requirement(Component.translatable("tooltip.gtooc.compressed_astral_array.capacity")));
            lines.add(Tips.requirement(Component.translatable("tooltip.gtooc.compressed_astral_array.thread_modifier")));
            lines.add(Tips.detail(Component.translatable("tooltip.gtooc.compressed_astral_array.guide")));
        } else {
            lines.add(Tips.bonus(Component.translatable("tooltip.gtooc.astral_array.thread_bonus")));
        }
    }
}
