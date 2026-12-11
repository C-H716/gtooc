package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.machine.trait.RecipeLogic;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtocore.common.data.GTOBlockEntityIndexes;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.machines.MultiBlockB;
import com.gtooc.data.recipe.UltrapureWaterGeneratorRecipes;
import com.hepdd.gtmthings.utils.TeamUtil;
import com.suried.gtoutils.spatial.BlockRange;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class UltrapureWaterGeneratorMachine extends WorkableElectricMultiblockMachine {
    public static final String ID = "ultrapure_water_generator";
    private static final String TIP = "tooltip.gtooc." + ID + ".";
    private static final String STATUS = "gtooc." + ID + ".";
    private static final int LINK_RADIUS = 32;
    private static final BlockRange LINK_RANGE = BlockRange.sphereSq(LINK_RADIUS * LINK_RADIUS - 1L);
    private static final int LINK_RETRY_TICKS = 20;
    private static final int MAX_PARALLEL = 2_000_000;
    private static final int NO_ROLL = -1;

    @SaveToDisk(defaultValue = "-1")
    private int nextRoll = NO_ROLL;
    @SyncToClient
    @Nullable
    private BlockPos plantPosition;
    @Nullable
    private WorkableElectricMultiblockMachine linkedPlant;
    private long nextLinkSearch;

    private UltrapureWaterGeneratorMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, UltrapureWaterGeneratorMachine::new)
                .langValue("Ultrapure Water Generator")
                .tier(GTValues.UXV)
                .nonYAxisRotation()
                .appearanceBlock(GTOBlocks.STABILIZED_NAQUADAH_WATER_PLANT_CASING::get)
                .recipeType(UltrapureWaterGeneratorRecipes.type())
                .structure(UltrapureWaterGeneratorStructure::create)
                .workableCasingRenderer(
                        ResourceLocation.fromNamespaceAndPath("gtocore", "block/stabilized_naquadah_water_plant_casing"),
                        GTCEu.id("block/multiblock/gcym/large_brewer"), false)
                .tips(
                        Tips.summary(Component.translatable(TIP + "intro")),
                        Tips.requirement(Component.translatable(TIP + "plant", LINK_RADIUS)),
                        Tips.stat(Component.translatable(TIP + "process")),
                        Tips.stat(Component.translatable(TIP + "power", FormattingUtil.formatNumbers(MAX_PARALLEL))),
                        Tips.detail(Component.translatable(TIP + "guide")))
                .register();
    }

    @Override
    public RecipeLogic createRecipeLogic(Object... args) {
        return new PlantLinkedRecipeLogic(this);
    }

    @Override
    public boolean keepSubscribing() {
        return isFormed();
    }

    @Override
    public void onStructureInvalid() {
        super.onStructureInvalid();
        updatePlant(null);
        nextLinkSearch = 0;
    }

    @Override
    public void onUnload() {
        super.onUnload();
        linkedPlant = null;
        plantPosition = null;
        nextLinkSearch = 0;
    }

    @Override
    public void addDisplayText(List<Component> lines) {
        super.addDisplayText(lines);
        if (isFormed()) {
            BlockPos pos = plantPosition;
            lines.add(pos == null ? Component.translatable(STATUS + "no_plant")
                    : Component.translatable(STATUS + "linked", pos.getX(), pos.getY(), pos.getZ()));
        }
    }

    @Override
    public long getMaxVoltage() {
        WorkableElectricMultiblockMachine plant = findPlant();
        return plant == null ? 0 : plant.getMaxVoltage();
    }

    @Override
    public long getOverclockVoltage() {
        WorkableElectricMultiblockMachine plant = findPlant();
        return plant == null ? 0 : plant.getOverclockVoltage();
    }

    @Override
    public int getRecipeTier() {
        // 配方等级属于控制器，实际功率由当前连接的水厂按每批需求校验。
        return getDefinition().getTier();
    }

    @Override
    public boolean useEnergy(long amount, boolean simulate) {
        WorkableElectricMultiblockMachine plant = findPlant();
        return plant != null && plant.isWorkingEnabled() && amount > 0
                && amount <= plant.getOverclockVoltage() && plant.useEnergy(amount, simulate);
    }

    @Nullable
    @Override
    protected GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        if (recipe.eut <= 0 || !useEnergy(recipe.eut, true)) {
            getRecipeLogic().setIdleReasonSupplier(() -> Component.translatable(STATUS + "power"));
            return null;
        }
        long limit = Math.min(MAX_PARALLEL, getOverclockVoltage() / recipe.eut);
        if (nextRoll == NO_ROLL) {
            // 扣料前固化抽取结果，避免输出限流或重进世界改变待启动批次的产物。
            nextRoll = getLevel().getRandom().nextInt(UltrapureWaterGeneratorRecipes.ROLL_COMBINATIONS);
            getHolder().setChanged();
        }
        GTRecipe batch = recipe.copy();
        batch.fluidOutputs = UltrapureWaterGeneratorRecipes.rolledOutputs(nextRoll);
        return ParallelLogic.accurateParallel(this, unit, batch, limit);
    }

    @Override
    public void beforeWorking(RecipeHandlerUnit unit, GTRecipe recipe) {
        super.beforeWorking(unit, recipe);
        // 已启动的批次由 GTCEu 保存实际配方，下一批的抽取在再次匹配时生成。
        nextRoll = NO_ROLL;
        getHolder().setChanged();
    }

    @Override
    public boolean regressWhenWaiting() {
        return false;
    }

    @Nullable
    private WorkableElectricMultiblockMachine findPlant() {
        if (!isFormed() || !(getLevel() instanceof ServerLevel level)) {
            return null;
        }
        UUID team = teamOf(this);
        if (linkedPlant != null && validPlant(level, linkedPlant, team)) {
            return linkedPlant;
        }
        if (linkedPlant != null) {
            updatePlant(null);
            nextLinkSearch = 0;
        }
        if (team != null && level.getGameTime() >= nextLinkSearch) {
            nextLinkSearch = level.getGameTime() + LINK_RETRY_TICKS;
            var holder = GTOBlockEntityIndexes.MACHINES.findNearest(level, getPos(), LINK_RANGE,
                    candidate -> candidate.getMetaMachine() instanceof WorkableElectricMultiblockMachine plant
                            && plant.getDefinition() == MultiBlockB.WATER_PURIFICATION_PLANT
                            && validPlant(level, plant, team));
            if (holder != null) {
                updatePlant((WorkableElectricMultiblockMachine) holder.getMetaMachine());
            }
        }
        return linkedPlant;
    }

    private boolean validPlant(ServerLevel level, WorkableElectricMultiblockMachine plant, @Nullable UUID team) {
        return team != null && plant.getLevel() == level && !plant.isRemoved() && plant.isFormed()
                && level.hasChunkAt(plant.getPos()) && getPos().distSqr(plant.getPos()) < LINK_RADIUS * LINK_RADIUS
                && team.equals(teamOf(plant));
    }

    @Nullable
    private static UUID teamOf(WorkableElectricMultiblockMachine machine) {
        UUID owner = machine.getOwnerUUID();
        return owner == null ? null : TeamUtil.getTeamUUID(owner);
    }

    private void updatePlant(@Nullable WorkableElectricMultiblockMachine plant) {
        linkedPlant = plant;
        BlockPos pos = plant == null ? null : plant.getPos();
        if (!Objects.equals(plantPosition, pos)) {
            plantPosition = pos;
            markFieldsForSync("plantPosition");
        }
    }

    private static final class PlantLinkedRecipeLogic extends RecipeLogic {
        private final UltrapureWaterGeneratorMachine generator;

        private PlantLinkedRecipeLogic(UltrapureWaterGeneratorMachine generator) {
            super(generator);
            this.generator = generator;
        }

        @Override
        public void serverTick() {
            if (!isSuspend()) {
                WorkableElectricMultiblockMachine plant = generator.findPlant();
                if (plant == null || !plant.isWorkingEnabled()) {
                    String key = plant == null ? "no_plant" : "plant_disabled";
                    if (!isIdle()) {
                        waitFor(key);
                    }
                    return;
                }
            }
            int previousProgress = getProgress();
            super.serverTick();
            if (getProgress() != previousProgress) {
                // 进度推进与结算均需标记控制器存档，避免退出时恢复到旧进度。
                generator.getHolder().setChanged();
            }
        }

        @Override
        public void handleRecipeWorking() {
            GTRecipe recipe = getLastRecipe();
            if (recipe != null && !generator.useEnergy(recipe.eut, true)) {
                // 水厂供电恢复不会改变本机输入，等待期间须保留配方订阅。
                waitFor("power");
                return;
            }
            super.handleRecipeWorking();
        }

        @Override
        public boolean onRecipeFinish() {
            GTRecipe recipe = getLastRecipe();
            if (recipe != null && !generator.matchRecipeOutput(recipe)) {
                // 输出空间不足时保留完成态，待空间可用后提交同一批产物。
                waitFor("output_full");
                return true;
            }
            return super.onRecipeFinish();
        }

        private void waitFor(String key) {
            // 等待状态可能因供电、连接或输出条件变化而转换原因。
            setIdleReasonSupplier(null);
            idleReason = Component.translatable(STATUS + key);
            setWaiting(null);
        }
    }
}
