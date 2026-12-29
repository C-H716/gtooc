package com.gtooc.common.machine.multiblock;

import com.google.gson.Gson;
import com.gregtechceu.gtceu.GTCEu;
import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.blockentity.MetaMachineBlockEntity;
import com.gregtechceu.gtceu.api.data.chemical.ChemicalHelper;
import com.gregtechceu.gtceu.api.data.tag.TagPrefix;
import com.gregtechceu.gtceu.api.machine.MultiblockMachineDefinition;
import com.gregtechceu.gtceu.api.machine.feature.IMachineLife;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.api.machine.multiblockpro.composition.StructureParameterKey;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructureShape;
import com.gregtechceu.gtceu.api.machine.multiblockpro.shape.StructurePortKey;
import com.gregtechceu.gtceu.api.machine.multiblockpro.composition.StructureSlot;
import com.gregtechceu.gtceu.api.machine.multiblockpro.StructureDefinition;
import com.gregtechceu.gtceu.api.machine.multiblockpro.assembly.StructureIssue;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureConstraints;
import com.gregtechceu.gtceu.api.machine.multiblockpro.constraint.StructureCellPredicate;
import com.gregtechceu.gtceu.api.pattern.util.RelativeDirection;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.recipe.content.ContentList;
import com.gregtechceu.gtceu.api.recipe.content.ContentRoll;
import com.gregtechceu.gtceu.api.recipe.handler.RecipeHandlerUnit;
import com.gregtechceu.gtceu.api.recipe.modifier.ParallelLogic;
import com.gregtechceu.gtceu.api.registry.registrate.GTRegistrate;
import com.gregtechceu.gtceu.api.tooltip.Tips;
import com.gregtechceu.gtceu.api.transfer.key.StackInventory;
import com.gregtechceu.gtceu.common.data.GTBlocks;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.uipro.LayoutStyle;
import com.gregtechceu.gtceu.uipro.UIElement;
import com.gregtechceu.gtceu.uipro.elements.ItemSlot;
import com.gregtechceu.gtceu.uipro.elements.TextLine;
import com.gregtechceu.gtceu.uiwidgets.multiblock.MultiblockPage;
import com.gto.datasynclib.annotations.SaveToDisk;
import com.gto.datasynclib.annotations.SyncToClient;
import com.gtocore.common.data.GTOBlocks;
import com.gtolib.\u3164\u08ea\u08ed\u08f0;
import com.gtolib.\u3164\u08f9\u08f3\u08f0;
import com.gtooc.common.machine.multiblock.space.SpaceElevatorMachines;
import com.gtooc.common.machine.multiblock.space.ThreadModifierPartMachine;
import com.gtooc.data.recipe.BiologicalSimulationRecipes;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

import static com.gregtechceu.gtceu.api.pattern.Predicates.abilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.any;
import static com.gregtechceu.gtceu.api.pattern.Predicates.autoAbilities;
import static com.gregtechceu.gtceu.api.pattern.Predicates.blocks;
import static com.gregtechceu.gtceu.api.pattern.Predicates.controller;

/**
 * 基础结构与证书升级参数参考 GTLAdditions，来源见 META-INF/NOTICE-GTOOC.txt。
 */
public final class BiologicalSimulationLaboratory extends \u3164\u08f9\u08f3\u08f0 implements IMachineLife {
    public static final String ID = "biological_simulation_laboratory";
    private static final String TOOLTIP = "tooltip.gtooc." + ID + ".";
    private static final String STATUS = "gtooc.biological_simulation.";
    private static final String BLUEPRINT_DIRECTORY = "/data/gtooc/structures/";
    private static final int CERTIFICATE_THREADS = 128;
    private static final int BASIC_FORM = 1;
    private static final int CERTIFICATE_FORM = 2;
    private static final StructureParameterKey STRUCTURE_FORM = StructureParameterKey.of(STATUS + "structure_form", STATUS + "structure_form.desc");

    private volatile boolean certificateStructure;

    @SaveToDisk
    @SyncToClient
    private final StackInventory upgrade = new StackInventory(1) {
        @Override
        public int getSlotLimit(int slot) {
            return 1;
        }

        @Override
        public boolean isItemValid(int slot, ItemStack stack) {
            return Boost.of(stack) == Boost.CERTIFICATE && canSwitchStructure();
        }

        @Override
        public int extract(int slot, ItemStack stack, int amount, boolean simulate) {
            if (Boost.of(stack) == Boost.CERTIFICATE && !canSwitchStructure()) return 0;
            return super.extract(slot, stack, amount, simulate);
        }
    };

    private ContentList batchOutputs = ContentList.EMPTY;
    private int batchDuration;
    private int batchColor = -1;
    private double batchEnergy;

    private BiologicalSimulationLaboratory(MetaMachineBlockEntity holder) {
        super(holder, false, true, machine -> ((BiologicalSimulationLaboratory) machine).getParallel());
        upgrade.setOnContentsChanged(() -> {
            onChanged();
            markFieldsForSync("upgrade");
            requestSync();
            if (getLevel() instanceof ServerLevel) {
                boolean withCertificate = boost() == Boost.CERTIFICATE;
                if (withCertificate != certificateStructure) {
                    certificateStructure = withCertificate;
                    setWaitingTime(0);
                    requestCheck();
                }
                getRecipeLogic().markLastRecipeDirty();
                getRecipeLogic().updateTickSubscription();
            }
        });
    }

    @Override
    public void onLoad() {
        certificateStructure = boost() == Boost.CERTIFICATE;
        super.onLoad();
    }

    @Override
    public boolean requiresServerCheck() {
        // 成型前在服务端主线程复核证书状态。切换形态时须重新建立原生结构方块索引。
        return !isFormed() || getAssembly().get(STRUCTURE_FORM) == (certificateStructure ? CERTIFICATE_FORM : BASIC_FORM);
    }

    private boolean canSwitchStructure() {
        // 结构失效会重置已扣除原料的批次，证书仅可在批次结束后取放。
        return !getRecipeLogic().isActive();
    }

    public static MultiblockMachineDefinition register(GTRegistrate registrate) {
        return registrate.multiblock(ID, BiologicalSimulationLaboratory::new)
                .definition(\u3164\u08ea\u08ed\u08f0::\u3164\u08f6\u08fd\u08f0)
                .langValue("Biological Simulation Laboratory")
                .tier(GTValues.ZPM)
                .allRotation()
                .appearanceBlock(GTOBlocks.NAQUADAH_ALLOY_CASING::get)
                .recipeType(BiologicalSimulationRecipes.type())
                .structure(BiologicalSimulationLaboratory::structure)
                .workableCasingRenderer(ResourceLocation.fromNamespaceAndPath("gtocore", "block/casings/hyper_mechanical_casing"),
                        GTCEu.id("block/multiblock/fusion_reactor"))
                .tips(
                        Tips.summary(Component.translatable(TOOLTIP + "intro")),
                        Tips.heading(Component.translatable(TOOLTIP + "simulation")),
                        Tips.requirement(Component.translatable(TOOLTIP + "inputs")),
                        Tips.heading(Component.translatable(TOOLTIP + "upgrades")),
                        Tips.control(Component.translatable(TOOLTIP + "slot")),
                        Tips.requirement(Component.translatable(TOOLTIP + "certificate_structure")),
                        Tips.bonus(Component.translatable(TOOLTIP + "certificate", CERTIFICATE_THREADS)),
                        Tips.detail(Component.translatable(TOOLTIP + "guide")))
                .register();
    }

    private static StructureDefinition structure(MultiblockMachineDefinition definition) {
        var base = readBlueprint(ID).port('I', StructurePortKey.OUT, RelativeDirection.UP).build();
        var basicShape = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT)
                .aisle("-").port('-', StructurePortKey.IN, RelativeDirection.DOWN).build();
        var certificateShape = readBlueprint(ID + "_certificate")
                .port('+', StructurePortKey.IN, RelativeDirection.DOWN).build();
        var computerCasing = blocks(GTBlocks.ADVANCED_COMPUTER_CASING.get());
        return StructureDefinition.root(base)
                .constraints(StructureConstraints.create()
                        .where('~', controller(definition))
                        .where(' ', any())
                        .where('A', blocks(GTOBlocks.NAQUADAH_ALLOY_CASING.get())
                                .or(autoAbilities(definition.getRecipeTypes()))
                                .or(blocks(PartAbility.INPUT_LASER.getBlockRange(GTValues.UXV, GTValues.MAX)
                                        .toArray(Block[]::new)).setMaxGlobalLimited(1))
                                .or(abilities(SpaceElevatorMachines.THREAD_MODIFIER).setMaxGlobalLimited(1)))
                        .where('B', blocks(ChemicalHelper.getBlock(TagPrefix.frameGt, GTMaterials.NaquadahAlloy)))
                        .where('C', blocks(GTBlocks.HERMETIC_CASING_LuV.get()))
                        .where('D', computerCasing)
                        .where('E', blocks(GTBlocks.FUSION_GLASS.get()))
                        .where('F', blocks(GTBlocks.HERMETIC_CASING_ZPM.get()))
                        .where('G', blocks(GTBlocks.COMPUTER_HEAT_VENT.get()))
                        .where('H', blocks(GTBlocks.FILTER_CASING_STERILE.get()))
                        .where('I', computerCasing)
                        .where('K', blocks(GTBlocks.HERMETIC_CASING_UV.get()))
                        .where('L', blocks(GTOBlocks.CONTAINMENT_FIELD_GENERATOR.get()))
                        .where('-', structureMode(false))
                        .where('+', structureMode(true)))
                .atPort(StructurePortKey.OUT, StructureSlot.choice(
                        StructureSlot.one(basicShape, StructurePortKey.IN),
                        StructureSlot.one(certificateShape, StructurePortKey.IN)).count(STRUCTURE_FORM))
                .build();
    }

    private static StructureCellPredicate structureMode(boolean withCertificate) {
        // 模式判定使用主体中的未约束位置，不占用或替换任何实物方块。
        return new StructureCellPredicate(state -> {
            if (!(state.controller instanceof BiologicalSimulationLaboratory laboratory)) return false;
            boolean installed = state.world.isClientSide ? laboratory.boost() == Boost.CERTIFICATE
                    : laboratory.certificateStructure;
            if (installed == withCertificate) return true;
            state.setIssue(StructureIssue.condition(Component.translatable(STATUS
                    + (installed ? "certificate_structure_incomplete" : "basic_structure"))));
            return false;
        }, null, null) {
            @Override
            public boolean testOnly() {
                return true;
            }
        };
    }

    private static StructureShape.Builder readBlueprint(String id) {
        var piece = StructureShape.start(RelativeDirection.LEFT, RelativeDirection.UP, RelativeDirection.FRONT);
        var path = BLUEPRINT_DIRECTORY + id + ".json";
        var resource = Objects.requireNonNull(BiologicalSimulationLaboratory.class.getResourceAsStream(path),
                "Missing multiblock blueprint " + path);
        try (var reader = new InputStreamReader(resource, StandardCharsets.UTF_8)) {
            for (String[] aisle : new Gson().fromJson(reader, String[][].class)) {
                piece.aisle(aisle);
            }
            return piece;
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot load multiblock blueprint " + path, e);
        }
    }

    private Boost boost() {
        return upgrade == null ? Boost.NONE : Boost.of(upgrade.getStackInSlot(0));
    }

    @Override
    public void addScreenReadouts(MultiblockPage page) {
        super.addScreenReadouts(page);
        var slot = ItemSlot.of(upgrade, 0);
        slot.setHoverTooltips(STATUS + "upgrade_slot");
        page.addSection(UIElement.centeredRow(ItemSlot.SIZE).layout(style -> style.columnGap(4))
                .addChildren(slot, TextLine.constant(LayoutStyle.AUTO, Component.translatable(STATUS + "upgrade"))));
        page.addLine(Component.translatable(STATUS + "structure_form"), () -> {
            String key = boost() != Boost.CERTIFICATE ? "basic_structure"
                    : isFormed() ? "certificate_structure" : "certificate_structure_incomplete";
            return Component.translatable(STATUS + key);
        });
        page.addLine(Component.translatable(STATUS + "mode"), () -> {
            Boost boost = boost();
            return boost == Boost.CERTIFICATE
                    ? Component.translatable(STATUS + "cross_recipe", availableThreads(boost))
                    : Component.translatable(STATUS + "single_recipe");
        });
        page.addNumber(Component.translatable(STATUS + "power_factor"), () -> boost().energyPercent, "%");
        page.addNumber(Component.translatable(STATUS + "duration_factor"), () -> boost().durationPercent, "%");
    }

    @Override
    public void onMachineRemoved() {
        if (getLevel() instanceof ServerLevel level) {
            ItemStack stack = upgrade.getStackInSlot(0);
            certificateStructure = false;
            upgrade.setStackInSlot(0, ItemStack.EMPTY);
            Block.popResource(level, getPos(), stack);
        }
    }

    private int availableThreads(Boost boost) {
        if (boost != Boost.CERTIFICATE) return 1;
        if (!isFormed()) return CERTIFICATE_THREADS;
        var modifiers = getParts(ThreadModifierPartMachine.class);
        return CERTIFICATE_THREADS + (modifiers.length == 0 ? 0 : modifiers[0].getThreadCount());
    }

    @Override
    public int getThread() {
        // dev33 以至少两个线程选择合批计时器，非证书档在配方筛选阶段限制为每批一种配方。
        return Math.max(2, availableThreads(boost()));
    }

    @Override
    public long getParallel() {
        return boost().parallel;
    }

    @Override
    public boolean isRepeatedRecipes() {
        return false;
    }

    @Override
    public boolean isIndependentThread() {
        return false;
    }

    @Override
    public boolean gtolib$canUpgraded() {
        return false;
    }

    @Override
    public int getOverclockLimit() {
        return Math.max(1, batchDuration);
    }

    @Override
    public GTRecipe getRealRecipe(RecipeHandlerUnit unit, GTRecipe recipe) {
        Boost boost = boost();
        boolean certificate = boost == Boost.CERTIFICATE;
        boolean firstRecipe = getLastRecipes().isEmpty();
        if (!certificate && !firstRecipe) return null;
        if (!certificate && BiologicalSimulationRecipes.requiresCertificate(recipe.definition)) {
            getRecipeLogic().setIdleReasonSupplier(() -> Component.translatable(STATUS + "needs_certificate"));
            return null;
        }
        if (firstRecipe) {
            batchOutputs = ContentList.EMPTY;
            batchDuration = 0;
            batchColor = -1;
            batchEnergy = 0;
        }
        if (batchColor >= 0 && recipe.outputColor >= 0 && batchColor != recipe.outputColor) return null;

        long power = getOverclockMaxUnit();
        if (power <= 0) return null;
        long eut = Math.max(1, Math.round(recipe.eut * (boost.energyPercent / 100.0)));
        int duration = Math.max(1, (int) ((long) recipe.duration * boost.durationPercent / 100));
        long parallelLimit = certificate
                ? Math.min(getCrossRecipeTrait().\u3164\u08fe\u08ed\u08fc,
                        (long) ((power * (double) (Integer.MAX_VALUE - 1) - batchEnergy) / (eut * (double) duration)))
                : Math.min(boost.parallel, power / eut);
        if (parallelLimit < 1) return null;
        long parallel = ParallelLogic.getMaxContentParallelAmount(this, unit, recipe,
                Math.min(parallelLimit, Long.MAX_VALUE / eut));
        if (parallel < 1) return null;

        recipe.duration = duration;
        recipe.eut = eut;
        recipe.modifier(parallel, true);
        recipe.bake();
        recipe.itemOutputs = rollOutputs(recipe);

        // 原生合批在接纳每条配方时立即扣料，须先检查该配方与已接纳产物的累计容量。
        GTRecipe combined = recipe.copy();
        combined.outputColor = recipe.outputColor >= 0 ? recipe.outputColor : batchColor;
        combined.itemOutputs = ContentList.concat(batchOutputs, recipe.itemOutputs);
        if (!matchRecipeOutput(combined)) {
            getRecipeLogic().setIdleReasonSupplier(() -> Component.translatable(STATUS + "output_full"));
            return null;
        }
        getCrossRecipeTrait().\u3164\u08fe\u08ed\u08fc = recipe.parallels;
        return recipe;
    }

    private static ContentList rollOutputs(GTRecipe recipe) {
        ContentList outputs = recipe.itemOutputs;
        var rolled = new ContentList.Builder(outputs.size());
        for (int i = 0; i < outputs.size(); i++) {
            long amount = ContentRoll.rolled(recipe, outputs, i, ContentRoll.RNG);
            if (amount > 0) {
                rolled.add(outputs.ingredient(i), amount);
            }
        }
        return rolled.build();
    }

    @Override
    public void beforeWorking(RecipeHandlerUnit unit, GTRecipe recipe) {
        super.beforeWorking(unit, recipe);
        batchOutputs = ContentList.concat(batchOutputs, recipe.itemOutputs);
        batchDuration = Math.max(batchDuration, recipe.duration);
        batchEnergy += (double) recipe.eut * recipe.duration;
        if (recipe.outputColor >= 0) {
            batchColor = recipe.outputColor;
        }
    }

    private enum Boost {
        NONE(64, 100, 100),
        CERTIFICATE(4_194_304, 25, 10);

        private final long parallel;
        private final int energyPercent;
        private final int durationPercent;

        Boost(long parallel, int energyPercent, int durationPercent) {
            this.parallel = parallel;
            this.energyPercent = energyPercent;
            this.durationPercent = durationPercent;
        }

        static Boost of(ItemStack stack) {
            return !stack.isEmpty() && stack.is(GTItems.NAN_CERTIFICATE.get()) ? CERTIFICATE : NONE;
        }
    }
}
