package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;

public abstract class AdaptiveHatchPartMachine extends MultiblockPartMachine {
    protected AdaptiveHatchPartMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public boolean canShared() {
        return false;
    }
}
