package com.gtooc.common.machine.multiblock;

import appeng.api.stacks.AEItemKey;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.gui.fancy.TabsWidget;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.fancyconfigurator.MachineModeFancyConfigurator;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.uipro.window.WindowAnchor;
import com.gregtechceu.gtceu.uiwidgets.mode.ModeSelector;
import com.gregtechceu.gtceu.uiwidgets.side.SideOverviewTab;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtooc.GtoocMod;
import com.gtooc.common.data.GTOOCBlocks;
import com.gtooc.data.recipe.LightningSpireRecipes;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import com.mojang.datafixers.util.Pair;
import com.suried.gtoutils.schedule.Task;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;

import java.util.List;
import java.util.Set;

public final class LightningSpireMachine extends WorkableElectricMultiblockMachine {
    public static final String ID = "lightning_spire";
    public static final int CYCLE_TICKS = 256;
    public static final long EU_PER_ROD_PER_TICK = GTValues.V[GTValues.HV];
    static final int MAX_RODS = 16;
    private static final int BUFFER_CYCLES = 10;
    private static final long MAX_OUTPUT = GTValues.V[GTValues.IV];
    private static final String TIP = "tooltip.gtooc." + ID + ".";
    private static final String STATUS = "gtooc." + ID + ".";
    private static final String[] MODE_KEYS = {"generate", "install", "remove"};
    static final int GENERATE = 0;
    private static final int INSTALL = 1;
    static final int REMOVE = 2;

    @SaveToDisk
    @SyncToClient
    private int rods;
    @SaveToDisk
    @SyncToClient
    private int operationMode;
    @SaveToDisk(defaultValue = "true")
    private boolean showLightning = true;
    @SaveToDisk
    @SyncToClient
    private long storedEu;
    @SaveToDisk
    private long nextStrikeTick;
    @SyncToClient
    private long lastEnergyTransfer;

    private Task operationTick;

    private LightningSpireMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, LightningSpireMachine::new)
                .langValue("Lightning Spire")
                .tier(GTValues.IV)
                .nonYAxisRotation()
                .allowExtendedFacing(false)
                .generator(true)
                .appearanceBlock(GTOOCBlocks::teslaBase)
                .recipeType(LightningSpireRecipes.type())
                .structure(LightningSpireStructure::create)
                .workableCasingRenderer(GtoocMod.id("block/casings/tesla_base_sides"),
                        GTCEu.id("block/multiblock/generator/extreme_combustion_engine"), false)
                .tips(Tips.summary(Component.translatable(TIP + "intro")),
                        Tips.control(Component.translatable(TIP + "modes")),
                        Tips.stat(Component.translatable(TIP + "rods", MAX_RODS, format(MAX_OUTPUT))),
                        Tips.requirement(Component.translatable(TIP + "hatches")),
                        Tips.requirement(Component.translatable(TIP + "access")),
                        Tips.control(Component.translatable(TIP + "effect")),
                        Tips.detail(Component.translatable(TIP + "guide")))
                .register();
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        operationTick = subscribeServerTick(operationTick, this::tickOperations, 1);
    }

    @Override
    public void onStructureInvalid() {
        operationTick = Task.cancel(operationTick);
        updateEnergyRate(0);
        super.onStructureInvalid();
    }

    @Override
    public void onUnload() {
        operationTick = Task.cancel(operationTick);
        super.onUnload();
    }

    @Override
    public boolean keepSubscribing() {
        return isFormed();
    }

    @Override
    public int getRecipeTier() {
        return getDefinition().getTier();
    }

    @Override
    public long getEnergyBuffer() {
        return storedEu;
    }

    @Override
    public long getEnergyBufferCapacity() {
        return energyPerStrike() * BUFFER_CYCLES;
    }

    @Override
    protected long getScreenEnergyRate(boolean output) {
        return output ? lastEnergyTransfer : 0;
    }

    @Override
    public boolean checkConditions(RecipeHandlerUnit unit, GTRecipeDefinition recipe) {
        if (operationMode != GENERATE) {
            return false;
        }
        if (rods == 0) {
            setIdleReason(Component.translatable(STATUS + "no_rods"));
            return false;
        }
        if (isCoolingDown()) {
            setIdleReason(Component.translatable(STATUS + "cooling_down"));
            return false;
        }
        if (getEnergyBufferCapacity() - storedEu < energyPerStrike()) {
            setIdleReason(Component.translatable(STATUS + "buffer_full"));
            return false;
        }
        return super.checkConditions(unit, recipe);
    }

    @Override
    protected GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        var strike = recipe.copy();
        // 第二项为熔融铁。液氮仍按每批固定用量扣除。
        strike.fluidInputs = strike.fluidInputs.withAmount(1, (long) rods * LightningSpireRecipes.IRON_PER_ROD);
        // 放电在原生扣料成功后一次计入缓冲，避免配方逐 tick 再次产电。
        strike.eut = 0;
        return strike;
    }

    @Override
    public void beforeWorking(RecipeHandlerUnit unit, GTRecipe recipe) {
        super.beforeWorking(unit, recipe);
        // 结构失效会清除通用配方进度，控制器单独保存下次放电时间以维持周期下限。
        nextStrikeTick = getLevel().getGameTime() + CYCLE_TICKS;
        setStoredEu(storedEu + energyPerStrike());
        if (showLightning && getLevel() instanceof ServerLevel level) {
            showDischarge(level);
        }
    }

    @Override
    public void onWorking() {
        super.onWorking();
        getHolder().setChanged();
    }

    @Override
    public void addDisplayText(List<Component> lines) {
        super.addDisplayText(lines);
        appendSpireStatus(lines);
    }

    @Override
    protected void addScreenText(List<Component> lines) {
        super.addScreenText(lines);
        appendSpireStatus(lines);
    }

    private void appendSpireStatus(List<Component> lines) {
        if (isFormed()) {
            lines.add(modeStatus(operationMode));
            lines.add(Component.translatable(STATUS + "installed", rods, MAX_RODS));
            lines.add(Component.translatable(STATUS + "charge", format(energyPerStrike())));
            lines.add(Component.translatable(STATUS + "buffer", format(storedEu), format(getEnergyBufferCapacity())));
            if (operationMode == REMOVE && storedEu != 0) {
                lines.add(Component.translatable(STATUS + "wait_for_discharge"));
            }
        }
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget screen) {
        return LightningSpireFlowPage.create(this, screen);
    }

    @Override
    public boolean hasPlayerInventory() {
        return false;
    }

    @Override
    public boolean windowHasPlayerInventory() {
        return true;
    }

    @Override
    public WindowAnchor windowAnchor() {
        return WindowAnchor.CENTER;
    }

    @Override
    public void attachSideTabs(TabsWidget tabs) {
        super.attachSideTabs(tabs);
        int sideOverviewIndex = 0;
        while (sideOverviewIndex < tabs.getSubTabs().size()
                && !(tabs.getSubTabs().get(sideOverviewIndex) instanceof SideOverviewTab)) {
            sideOverviewIndex++;
        }
        tabs.attachSubTab(sideOverviewIndex, new MachineModeFancyConfigurator(this) {
            @Override
            public Widget createMainPage(FancyMachineUIWidget screen) {
                return ModeSelector.create(MODE_KEYS.length, LightningSpireMachine::modeName,
                        () -> operationMode, LightningSpireMachine.this::setOperationMode);
            }
        });
    }

    private void setOperationMode(int mode) {
        if (isRemote() || mode < 0 || mode >= MODE_KEYS.length || operationMode == mode) {
            return;
        }
        operationMode = mode;
        markFieldsForSync("operationMode");
        getHolder().setChanged();
        getRecipeLogic().markLastRecipeDirty();
    }

    @Override
    public Pair<GTToolType, InteractionResult> onToolClick(Set<GTToolType> toolTypes, ItemStack stack,
                                                          UseOnContext context) {
        var result = super.onToolClick(toolTypes, stack, context);
        Player player = context.getPlayer();
        if (result.getSecond() != InteractionResult.PASS || !toolTypes.contains(GTToolType.WIRE_CUTTER)
                || player == null) {
            return result;
        }
        if (!isRemote()) {
            showLightning = !showLightning;
            getHolder().setChanged();
            player.displayClientMessage(Component.translatable(STATUS + "effect." + showLightning), true);
        }
        return Pair.of(GTToolType.WIRE_CUTTER, InteractionResult.sidedSuccess(isRemote()));
    }

    private void tickOperations() {
        if (!isFormed()) {
            return;
        }
        var output = getEnergyContainer();
        long amount = Math.min(storedEu, MAX_OUTPUT);
        long hatchLimit = output.getOutputVoltage() * output.getOutputAmperage();
        if (hatchLimit > 0) {
            amount = Math.min(amount, hatchLimit);
        }
        long accepted = amount > 0 ? output.changeEnergy(amount) : 0;
        if (accepted > 0) {
            setStoredEu(storedEu - accepted);
        }
        updateEnergyRate(accepted);
        if (operationMode != GENERATE && getRecipeLogic().isIdle() && !isCoolingDown() && getOffsetTimer() % 4 == 0) {
            transferRods();
        }
    }

    private void transferRods() {
        // 仅转移原生避雷针的标准物品键，保留带自定义数据的输入物品。
        var rod = AEItemKey.of(LightningSpireRecipes.rod().asStack());
        if (operationMode == INSTALL) {
            if (rods < MAX_RODS && inputItem(rod, 1)) {
                setRods(rods + 1);
            }
        } else if (rods > 0 && storedEu == 0) {
            setRods(rods - (int) outputUpTo(rod, rods));
        }
    }

    long energyPerStrike() {
        return rods * EU_PER_ROD_PER_TICK * CYCLE_TICKS;
    }

    boolean isCoolingDown() {
        return getLevel().getGameTime() < nextStrikeTick;
    }

    private void setRods(int count) {
        if (count != rods) {
            rods = count;
            getHolder().setChanged();
            markFieldsForSync("rods");
        }
    }

    private void setStoredEu(long amount) {
        storedEu = amount;
        getHolder().setChanged();
        markFieldsForSync("storedEu");
    }

    private void updateEnergyRate(long amount) {
        if (lastEnergyTransfer != amount) {
            lastEnergyTransfer = amount;
            markFieldsForSync("lastEnergyTransfer");
        }
    }

    private static Component modeStatus(int mode) {
        return Component.translatable(STATUS + "mode", modeName(mode));
    }

    int installedRods() {
        return rods;
    }

    int operationMode() {
        return operationMode;
    }

    long outputRate() {
        return lastEnergyTransfer;
    }

    static Component modeName(int mode) {
        return Component.translatable(STATUS + "mode." + MODE_KEYS[mode]);
    }

    private void showDischarge(ServerLevel level) {
        // 粒子和音效提供放电反馈，避免触发原版闪电的方块及实体交互。
        BlockPos tip = LightningSpireStructure.dischargePoint(getPos(), getFrontFacing());
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, tip.getX() + 0.5, tip.getY() + 0.25,
                tip.getZ() + 0.5, 28, 0.45, 0.65, 0.45, 0.25);
        level.playSound(null, tip, SoundEvents.LIGHTNING_BOLT_IMPACT, SoundSource.BLOCKS, 1.5F, 1.0F);
    }

    private static String format(long value) {
        return FormattingUtil.formatNumbers(value);
    }
}
