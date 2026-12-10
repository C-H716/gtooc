package com.gtooc.common.machine.multiblock.part;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.feature.IInteractedMachine;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.feature.IRecipeLogicMachine;
import com.gregtechceu.gtceu.api.machine.multiblock.part.WorkableTieredIOPartMachine;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gtolib.\u3164\u08f2\u08e3\u08fc;
import com.gtolib.\u3164\u08f2\u08f4\u08fd;
import com.hepdd.gtmthings.api.capability.IBindable;
import com.suried.gtoutils.schedule.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

import java.util.UUID;

public final class WirelessEnergyTerminalMachine extends WorkableTieredIOPartMachine
        implements IInteractedMachine, IMachineLife, IBindable {
    public static final long AMPERAGE = 67_108_864L;
    private static final long VOLTAGE = GTValues.V[GTValues.MAX];
    public static final long POWER = VOLTAGE * AMPERAGE;
    private static final long CAPACITY = 2 * POWER;
    private static final int OUTPUT_FLUSH_INTERVAL = 20;

    @SaveToDisk
    private final \u3164\u08f2\u08e3\u08fc energyContainer;
    private Task outputSubscription;

    public WirelessEnergyTerminalMachine(MetaMachineBlockEntity holder, IO io) {
        super(holder, GTValues.MAX, io);
        // dev33 原生无线能源容器的两个工厂分别登记能源输出和输入能力。
        energyContainer = io == IO.OUT
                ? \u3164\u08f2\u08e3\u08fc.\u3164\u08f5\u08e5\u08e6(this, CAPACITY, VOLTAGE, AMPERAGE)
                : \u3164\u08f2\u08e3\u08fc.\u3164\u08ec\u08fe\u08fa(this, CAPACITY, VOLTAGE, AMPERAGE);
    }

    @Override
    public UUID getUUID() {
        return getOwnerUUID();
    }

    @Override
    public boolean preferTeamName() {
        return true;
    }

    @Override
    public boolean canShared() {
        return false;
    }

    @Override
    public boolean shouldOpenUI(Player player, InteractionHand hand, BlockHitResult hit) {
        return false;
    }

    @Override
    public void onMachinePlaced(LivingEntity placer, ItemStack stack) {
        if (placer instanceof Player && !isRemote()) {
            setOwnerUUID(placer.getUUID());
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (io == IO.OUT && getLevel() instanceof ServerLevel) {
            outputSubscription = subscribeServerTick(outputSubscription, this::scheduleOutput, OUTPUT_FLUSH_INTERVAL);
        }
    }

    @Override
    public void onUnload() {
        outputSubscription = Task.cancel(outputSubscription);
        super.onUnload();
    }

    private void scheduleOutput() {
        // 原生容器按缓冲阈值唤醒端口。周期检查使低于阈值的发电量也能提交电网。
        if (getOwnerUUID() != null && isWorkingEnabled() && energyContainer.getEnergyStored() > 0) {
            energyContainer.\u3164\u08f5\u08e5\u08e6().\u3164\u08f3\u08e5\u08f1();
        }
    }

    @Override
    protected void onOwnerChanged() {
        super.onOwnerChanged();
        if (energyContainer == null || isRemote()) return;
        onChanged();
        // 更新原生端口的账户与配方控制器的订阅，使绑定变更在当前结构生效。
        energyContainer.\u3164\u08f5\u08e5\u08e6().\u3164\u08f3\u08e5\u08f1();
        for (var controller : getControllers()) {
            if (controller instanceof IRecipeLogicMachine machine) {
                machine.getRecipeLogic().updateTickSubscription();
            }
        }
    }

    @Override
    public InteractionResult onUse(BlockState state, Level level, BlockPos pos, Player player,
                                   InteractionHand hand, BlockHitResult hit) {
        if (!player.getItemInHand(hand).is(GTItems.TOOL_DATA_STICK.asItem())) {
            return InteractionResult.PASS;
        }
        return isRemote() || \u3164\u08f2\u08f4\u08fd.\u3164\u08f5\u08e5\u08e6(this, player, true)
                ? InteractionResult.sidedSuccess(isRemote()) : InteractionResult.FAIL;
    }

    @Override
    public boolean onLeftClick(Player player, Level level, InteractionHand hand, BlockPos pos, Direction side) {
        if (!player.getItemInHand(hand).is(GTItems.TOOL_DATA_STICK.asItem())) return false;
        if (!isRemote()) {
            \u3164\u08f2\u08f4\u08fd.\u3164\u08f5\u08e5\u08e6(this, player, false);
        }
        return true;
    }
}
