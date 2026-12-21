/*
 * 洁净室机制参考 Twist Space Technology 的 TST_CleanRoom，适用 GPL-3.0。
 * 来源提交：f198254006f6e684fb2a4e5703ad20ea5d4da0e9。
 */
package com.gtooc.common.machine.multiblock;

import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.AEKeyTypes;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.GenericStack;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.capability.ICleanroomReceiver;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.ICleanroomProvider;
import com.gregtechceu.gtceu.api.machine.feature.IDropSaveMachine;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IMultiPart;
import com.gregtechceu.gtceu.api.machine.feature.multiblock.IWorkableMultiPart;
import com.gregtechceu.gtceu.api.machine.multiblock.WorkableElectricMultiblockMachine;
import com.gregtechceu.gtceu.api.misc.ComputationProviderList;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.gregtechceu.gtceu.api.pattern.Predicates;
import com.gregtechceu.gtceu.api.recipe.content.KeyIngredient;
import com.gregtechceu.gtceu.api.recipe.handler.IO;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.common.block.CleanroomFilterType;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTRecipeTypes;
import com.gregtechceu.gtceu.common.machine.multiblock.electric.CleanroomMachine;
import com.gregtechceu.gtceu.integration.ae2.machine.feature.IGridConnectedMachine;
import com.gregtechceu.gtceu.uiwidgets.multiblock.MultiblockPage;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.suried.gtoutils.schedule.Task;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class MatrixCleanroomMachine extends WorkableElectricMultiblockMachine implements ICleanroomProvider, IDropSaveMachine {
    public static final String ID = "matrix_cleanroom";
    private static final String TIP = "tooltip.gtooc." + ID + ".";
    private static final int CYCLE = 20;
    private static final int CHECK_INTERVAL = 100;
    private static final long ENERGY_PER_TICK = 10;
    private static final String PENDING_KEY = "gtoocMatrixCleanroomPending";

    @SaveToDisk
    @SyncToClient
    private int cleanliness;
    private CompoundTag pendingTransfer = new CompoundTag();
    @SyncToClient(scheduleUpdate = true)
    private boolean powered;
    private int cleanroomTier;

    private Collection<ICleanroomReceiver> receivers = List.of();
    private Task operationTick;
    private int elapsed;

    private MatrixCleanroomMachine(MetaMachineBlockEntity holder) {
        super(holder);
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, MatrixCleanroomMachine::new)
                .langValue("Matrix Cleanroom")
                .tier(GTValues.LV)
                .nonYAxisRotation()
                .allowExtendedFacing(false)
                .appearanceBlock(GTBlocks.PLASTCRETE::get)
                .recipeType(GTRecipeTypes.DUMMY_RECIPES)
                .structure(MatrixCleanroomStructure::create)
                .workableCasingRenderer(GTCEu.id("block/casings/cleanroom/plascrete"),
                        GTCEu.id("block/multiblock/cleanroom"), false)
                .tips(Tips.summary(Component.translatable(TIP + "intro")),
                        Tips.requirement(Component.translatable(TIP + "structure")),
                        Tips.feature(Component.translatable(TIP + "filter_levels")),
                        Tips.requirement(Component.translatable(TIP + "shell")),
                        Tips.stat(Component.translatable(TIP + "power")),
                        Tips.feature(Component.translatable(TIP + "transfer")),
                        Tips.detail(Component.translatable(TIP + "guide")))
                .register();
    }

    @Override
    public boolean requiresServerCheck() {
        return true;
    }

    @Override
    public int checkPriority() {
        return 5;
    }

    @Override
    public boolean keepSubscribing() {
        return isFormed();
    }

    @Override
    public void onStructureFormed() {
        var previousParts = new ReferenceOpenHashSet<IMultiPart>(List.of(getParts()));
        energyContainer = EnergyContainerList.EMPTY;
        computationProviderList = ComputationProviderList.EMPTY;
        super.onStructureFormed();
        cleanroomTier = getAssembly().getOrDefault(Predicates.DataKey.FILTER_TYPE,
                CleanroomFilterType.FILTER_CASING.getCleanroomTier());
        for (IMultiPart part : getParts()) previousParts.remove(part);
        previousParts.forEach(part -> part.removedFromController(this));
        unbindReceivers();
        receivers = MatrixCleanroomStructure.receivers(this);
        receivers.forEach(receiver -> receiver.setCleanroom(this));
        if (getAssembly().getOrDefault(MatrixCleanroomStructure.OPEN_DOOR, false)) {
            setCleanliness(Math.max(0, cleanliness - 2));
        }
        operationTick = subscribeServerTick(operationTick, this::tickRoom, 1);
    }

    @Override
    public void onStructureInvalid() {
        operationTick = Task.cancel(operationTick);
        unbindReceivers();
        cleanroomTier = 0;
        setCleanliness(0);
        setPowered(false);
        super.onStructureInvalid();
    }

    @Override
    public void onUnload() {
        operationTick = Task.cancel(operationTick);
        unbindReceivers();
        cleanroomTier = 0;
        super.onUnload();
    }

    @Override
    public void saveCustomPersistedData(CompoundTag tag, boolean forDrop) {
        super.saveCustomPersistedData(tag, forDrop);
        if (!pendingTransfer.isEmpty()) tag.put(PENDING_KEY, pendingTransfer.copy());
    }

    @Override
    public void loadCustomPersistedData(CompoundTag tag) {
        super.loadCustomPersistedData(tag);
        pendingTransfer = tag.getCompound(PENDING_KEY).copy();
    }

    @Override
    public boolean savePickClone() {
        return false;
    }

    @Override
    public void saveToItem(CompoundTag tag) {
        if (!pendingTransfer.isEmpty()) tag.put(PENDING_KEY, pendingTransfer.copy());
    }

    @Override
    public void loadFromItem(CompoundTag tag) {
        pendingTransfer = tag.getCompound(PENDING_KEY).copy();
    }

    private void unbindReceivers() {
        for (ICleanroomReceiver receiver : receivers) {
            if (receiver.getCleanroom() == this) receiver.setCleanroom(null);
        }
        receivers = List.of();
    }

    private void tickRoom() {
        if (!isFormed()) return;
        if (++elapsed % CHECK_INTERVAL == 0) {
            requestCheck();
            if (!isFormed()) return;
        }
        setPowered(isWorkingEnabled() && useEnergy(ENERGY_PER_TICK, false));
        if (!powered) {
            setCleanliness(0);
            return;
        }
        if (elapsed % CYCLE == 1) {
            setCleanliness(100);
            transferContents();
        }
    }

    private void setCleanliness(int value) {
        if (cleanliness == value) return;
        cleanliness = value;
        getHolder().setChanged();
        markFieldsForSync("cleanliness");
        notifyNeighborsUpdate();
    }

    private void setPowered(boolean value) {
        if (powered == value) return;
        powered = value;
        markFieldsForSync("powered");
    }

    @Override
    public boolean isActive() {
        return isFormed() && powered;
    }

    @Override
    public boolean isClean() {
        return isFormed() && cleanliness >= 95;
    }

    @Override
    public int getCleanroomTier() {
        return cleanroomTier;
    }

    @Override
    public int getOutputSignal(Direction side) {
        return isFormed() ? Math.max(1, cleanliness * 15 / 100) : 0;
    }

    @Override
    public boolean canConnectRedstone(Direction side) {
        return true;
    }

    @Override
    protected long getScreenEnergyRate(boolean generator) {
        return powered ? ENERGY_PER_TICK : 0;
    }

    @Override
    public void addScreenReadouts(MultiblockPage page) {
        page.addLine(CleanroomMachine.LANG_CLEANLINESS, MultiblockPage.percentText(() -> cleanliness));
    }

    @Override
    protected void addScreenText(List<Component> lines) {
        if (isFormed()) {
            lines.add(Component.translatable(isClean() ? "gtceu.multiblock.cleanroom.clean_state" :
                    "gtceu.multiblock.cleanroom.dirty_state"));
            if (!pendingTransfer.isEmpty()) lines.add(Component.translatable("gtooc.matrix_cleanroom.pending"));
        }
    }

    private void transferContents() {
        List<RecipeHandlerUnit> inputs = units(IO.IN);
        List<RecipeHandlerUnit> outputs = units(IO.OUT);
        if (!flushPending(outputs)) return;
        List<RecipeHandlerUnit> itemInputs = inputs.stream().filter(unit -> unit.itemHandlers.length > 0).toList();
        List<RecipeHandlerUnit> itemOutputs = outputs.stream().filter(unit -> unit.itemHandlers.length > 0).toList();
        if (!itemOutputs.isEmpty()) {
            RecipeHandlerUnit output = itemOutputs.getFirst();
            for (RecipeHandlerUnit input : itemInputs) {
                if (!transfer(input, output, AEKeyTypes.ITEMS)) return;
            }
        }
        List<RecipeHandlerUnit> fluidInputs = inputs.stream().filter(unit -> unit.fluidHandlers.length > 0).toList();
        List<RecipeHandlerUnit> fluidOutputs = outputs.stream().filter(unit -> unit.fluidHandlers.length > 0).toList();
        for (int i = 0; i < Math.min(fluidInputs.size(), fluidOutputs.size()); i++) {
            if (!transfer(fluidInputs.get(i), fluidOutputs.get(i), AEKeyTypes.FLUIDS)) return;
        }
    }

    private List<RecipeHandlerUnit> units(IO direction) {
        List<RecipeHandlerUnit> units = new ArrayList<>();
        List<IWorkableMultiPart> parts = new ArrayList<>(List.of(getParts(IWorkableMultiPart.class)));
        parts.sort(Comparator.comparingLong(part -> part.self().getPos().asLong()));
        for (IWorkableMultiPart part : parts) {
            for (RecipeHandlerUnit unit : part.getRecipeHandlers()) {
                if (unit.handlerIO == direction) units.add(unit);
            }
        }
        return units;
    }

    private boolean transfer(RecipeHandlerUnit input, RecipeHandlerUnit output, AEKeyType type) {
        if (sameNetwork(input, output)) return true;
        Map<AEKey, Long> contents = new LinkedHashMap<>();
        input.forEachKey(type, true, (key, amount) -> {
            if (amount > 0) contents.merge(key, amount,
                    (left, right) -> left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right);
            return false;
        });
        for (var entry : contents.entrySet()) {
            AEKey key = entry.getKey();
            long amount = acceptedAmount(output, key, entry.getValue());
            if (amount == 0) continue;
            var ingredient = KeyIngredient.exact(key);
            if (!input.consume(ingredient, amount, true) || !input.consume(ingredient, amount, false)) continue;
            pendingTransfer = GenericStack.writeTag(new GenericStack(key, amount));
            pendingTransfer.putLong("destination", output.part.self().getPos().asLong());
            getHolder().setChanged();
            if (!flushPending(List.of(output))) return false;
        }
        return true;
    }

    private static long acceptedAmount(RecipeHandlerUnit output, AEKey key, long amount) {
        if (output.output(key, amount, true)) return amount;
        long lower = 0;
        long upper = amount;
        while (lower < upper) {
            long distance = upper - lower;
            long middle = lower + distance / 2 + distance % 2;
            if (output.output(key, middle, true)) lower = middle;
            else upper = middle - 1;
        }
        return lower;
    }

    private boolean flushPending(List<RecipeHandlerUnit> outputs) {
        if (pendingTransfer.isEmpty()) return true;
        GenericStack stack = GenericStack.readTag(pendingTransfer);
        if (stack == null || stack.amount() <= 0) return false;
        long destination = pendingTransfer.getLong("destination");
        boolean destinationPresent = outputs.stream().anyMatch(output -> supports(output, stack.what()) &&
                output.part != null && output.part.self().getPos().asLong() == destination);
        long remainder = stack.amount();
        for (RecipeHandlerUnit output : outputs) {
            if (output.part == null || !supports(output, stack.what())) continue;
            long position = output.part.self().getPos().asLong();
            if (destinationPresent && position != destination) continue;
            long delivered = output.outputUpTo(stack.what(), remainder);
            if (delivered <= 0) continue;
            remainder -= delivered;
            if (remainder == 0) {
                pendingTransfer = new CompoundTag();
            } else {
                pendingTransfer = GenericStack.writeTag(new GenericStack(stack.what(), remainder));
                pendingTransfer.putLong("destination", position);
            }
            getHolder().setChanged();
            if (remainder == 0) return true;
        }
        return false;
    }

    private static boolean supports(RecipeHandlerUnit unit, AEKey key) {
        return key instanceof AEItemKey ? unit.itemHandlers.length > 0 : unit.fluidHandlers.length > 0;
    }

    private static boolean sameNetwork(RecipeHandlerUnit input, RecipeHandlerUnit output) {
        if (input.part == output.part) return true;
        if (input.part == null || output.part == null) return false;
        if (input.part.self() instanceof IGridConnectedMachine a && output.part.self() instanceof IGridConnectedMachine b) {
            var grid = a.getMainNode().getGrid();
            return grid != null && grid == b.getMainNode().getGrid();
        }
        return false;
    }
}
