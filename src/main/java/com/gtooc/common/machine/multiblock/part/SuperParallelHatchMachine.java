package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.IParallelHatch;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.MultiblockPartMachine;
import com.gregtechceu.gtceu.uiwidgets.number.NumberSettingPage;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;

/** 超级并行控制仓改编自 GTLAdditions，许可见 META-INF/LICENSE-GTLAdditions.txt。 */
public final class SuperParallelHatchMachine extends MultiblockPartMachine implements IParallelHatch {
    public static final String ID = "super_parallel_hatch";
    public static final int MIN_PARALLEL = 1;
    public static final int MAX_PARALLEL = Integer.MAX_VALUE;

    @SaveToDisk
    @SyncToClient
    private int currentParallel = MAX_PARALLEL;

    public SuperParallelHatchMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    @Override
    public long getCurrentParallel() {
        return Math.clamp(currentParallel, MIN_PARALLEL, MAX_PARALLEL);
    }

    private void setCurrentParallel(long amount) {
        if (!(getLevel() instanceof ServerLevel)) return;
        int parallel = Math.clamp(amount, MIN_PARALLEL, MAX_PARALLEL);
        if (currentParallel == parallel) return;

        currentParallel = parallel;
        onChanged();
        markFieldsForSync("currentParallel");
        requestSync();
        for (var controller : getControllers()) {
            if (controller instanceof IRecipeLogicMachine machine) {
                var logic = machine.getRecipeLogic();
                logic.markLastRecipeDirty();
                logic.updateTickSubscription();
            }
        }
    }

    @Override
    public Widget createUIWidget() {
        return NumberSettingPage.create(Component.translatable("gtooc.super_parallel_hatch.gui.title"),
                this::getCurrentParallel, this::setCurrentParallel, () -> MIN_PARALLEL, () -> MAX_PARALLEL,
                1, 16, 256, 4096);
    }
}
