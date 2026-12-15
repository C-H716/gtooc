/*
 * 运行规则参考 Twist Space Technology 的 TST_EyeOfWood，适用 GPL-3.0。
 */
package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.item.tool.GTToolType;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.GTRecipeDefinition;
import com.gregtechceu.gtceu.api.recipe.GTRecipeType;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtooc.client.renderer.machine.EyeOfWoodRenderer;
import com.gtooc.data.recipe.EyeOfWoodRecipes;
import com.mojang.datafixers.util.Pair;
import com.suried.gtoutils.schedule.Task;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Locale;
import java.util.Random;
import java.util.Set;
import java.util.function.BiPredicate;

public final class EyeOfWoodMachine extends WorkableElectricMultiblockMachine {
    public static final String ID = "eye_of_wood";
    public static final int CYCLE_TICKS = 1_200;
    private static final int STANDARD_AMOUNT = 256_000;
    private static final int STANDARD_BUCKETS = STANDARD_AMOUNT / 1_000;
    private static final double SUBSTRATE = Math.pow(2_000_000_000d, 1d / STANDARD_BUCKETS);
    private static final String TIP = "tooltip.gtooc." + ID + ".";
    private static final String STATUS = "gtooc." + ID + ".";
    private static final Set<ResourceLocation> OPERATING_DIMENSIONS = Set.of(
            Level.OVERWORLD.location(), ResourceLocation.fromNamespaceAndPath("gtocore", "void"),
            ResourceLocation.fromNamespaceAndPath("gtocore", "flat"));

    @SaveToDisk
    @SyncToClient
    private int storedWater;
    @SaveToDisk
    @SyncToClient
    private int storedLava;
    @SaveToDisk
    private boolean hasPendingSeed;
    @SaveToDisk
    private long pendingSeed;
    @SaveToDisk(defaultValue = "true")
    @SyncToClient
    private boolean renderEnabled = true;
    @SaveToDisk
    @Nullable
    private GTRecipe pendingOutput;
    @Nullable
    private Task operationTick;

    private EyeOfWoodMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, EyeOfWoodMachine::new)
                .langValue("Eye of Wood")
                .tier(GTValues.LV)
                .nonYAxisRotation()
                .allowExtendedFacing(false)
                .appearanceBlock(GTBlocks.CASING_BRONZE_BRICKS::get)
                .recipeType(EyeOfWoodRecipes.type())
                .structure(EyeOfWoodStructure::create)
                .renderer(EyeOfWoodRenderer::new)
                .hasTESR(true)
                .tips(Tips.summary(Component.translatable(TIP + "intro")),
                        Tips.requirement(Component.translatable(TIP + "power")),
                        Tips.requirement(Component.translatable(TIP + "dimension")),
                        Tips.requirement(Component.translatable(TIP + "hatches")),
                        Tips.stat(Component.translatable(TIP + "chance")),
                        Tips.stat(Component.translatable(TIP + "cycle", CYCLE_TICKS)),
                        Tips.rightClick(Component.translatable(TIP + "effect")),
                        Tips.detail(Component.translatable(TIP + "guide")))
                .register();
    }

    @Override
    public void onStructureFormed() {
        super.onStructureFormed();
        if (!isAllowedDimension() && getRecipeLogic().isWorking()) {
            getRecipeLogic().interruptRecipe(Component.translatable(STATUS + "invalid_dimension"));
        }
        getRecipeLogic().updateTickSubscription();
        operationTick = subscribeServerTick(operationTick, this::tickOperations, 20);
    }

    @Override
    public void onStructureInvalid() {
        operationTick = Task.cancel(operationTick);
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
    public boolean isRecipeLogicAvailable() {
        return super.isRecipeLogicAvailable() && isAllowedDimension();
    }

    private boolean isAllowedDimension() {
        Level level = getLevel();
        return level != null && OPERATING_DIMENSIONS.contains(level.dimension().location());
    }

    public boolean isRenderEnabled() {
        return renderEnabled;
    }

    @Override
    public Pair<GTToolType, InteractionResult> onToolClick(Set<GTToolType> toolTypes, ItemStack stack,
                                                            UseOnContext context) {
        Player player = context.getPlayer();
        if (!toolTypes.contains(GTToolType.SCREWDRIVER) || player == null) {
            return super.onToolClick(toolTypes, stack, context);
        }
        if (!isRemote()) {
            renderEnabled = !renderEnabled;
            markFieldsForSync("renderEnabled");
            getHolder().setChanged();
            player.displayClientMessage(Component.translatable(STATUS + "effect." + renderEnabled), true);
        }
        return Pair.of(GTToolType.SCREWDRIVER, InteractionResult.sidedSuccess(isRemote()));
    }

    @Override
    public boolean alwaysSearchRecipe() {
        return true;
    }

    @Override
    public boolean findRecipe(GTRecipeType type, BiPredicate<RecipeHandlerUnit, GTRecipeDefinition> check,
                              @Nullable GTRecipeDefinition lockedRecipe) {
        GTRecipeDefinition cycle = EyeOfWoodRecipes.cycle();
        if (type != EyeOfWoodRecipes.type() || cycle == null || (lockedRecipe != null && lockedRecipe != cycle)) {
            return false;
        }
        var units = getInputUnits();
        return check.test(units.isEmpty() ? RecipeHandlerUnit.NO_DATA : units.getFirst(), cycle);
    }

    @Override
    public boolean checkConditions(RecipeHandlerUnit unit, GTRecipeDefinition recipe) {
        if (!isAllowedDimension()) {
            setIdleReason(Component.translatable(STATUS + "invalid_dimension"));
            return false;
        }
        if (pendingOutput != null) {
            setIdleReason(Component.translatable(STATUS + "output_pending"));
            return false;
        }
        if (EyeOfWoodOrePool.overworldMaterials().isEmpty()) {
            setIdleReason(Component.translatable(STATUS + "empty_pool"));
            return false;
        }
        return super.checkConditions(unit, recipe);
    }

    @Nullable
    @Override
    protected GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        var pool = EyeOfWoodOrePool.overworldMaterials();
        if (pool.isEmpty()) return null;
        if (!hasPendingSeed) {
            pendingSeed = getLevel().getRandom().nextLong();
            hasPendingSeed = true;
            getHolder().setChanged();
        }
        var random = new Random(pendingSeed);
        int chance = successChance(storedWater, storedLava);
        GTRecipe batch = recipe.copy();
        batch.duration = CYCLE_TICKS;
        batch.eut = 0;
        if (random.nextInt(10_000) < chance) {
            batch.itemOutputs = EyeOfWoodOrePool.roll(pool, random);
            batch.fluidOutputs = ContentList.EMPTY;
        } else {
            batch.itemOutputs = ContentList.EMPTY;
            batch.fluidOutputs = new ContentList.Builder(1)
                    .add(KeyIngredient.fluid(GTMaterials.Steam.getFluid()), 36_000L * chance).build();
        }
        return batch;
    }

    @Override
    public boolean matchRecipeOutput(GTRecipe recipe) {
        return pendingOutput == null;
    }

    @Override
    public void beforeWorking(RecipeHandlerUnit unit, GTRecipe recipe) {
        super.beforeWorking(unit, recipe);
        // 仅在配方完成输入提交后清除储备；运行期间可继续储存下一批流体。
        storedWater = 0;
        storedLava = 0;
        hasPendingSeed = false;
        markFieldsForSync("storedWater", "storedLava");
        getHolder().setChanged();
    }

    @Override
    public boolean handleRecipeOutput(GTRecipe recipe) {
        // 原生完成回调不处理输出失败，先持久化完整批次，再按仓体容量分次转出。
        pendingOutput = recipe.copy();
        pendingOutput.bake();
        getHolder().setChanged();
        return true;
    }

    @Override
    public void onWorking() {
        super.onWorking();
        getHolder().setChanged();
    }

    @Override
    public void addDisplayText(List<Component> lines) {
        super.addDisplayText(lines);
        if (isFormed()) {
            if (!isAllowedDimension()) {
                lines.add(Component.translatable(STATUS + "invalid_dimension"));
            }
            lines.add(Component.translatable(STATUS + "stored_water", FormattingUtil.formatNumbers(storedWater)));
            lines.add(Component.translatable(STATUS + "stored_lava", FormattingUtil.formatNumbers(storedLava)));
            lines.add(Component.translatable(STATUS + "success_chance",
                    String.format(Locale.ROOT, "%.2f", successChance(storedWater, storedLava) / 100d)));
        }
    }

    static int successChance(int water, int lava) {
        int waterDifference = Math.abs(water - STANDARD_AMOUNT) / 1_000;
        int lavaDifference = Math.abs(lava - STANDARD_AMOUNT) / 1_000;
        if (waterDifference >= STANDARD_BUCKETS || lavaDifference >= STANDARD_BUCKETS) return 1;
        double multiplier = Math.pow(SUBSTRATE, -(waterDifference + lavaDifference));
        return (int) (7500 - 7499 * (1d - multiplier));
    }

    private void tickOperations() {
        if (!(getLevel() instanceof ServerLevel) || !isFormed()) return;
        if (!isAllowedDimension()) {
            flushPendingOutput();
            return;
        }
        int previousWater = storedWater;
        int previousLava = storedLava;
        for (var unit : getInputUnits()) {
            for (var handler : unit.fluidHandlers) {
                if (!handler.isActive() || handler.isNotConsumable() || handler.isOnlyRecipe()) continue;
                var single = RecipeHandlerUnit.of(IO.IN, handler);
                storedWater += drain(single, Fluids.WATER, storedWater);
                storedLava += drain(single, Fluids.LAVA, storedLava);
            }
        }
        if (storedWater != previousWater || storedLava != previousLava) {
            markFieldsForSync("storedWater", "storedLava");
            getHolder().setChanged();
            getRecipeLogic().updateTickSubscription();
        }
        flushPendingOutput();
    }

    private static int drain(RecipeHandlerUnit unit, Fluid fluid, int stored) {
        long available = unit.count(KeyIngredient.fluid(fluid), true);
        long amount = Math.min(available, (long) Integer.MAX_VALUE - stored);
        return amount > 0 && unit.inputFluid(fluid, amount) ? (int) amount : 0;
    }

    private void flushPendingOutput() {
        GTRecipe pending = pendingOutput;
        if (pending == null) return;
        pending.itemOutputs = flush(pending.itemOutputs);
        pending.fluidOutputs = flush(pending.fluidOutputs);
        if (!hasRemaining(pending.itemOutputs) && !hasRemaining(pending.fluidOutputs)) {
            pendingOutput = null;
            getRecipeLogic().updateTickSubscription();
        }
        getHolder().setChanged();
    }

    private ContentList flush(ContentList contents) {
        for (int i = 0; i < contents.size(); i++) {
            long amount = contents.amount(i);
            var key = contents.outputKey(i);
            if (amount > 0 && key != null) {
                long inserted = outputUpTo(key, amount);
                if (inserted > 0) contents = contents.withAmount(i, amount - inserted);
            }
        }
        return contents;
    }

    private static boolean hasRemaining(ContentList contents) {
        for (int i = 0; i < contents.size(); i++) {
            if (contents.amount(i) > 0) return true;
        }
        return false;
    }
}
