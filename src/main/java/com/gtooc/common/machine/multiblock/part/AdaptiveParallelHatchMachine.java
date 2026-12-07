package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gtooc.common.machine.trait.AdaptiveHatchLink;

public final class AdaptiveParallelHatchMachine extends AdaptiveHatchPartMachine implements IParallelHatch {
    public AdaptiveParallelHatchMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public long getCurrentParallel() {
        AdaptiveHatchLink link = AdaptiveHatchLink.find(this);
        return link == null ? 0 : link.value();
    }
}
