package com.gtooc.common.machine.multiblock;

import appeng.api.stacks.AEItemKey;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.machine.ConditionalSubscriptionHandler;
import com.gregtechceu.gtceu.api.machine.MetaMachine;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineModifyDrops;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.uipro.window.WindowAnchor;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtocore.\u3164\u08fb\u08f6\u08fb;
import com.gtocore.common.data.GTOBlocks;
import com.gtocore.common.data.GTOItems;
import com.gtocore.common.data.GTORecipeDataKeys;
import com.gtocore.common.data.GTORecipeTypes;
import com.gtocore.common.wireless.energy.GridReadouts;
import com.gtocore.common.wireless.energy.WirelessIdle;
import com.gtooc.client.renderer.machine.ArcanicAstrographRenderer;
import com.gtolib.\u3164\u08fb\u08e9\u08ee;
import com.gtolib.\u3164\u08fe\u08ee\u08fa;
import com.gtolib.\u3164\u08e8\u08f0\u08fe;
import com.gtolib.\u3164\u08ef\u08f8\u08fd;
import com.gtooc.common.item.AstralArrayItem;
import com.gtooc.data.recipe.ArcanicAstrographRecipes;
import com.hepdd.gtmthings.utils.TeamUtil;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.UUID;
import java.util.function.BiPredicate;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;
import static com.gtooc.common.item.AstralArrayItem.COMPRESSION_RATIO;

/**
 * 奥术星图改编自 GTLAdditions，许可见 META-INF/NOTICE-GTOOC.txt。
 */
public final class ArcanicAstrographMachine extends \u3164\u08e8\u08f0\u08fe implements IMachineModifyDrops {
    public static final String ID = "arcanic_astrograph";
    private static final String TEXT = "tooltip.gtooc." + ID + ".";
    private static final int BASE_PARALLEL = 2048;
    private static final int INITIAL_RECIPE_SEARCH_INTERVAL = 5;
    static final int ARRAY_LIMIT = 42_441;
    static final long FLUID_RESERVE = 1_024_000_000L;
    private static final BigInteger COSMOS_BASE_STARTUP_EU = BigInteger.valueOf(5_277_655_810_867_200L);
    private static final BigInteger COMPRESSION_STARTUP_EU = BigInteger.valueOf(Long.MAX_VALUE);

    @SaveToDisk
    @SyncToClient
    private int installedArrays;
    @SyncToClient
    private boolean compressionCycleActive;
    @SyncToClient
    @Nullable
    private ResourceLocation simulationDimension;
    @SaveToDisk
    private int bufferedArrays;
    @SaveToDisk
    private int pendingCompressedOutputs;
    @SaveToDisk
    private long hydrogen;
    @SaveToDisk
    private long helium;
    @SaveToDisk
    @Nullable
    private UUID arrayOwner;
    @SaveToDisk
    private int harmonyTier = highestSimulationTier();
    @SaveToDisk
    private int harmonyRuns;

    private final ConditionalSubscriptionHandler reserves;
    private final \u3164\u08fb\u08e9\u08ee wirelessPort;
    private int overclockStage;
    @Nullable
    private GTRecipe renderedRecipe;

    private ArcanicAstrographMachine(MetaMachineBlockEntity holder) {
        super(holder);
        reserves = new ConditionalSubscriptionHandler(this, this::update, 20, this::isFormed);
        // 无线能源账户默认使用 GTCEu 在放置控制器时记录的所有者；已有星阵所有者数据优先保留。
        wirelessPort = new \u3164\u08fb\u08e9\u08ee(\u3164\u08ef\u08f8\u08fd.HARMONY, new WirelessContext(), 0);
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, ArcanicAstrographMachine::new)
                .langValue("Arcanic Astrograph")
                .nonYAxisRotation()
                .recipeTypes(GTORecipeTypes.COSMOS_SIMULATION_RECIPES, ArcanicAstrographRecipes.compressionType())
                .appearanceBlock(GTOBlocks.CREATE_CASING::get)
                .renderer(ArcanicAstrographRenderer::new)
                .hasTESR(true)
                .structure(ArcanicAstrographMachine::structure)
                .partAppearance((machine, direction, position) -> GTBlocks.HIGH_POWER_CASING.get().defaultBlockState())
                .tips(
                        Tips.summary(Component.translatable(TEXT + "intro")),
                        Tips.heading(Component.translatable(TEXT + "power_heading")),
                        Tips.requirement(Component.translatable(TEXT + "power")),
                        Tips.detail(Component.translatable(TEXT + "startup")),
                        Tips.heading(Component.translatable(TEXT + "simulation_heading")),
                        Tips.requirement(Component.translatable(TEXT + "circuits")),
                        Tips.stat(Component.translatable(TEXT + "simulation_progress")),
                        Tips.heading(Component.translatable(TEXT + "arrays_heading")),
                        Tips.rightClick(Component.translatable(TEXT + "arrays_hint")),
                        Tips.bonus(Component.translatable(TEXT + "parallel_bonus")),
                        Tips.detail(Component.translatable(TEXT + "array_limit")),
                        Tips.heading(Component.translatable(TEXT + "compression_heading")),
                        Tips.rightClick(Component.translatable(TEXT + "compression_hint")),
                        Tips.requirement(Component.translatable(TEXT + "compression_required")),
                        Tips.detail(Component.translatable(TEXT + "compression_window")),
                        Tips.bonus(Component.translatable(TEXT + "compression_probability")),
                        Tips.detail(Component.translatable(TEXT + "compression_output")))
                .register();
    }

    private static StructureDefinition structure(MultiblockMachineDefinition definition) {
        var parts = blocks(GTBlocks.HIGH_POWER_CASING.get())
                .or(abilities(PartAbility.IMPORT_ITEMS, \u3164\u08fb\u08f6\u08fb.IMPORT_ITEMS)
                        .setMaxGlobalLimited(1).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_ITEMS, \u3164\u08fb\u08f6\u08fb.EXPORT_ITEMS).setPreviewCount(1))
                .or(abilities(PartAbility.IMPORT_FLUIDS, \u3164\u08fb\u08f6\u08fb.IMPORT_FLUIDS).setPreviewCount(1))
                .or(abilities(PartAbility.EXPORT_FLUIDS, \u3164\u08fb\u08f6\u08fb.EXPORT_FLUIDS).setPreviewCount(1));
        // GTOLib 从 GTOCore 的 MBS 资源读取布局和方向；奥术星图独立定义外壳及仓位条件。
        var piece = \u3164\u08fe\u08ee\u08fa.\u3164\u08f6\u08fd\u08f0("eye_of_harmony").build();
        return StructureDefinition.root(piece).constraints(StructureConstraints.create()
                .where('~', controller(definition))
                .where(' ', any())
                .where('A', blocks(GTOBlocks.CREATE_CASING.get()))
                .wherePart('B', parts)
                .where('D', blocks(GTOBlocks.DIMENSION_INJECTION_CASING.get()))
                .where('E', blocks(GTOBlocks.DIMENSION_CREATION_CASING.get()))
                .where('F', blocks(GTOBlocks.SPACETIME_COMPRESSION_FIELD_GENERATOR.get()))
                .where('G', blocks(GTOBlocks.DIMENSIONAL_STABILITY_CASING.get())))
                .build();
    }

    public int installArrays(UUID player, int stackSize, boolean compressed) {
        UUID owner = wirelessOwner();
        if (!isFormed()) {
            return 0;
        }
        int equivalent = compressed ? COMPRESSION_RATIO : 1;
        int accepted = Math.max(0, Math.min(stackSize, (ARRAY_LIMIT - installedArrays) / equivalent));
        if (accepted > 0) {
            arrayOwner = owner == null ? player : owner;
            installedArrays += accepted * equivalent;
            getHolder().setChanged();
            getRecipeLogic().updateTickSubscription();
        }
        return accepted;
    }

    public boolean isCompressionCycleActive() {
        return compressionCycleActive;
    }

    @Nullable
    public ResourceLocation getSimulationDimension() {
        return simulationDimension;
    }

    private void updateCelestialRecipe(@Nullable GTRecipe recipe) {
        if (renderedRecipe == recipe) {
            return;
        }
        renderedRecipe = recipe;
        boolean compression = isCompression(recipe);
        ResourceLocation dimension = simulationDimension(recipe);
        if (compressionCycleActive != compression || !Objects.equals(simulationDimension, dimension)) {
            compressionCycleActive = compression;
            simulationDimension = dimension;
            requestSync();
        }
    }

    @Nullable
    private static ResourceLocation simulationDimension(@Nullable GTRecipe recipe) {
        if (recipe == null || recipe.definition.recipeType != GTORecipeTypes.COSMOS_SIMULATION_RECIPES) {
            return null;
        }
        // dev33 的维度模拟配方以维度数据的 dim 标签保存完整维度 ID。
        var inputs = recipe.definition.itemInputs;
        for (int index = 0; index < inputs.size(); index++) {
            if (inputs.ingredient(index).key() instanceof AEItemKey key && key.getItem() == GTOItems.DIMENSION_DATA.get()) {
                var tag = key.getTag();
                if (tag != null && tag.contains("dim", Tag.TAG_STRING) && !tag.getString("dim").isEmpty()) {
                    return ResourceLocation.tryParse(tag.getString("dim"));
                }
            }
        }
        return null;
    }

    /** 根据已安装星阵数计算轨道展示使用的并行规模。 */
    public int getOrbitParallelAmount() {
        if (installedArrays <= 0) {
            return BASE_PARALLEL;
        }
        int exponent = (int) Math.floor(Math.log(8.0 * installedArrays) / Math.log(1.7));
        long additional = (long) (Math.pow(2.0, exponent) * 128.0);
        long parallelAmount = BASE_PARALLEL + additional;
        return parallelAmount >= Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) parallelAmount;
    }

    int getInstalledArrays() {
        return installedArrays;
    }

    int getConfiguredParallelLimit() {
        return BASE_PARALLEL + installedArrays;
    }

    int getBufferedArrays() {
        return bufferedArrays;
    }

    int getPendingCompressedOutputs() {
        return pendingCompressedOutputs;
    }

    long getHydrogenReserve() {
        return hydrogen;
    }

    long getHeliumReserve() {
        return helium;
    }

    int getHarmonyTier() {
        return harmonyTier;
    }

    int getHarmonyRuns() {
        return harmonyRuns;
    }

    int getOverclockStage() {
        return overclockStage;
    }

    boolean isCompressionModeSelected() {
        return getRecipeType() == ArcanicAstrographRecipes.compressionType();
    }

    @Override
    public void setActiveRecipeType(int index) {
        int previous = getActiveRecipeType();
        super.setActiveRecipeType(index);
        if (previous == index || !(getLevel() instanceof ServerLevel)) {
            return;
        }
        getHolder().setChanged();
        var logic = getRecipeLogic();
        // 空闲搜索的退避属于旧模式。运行中的配方继续执行，完成后按新模式搜索。
        if (!logic.isActive() && logic.interval > INITIAL_RECIPE_SEARCH_INTERVAL) {
            logic.unsubscribe();
            logic.interval = INITIAL_RECIPE_SEARCH_INTERVAL;
            logic.updateTickSubscription();
        }
    }

    BigInteger getWirelessStored() {
        // 对应 GTOCore 26.11.10 API 的 EnergyPort.account().totalStorage()；dev33 运行时 JAR 混淆了相关成员名，编译调用须匹配其二进制名称。
        return wirelessPort.\u3164\u08fe\u08ed\u08fc().\u3164\u08e5\u08fc\u08e5();
    }

    Component getWirelessStorageReadout() {
        return GridReadouts.storage(wirelessPort.\u3164\u08fe\u08ed\u08fc());
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (getLevel() instanceof ServerLevel && isActive()) {
            updateCelestialRecipe(getRecipeLogic().getLastRecipe());
        }
        if (arrayOwner == null && getOwnerUUID() != null) {
            arrayOwner = getOwnerUUID();
            getHolder().setChanged();
        }
        reserves.initialize(getLevel());
    }

    @Override
    public void onStructureInvalid() {
        updateCelestialRecipe(null);
        reserves.unsubscribe();
        super.onStructureInvalid();
    }

    @Override
    public void onUnload() {
        reserves.unsubscribe();
        if (getLevel() instanceof ServerLevel) {
            wirelessPort.\u3164\u08e5\u08fc\u08e5();
        }
        super.onUnload();
    }

    private void update() {
        if (!(getLevel() instanceof ServerLevel)) {
            return;
        }
        Fluid hydrogenFluid = GTMaterials.Hydrogen.getFluid();
        Fluid heliumFluid = GTMaterials.Helium.getFluid();
        long previousHydrogen = hydrogen;
        long previousHelium = helium;
        // 流体扣取以输入分组为单位，储备可由多个分组共同补充。
        for (var unit : getInputUnits()) {
            if (hydrogen >= FLUID_RESERVE && helium >= FLUID_RESERVE) {
                break;
            }
            long[] available = unit.getFluidAmount(true, hydrogenFluid, heliumFluid);
            hydrogen += fillReserve(unit, hydrogenFluid, hydrogen, available[0]);
            helium += fillReserve(unit, heliumFluid, helium, available[1]);
        }
        int circuit = 4;
        while (circuit > 0 && !matchCircuit(circuit)) {
            circuit--;
        }
        boolean recipeInputsChanged = hydrogen != previousHydrogen || helium != previousHelium || circuit != overclockStage;
        overclockStage = circuit;
        if (recipeInputsChanged) {
            getHolder().setChanged();
            getRecipeLogic().updateTickSubscription();
        }
        flushCompressedOutputs();
    }

    private static long fillReserve(RecipeHandlerUnit unit, Fluid fluid, long stored, long available) {
        long amount = Math.min(FLUID_RESERVE - stored, available);
        return amount > 0 && unit.inputFluid(fluid, amount) ? amount : 0;
    }

    @Override
    public boolean findRecipe(GTRecipeType type, BiPredicate<RecipeHandlerUnit, GTRecipeDefinition> check,
                              @Nullable GTRecipeDefinition lockedRecipe) {
        if (lockedRecipe != null && lockedRecipe.recipeType != type) {
            getRecipeLogic().setLockedRecipe(null);
            lockedRecipe = null;
        }
        if (type != ArcanicAstrographRecipes.compressionType()) {
            return super.findRecipe(type, check, lockedRecipe);
        }
        // 压缩周期以场内实体为原料，无总线物料可用于配方索引检索。
        GTRecipeDefinition recipe = ArcanicAstrographRecipes.compressionCycle();
        if (recipe == null || (lockedRecipe != null && lockedRecipe != recipe)) {
            return false;
        }
        var units = getInputUnits();
        return check.test(units.isEmpty() ? RecipeHandlerUnit.NO_DATA : units.getFirst(), recipe);
    }

    @Nullable
    @Override
    protected GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        boolean compression = isCompression(recipe);
        if (!canStart(recipe, compression)) {
            return null;
        }
        int duration = compression ? recipe.duration : 4800 >> overclockStage;
        BigInteger cost = startupCost(compression);
        var availability = wirelessPort.\u3164\u08f6\u08fd\u08f0(cost, 0, duration);
        if (!availability.\u3164\u08f6\u08fd\u08f0()) {
            WirelessIdle.report(this, availability, wirelessPort, 0, cost.doubleValue());
            return null;
        }
        if (compression) {
            return super.getRealRecipe(unit, recipe);
        }
        long fitting = ParallelLogic.getMaxContentParallelAmount(this, unit, recipe, BASE_PARALLEL + installedArrays);
        long parallel = ParallelLogic.getMaxParallelAmount(this, unit, recipe, fitting);
        if (parallel <= 0) {
            return null;
        }
        GTRecipe simulation = recipe.copy();
        simulation.duration = duration;
        simulation.modifier(parallel, false);
        return simulation;
    }

    @Override
    public boolean handleRecipeInput(RecipeHandlerUnit unit, GTRecipe recipe) {
        boolean compression = isCompression(recipe);
        if (!canStart(recipe, compression)) {
            return false;
        }
        // 输入处理失败或抛出异常时撤销本次无线结算，储备与等级进度仅在成功后更新。
        if (!wirelessPort.\u3164\u08f0\u08fb\u08fe(startupCost(compression), 0, recipe.duration).\u3164\u08f6\u08fd\u08f0()) {
            return false;
        }
        boolean consumed = false;
        try {
            consumed = super.handleRecipeInput(unit, recipe);
        } finally {
            if (!consumed) {
                wirelessPort.\u3164\u08e6\u08fe\u08ee();
            }
        }
        if (!consumed) {
            return false;
        }
        updateCelestialRecipe(recipe);
        hydrogen -= FLUID_RESERVE;
        helium -= FLUID_RESERVE;
        if (!compression && harmonyTier < highestSimulationTier() && harmonyTier == recipeTier(recipe)
                && ++harmonyRuns >= runsForUpgrade()) {
            harmonyRuns = 0;
            harmonyTier++;
        }
        getHolder().setChanged();
        return true;
    }

    private boolean canStart(GTRecipe recipe, boolean compression) {
        return hasStartupReserves() && (compression ? pendingCompressedOutputs == 0
                : overclockStage > 0 && harmonyTier >= recipeTier(recipe));
    }

    @Override
    public boolean keepSubscribing() {
        // 一次性无线结算的探测不订阅余额变动。可启动的控制器保留 GTCEu 的退避搜索，以响应后续到账。
        return isFormed() && hasStartupReserves()
                && (getRecipeType() == ArcanicAstrographRecipes.compressionType()
                ? pendingCompressedOutputs == 0 : overclockStage > 0);
    }

    private boolean hasStartupReserves() {
        return wirelessOwner() != null && hydrogen >= FLUID_RESERVE && helium >= FLUID_RESERVE;
    }

    @Nullable
    UUID wirelessOwner() {
        return arrayOwner == null ? getOwnerUUID() : arrayOwner;
    }

    private static int recipeTier(GTRecipe recipe) {
        return recipe.data.getInt(GTORecipeDataKeys.TIER);
    }

    static int highestSimulationTier() {
        return GTORecipeTypes.COSMOS_SIMULATION_RECIPES.recipes.values().stream()
                .mapToInt(recipe -> recipe.data.getInt(GTORecipeDataKeys.TIER))
                .max()
                .orElse(1);
    }

    int runsForUpgrade() {
        return 17 + 4 * harmonyTier;
    }

    static boolean isCompression(GTRecipe recipe) {
        return recipe != null && recipe.definition.recipeType == ArcanicAstrographRecipes.compressionType();
    }

    BigInteger startupCost(boolean compression) {
        return compression ? COMPRESSION_STARTUP_EU : COSMOS_BASE_STARTUP_EU.shiftLeft(3 * overclockStage - 1);
    }

    @Override
    public void onWorking() {
        super.onWorking();
        var logic = getRecipeLogic();
        if (getLevel() instanceof ServerLevel level) {
            GTRecipe recipe = logic.getLastRecipe();
            // 存档恢复后以正在执行的配方重建客户端渲染状态。
            updateCelestialRecipe(recipe);
            if (isCompression(recipe) && logic.getProgress() % 10 == 0) {
                collectArrays(level);
            }
        }
    }

    private void collectArrays(ServerLevel level) {
        if (bufferedArrays >= ARRAY_LIMIT) {
            return;
        }
        Vec3 center = Vec3.atCenterOf(getPos().relative(getFrontFacing(), 16));
        AABB area = new AABB(center, center).inflate(11.5);
        Item ordinary = AstralArrayItem.ORDINARY.get();
        int previous = bufferedArrays;
        for (ItemEntity entity : level.getEntitiesOfClass(ItemEntity.class, area, value -> value.getItem().is(ordinary))) {
            int count = entity.getItem().getCount();
            if (count <= ARRAY_LIMIT - bufferedArrays) {
                bufferedArrays += count;
                entity.discard();
            }
        }
        if (bufferedArrays != previous) {
            getHolder().setChanged();
        }
    }

    @Override
    public void afterWorking() {
        if (getLevel() instanceof ServerLevel level && isCompression(getRecipeLogic().getLastRecipe())) {
            int batches = bufferedArrays / COMPRESSION_RATIO;
            if (batches > 0) {
                double expected = batches * compressionChance();
                int guaranteed = (int) expected;
                pendingCompressedOutputs += guaranteed + (level.getRandom().nextDouble() < expected - guaranteed ? 1 : 0);
                bufferedArrays %= COMPRESSION_RATIO;
                getHolder().setChanged();
            }
            flushCompressedOutputs();
        }
        updateCelestialRecipe(null);
        super.afterWorking();
    }

    double compressionChance() {
        return 0.3 + 0.7 * Math.pow(installedArrays / (double) ARRAY_LIMIT, 1.5);
    }

    private void flushCompressedOutputs() {
        if (pendingCompressedOutputs > 0) {
            var key = AEItemKey.of(AstralArrayItem.COMPRESSED.get());
            long delivered = outputUpTo(key, pendingCompressedOutputs);
            if (delivered > 0) {
                pendingCompressedOutputs -= (int) delivered;
                getHolder().setChanged();
                getRecipeLogic().updateTickSubscription();
            }
        }
    }

    @Override
    public void onDrops(List<ItemStack> drops) {
        addArrayDrops(drops, installedArrays);
        addArrayDrops(drops, bufferedArrays + pendingCompressedOutputs * COMPRESSION_RATIO);
    }

    private static void addArrayDrops(List<ItemStack> drops, int equivalents) {
        addDrops(drops, AstralArrayItem.COMPRESSED.get(), equivalents / COMPRESSION_RATIO);
        addDrops(drops, AstralArrayItem.ORDINARY.get(), equivalents % COMPRESSION_RATIO);
    }

    private static void addDrops(List<ItemStack> drops, Item item, int count) {
        int maxStackSize = new ItemStack(item).getMaxStackSize();
        while (count > 0) {
            int stackSize = Math.min(count, maxStackSize);
            drops.add(new ItemStack(item, stackSize));
            count -= stackSize;
        }
    }

    @Override
    public Widget createMainPage(FancyMachineUIWidget widget) {
        return ArcanicAstrographFlowPage.create(this, widget);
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
    @SuppressWarnings({"rawtypes", "unchecked"})
    public void customText(List readouts) {
        // dev33 的 GTOLib 编译声明省略了 List 的类型参数，运行时该列表由多方块页面填充组件。
        List<Component> lines = readouts;
        super.customText(lines);
        if (!isFormed()) {
            return;
        }
        int maximumTier = highestSimulationTier();
        lines.add(Component.translatable(TEXT + "harmony_tier", harmonyTier, maximumTier)
                .withStyle(ChatFormatting.GOLD));
        if (harmonyTier < maximumTier) {
            lines.add(Component.translatable(TEXT + "harmony_progress", harmonyRuns, runsForUpgrade())
                    .withStyle(ChatFormatting.GOLD));
        }
        UUID owner = wirelessOwner();
        if (owner == null) {
            lines.add(Component.translatable(TEXT + "owner_unbound").withStyle(ChatFormatting.RED));
        } else if (getLevel() instanceof ServerLevel level) {
            lines.add(Component.translatable(TEXT + "owner", TeamUtil.getName(level, owner)));
            lines.add(GridReadouts.storage(wirelessPort.\u3164\u08fe\u08ed\u08fc()));
        }
        boolean compression = isCompressionModeSelected();
        if (compression) {
            lines.add(Component.translatable(TEXT + "compression_startup", FormattingUtil.formatNumbers(COMPRESSION_STARTUP_EU)));
        } else {
            lines.add(Component.translatable(TEXT + "stage", overclockStage));
            if (overclockStage > 0) {
                lines.add(Component.translatable(TEXT + "cosmos_startup", FormattingUtil.formatNumbers(startupCost(false))));
            }
        }
        lines.add(Component.translatable(TEXT + "hydrogen", FormattingUtil.formatNumbers(hydrogen),
                FormattingUtil.formatNumbers(FLUID_RESERVE)));
        lines.add(Component.translatable(TEXT + "helium", FormattingUtil.formatNumbers(helium),
                FormattingUtil.formatNumbers(FLUID_RESERVE)));
        lines.add(Component.translatable(TEXT + "arrays", installedArrays, ARRAY_LIMIT));
        lines.add(Component.translatable(TEXT + "parallel", BASE_PARALLEL + installedArrays));
        if (compression) {
            lines.add(Component.translatable(TEXT + "compression_chance",
                    String.format(Locale.ROOT, "%.2f%%", compressionChance() * 100)));
            lines.add(Component.translatable(TEXT + "buffer", bufferedArrays, pendingCompressedOutputs));
        }
    }

    private final class WirelessContext implements \u3164\u08fb\u08e9\u08ee.\u3164\u08ef\u08fc\u08fb {
        @Override
        @Nullable
        public UUID \u3164\u08f6\u08fd\u08f0() {
            return wirelessOwner();
        }

        @Override
        @Nullable
        public Level \u3164\u08f0\u08fb\u08fe() {
            return getLevel();
        }

        @Override
        public MetaMachine \u3164\u08fe\u08ed\u08fc() {
            return ArcanicAstrographMachine.this;
        }

        @Override
        public void \u3164\u08e9\u08e3\u08e4() {
            getRecipeLogic().updateTickSubscription();
        }
    }
}
