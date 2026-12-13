package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class AdaptiveIntegralFrameworkMachine extends AdaptiveHatchPartMachine {
    public AdaptiveIntegralFrameworkMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public boolean replacePartModelWhenFormed() {
        return false;
    }

    public static int tier(BlockEntity blockEntity) {
        if (!(MetaMachine.getMachine(blockEntity) instanceof AdaptiveIntegralFrameworkMachine machine)) return -1;
        AdaptiveHatchLink link = AdaptiveHatchLink.find(machine);
        return link == null ? -1 : (int) Math.clamp(link.value(), GTValues.ULV, GTValues.MAX);
    }
}
