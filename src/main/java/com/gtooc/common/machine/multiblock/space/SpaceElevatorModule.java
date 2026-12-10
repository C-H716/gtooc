package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.GTCapability;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.utils.GTUtil;
import com.gtocore.\u3164\u08e4\u08eb\u08ef;
import com.gtocore.\u3164\u08fc\u08e8\u08f8;
import com.gtocore.common.data.GTORecipeDataKeys;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gtolib.\u3164\u08e3\u08e6\u08f7;
import com.gtolib.api.machine.feature.multiblock.ICrossRecipeElectricMachine;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * 复用 dev33 的电梯模块控制器。巨型控制器仅转发构造参数，
 * 普通与巨型模块的挂载范围由各自注册的协议约束。
 */
final class SpaceElevatorModule extends \u3164\u08e4\u08eb\u08ef implements ICrossRecipeElectricMachine {
    @SaveToDisk
    private final \u3164\u08e3\u08e6\u08f7 crossRecipeTrait;

    private final ReaperRecipeSupport reaperRecipes;
    private final int baseThreads;
    private long energyBufferPower = -1;

    SpaceElevatorModule(MetaMachineBlockEntity holder, boolean reaper, int baseThreads) {
        super(holder, true, machine -> ((SpaceElevatorModule) machine).elevatorParallelLimit());
        crossRecipeTrait = new \u3164\u08e3\u08e6\u08f7(this, false, false,
                machine -> ((SpaceElevatorModule) machine).baseParallel());
        reaperRecipes = reaper ? new ReaperRecipeSupport() : null;
        this.baseThreads = baseThreads;
    }

    @Override
    public \u3164\u08e3\u08e6\u08f7 getCrossRecipeTrait() {
        return crossRecipeTrait;
    }

    @Override
    public RecipeLogic createRecipeLogic(Object... args) {
        return ICrossRecipeElectricMachine.super.createRecipeLogic(args);
    }

    @Override
    public void onStructureFormed() {
        if (reaperRecipes != null) {
            var restored = getRecipeLogic().getLastRecipe();
            if (restored != null && restored.parallels <= 0) {
                getRecipeLogic().resetRecipeLogic();
            }
        }
        super.onStructureFormed();
        var containers = getCapabilitiesFlat(IO.IN, GTCapability.ENERGY_CONTAINER);
        if (containers.length == 0) {
            containers = getCapabilitiesFlat(IO.OUT, GTCapability.ENERGY_CONTAINER);
        }
        if (containers.length > 0) {
            energyContainer = new SaturatingEnergyContainerList(List.of(containers));
            energyBufferPower = -1;
            updateEnergyBufferCapacity();
            energyBuffer = Math.max(0, energyBuffer);
            tier = GTUtil.getFloorTierByVoltage(getMaxVoltage());
        }
    }

    @Override
    public boolean useEnergy(long amount, boolean simulate) {
        if (energyContainer == null || amount < 0) {
            return super.useEnergy(amount, simulate);
        }
        updateEnergyBufferCapacity();
        long required = Math.max(0, amount - energyBuffer);
        if (simulate) {
            return required <= energyContainer.getEnergyStored();
        }
        if (required > 0) {
            // 仅提取本次扣电缺额，避免多个能源仓的储量与已有缓存相加时溢出。
            long requested = Math.min(required, energyBufferCapacity);
            long changed = energyContainer.changeEnergy(-requested);
            if (changed < -requested || changed > 0) return false;
            energyBuffer -= changed;
        }
        if (energyBuffer < amount) return false;
        energyBuffer -= amount;
        return true;
    }

    private void updateEnergyBufferCapacity() {
        long power = energyContainer.getOverclockVoltage();
        if (power != energyBufferPower) {
            energyBufferCapacity = RecipeScaleBudget.saturatedMultiply(power, 10);
            energyBufferPower = power;
        }
    }

    private long elevatorParallelLimit() {
        var elevator = \u3164\u08e7\u08f0\u08e7();
        if (elevator == null || \u3164\u08f5\u08f0\u08ed() < 8) {
            return 0;
        }
        int powerTier = elevator.getCasingTier(GTORecipeDataKeys.POWER_MODULE_TIER);
        if (powerTier < 1) return 0;
        int factor = elevator instanceof \u3164\u08fc\u08e8\u08f8 ? 12 : 8;
        long parallel = 1;
        for (int tier = 1; tier < powerTier; tier++) {
            parallel = RecipeScaleBudget.saturatedMultiply(parallel, factor);
        }
        return parallel;
    }

    long baseParallel() {
        return super.getParallel();
    }

    @Override
    public long getParallel() {
        return reaperRecipes == null ? baseParallel() : reaperRecipes.parallel(baseParallel());
    }

    long baseOverclockVoltage() {
        return super.getOverclockVoltage();
    }

    @Override
    public long getOverclockVoltage() {
        return reaperRecipes == null ? baseOverclockVoltage() : reaperRecipes.overclockVoltage(baseOverclockVoltage());
    }

    @Override
    public int getThread() {
        long parallel = isFormed() ? baseParallel() : 0;
        if (parallel <= 0) return 0;
        int threads = baseThreads;
        for (var part : getParts()) {
            if (part instanceof ThreadModifierPartMachine modifier) {
                threads += modifier.getThreadCount();
            }
        }
        return (int) Math.min(threads, Long.MAX_VALUE / parallel);
    }

    GTRecipe baseRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        return super.getRealRecipe(unit, recipe);
    }

    @Override
    public GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        GTRecipe modified = reaperRecipes == null ? baseRecipe(unit, recipe) : reaperRecipes.prepare(this, unit, recipe);
        if (modified != null) {
            // GTOLib 26.11.10 使用这两个字段扣减本轮线程与并行预算。
            crossRecipeTrait.\u3164\u08f4\u08ea\u08ef = 1;
            crossRecipeTrait.\u3164\u08e6\u08e8\u08fb = modified.parallels;
        }
        return modified;
    }

    void addElevatorReadouts(List<Component> lines) {
        lines.add(Component.translatable("gui.gtooc.space_elevator.thread_budget", getThread()));
        lines.add(Component.translatable("gui.gtooc.space_elevator.elevator_parallel", getMaxParallel()));
    }
}
