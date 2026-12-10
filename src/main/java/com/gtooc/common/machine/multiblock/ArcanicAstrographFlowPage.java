package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.api.recipe.GTRecipe;
import com.gregtechceu.gtceu.api.tooltip.ElectricText;
import com.gregtechceu.gtceu.common.data.GTItems;
import com.gregtechceu.gtceu.common.data.GTMachines;
import com.gregtechceu.gtceu.common.data.GTMaterials;
import com.gregtechceu.gtceu.uipro.LayoutStyle;
import com.gregtechceu.gtceu.uipro.Level;
import com.gregtechceu.gtceu.uipro.UIElement;
import com.gregtechceu.gtceu.uipro.elements.ItemView;
import com.gregtechceu.gtceu.uipro.elements.ProgressBar;
import com.gregtechceu.gtceu.uipro.elements.StatusLine;
import com.gregtechceu.gtceu.uipro.elements.TextLine;
import com.gregtechceu.gtceu.uipro.flow.FlowChart;
import com.gregtechceu.gtceu.uipro.flow.FlowNode;
import com.gregtechceu.gtceu.uipro.flow.FlowParts;
import com.gregtechceu.gtceu.uipro.flow.FlowState;
import com.gregtechceu.gtceu.uipro.styletemplate.UISizes;
import com.gregtechceu.gtceu.uipro.styletemplate.UITheme;
import com.gregtechceu.gtceu.uiwidgets.flow.IssueLine;
import com.gregtechceu.gtceu.uiwidgets.flow.IssueView;
import com.gregtechceu.gtceu.uiwidgets.flow.RecipeIssue;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gtocore.common.data.GTORecipeDataKeys;
import com.hepdd.gtmthings.utils.TeamUtil;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.fluids.FluidStack;
import org.jetbrains.annotations.Nullable;

import java.math.BigInteger;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

final class ArcanicAstrographFlowPage {
    private static final int SIDE_WIDTH = 104;
    private static final int CORE_WIDTH = 124;
    private static final int REFRESH_TICKS = 20;
    private static final int PROGRESS_TICKS = 4;
    private static final String KEY = "gui.gtooc.arcanic_astrograph.flow.";
    private static final String HARMONY_FLOW_KEY = "gtocore.machine.eye_of_harmony.flow.";
    private static final Component NONE = Component.literal("—");

    private ArcanicAstrographFlowPage() {}

    static Widget create(ArcanicAstrographMachine machine, FancyMachineUIWidget window) {
        boolean remote = window.isRemote();
        var status = new Status(machine);
        var chart = new FlowChart(0, SIDE_WIDTH, CORE_WIDTH, SIDE_WIDTH);
        var hydrogen = fluidNode(chart, 0, remote, GTMaterials.Hydrogen.getFluid(), text("hydrogen"), status.hydrogen);
        var input = inputNode(chart, status);
        var helium = fluidNode(chart, 2, remote, GTMaterials.Helium.getFluid(), text("helium"), status.helium);
        var overclock = overclockNode(chart, status);
        var recipe = recipeNode(chart, machine, status);
        var energy = energyNode(chart, status);
        var tier = tierNode(chart, status);
        var output = outputNode(chart, status);
        chart.link(hydrogen, recipe);
        chart.link(input, recipe);
        chart.link(helium, recipe);
        chart.link(overclock, recipe);
        chart.link(energy, recipe);
        chart.link(recipe, tier).follow(tier);
        chart.link(recipe, output).follow(output);
        return UIElement.column(LayoutStyle.AUTO).addChild(
                chart.toView(window, false, machine.getDefinition().getId().toString()));
    }

    private static FlowNode fluidNode(FlowChart chart, int column, boolean remote, Fluid fluid,
                                     Component title, FluidReserve reserve) {
        var node = chart.node(0, column).bindState(reserve::state).bindDetail(reserve::detail);
        var header = UIElement.centeredRow(UISizes.SLOT_SIZE);
        header.addChildren(FlowParts.fluidSlot(remote ? null : new FluidStack(fluid, 1)),
                TextLine.constant(0, title).layout(layout -> layout.flex(1)));
        node.addChildren(header,
                new IssueLine(LayoutStyle.AUTO, null, reserve::view),
                ProgressBar.of(LayoutStyle.AUTO, text("stock"), UITheme.FLOW_CYAN_LIGHT, reserve::progress)
                        .currentOnly().setUnit("B"),
                StatusLine.of(LayoutStyle.AUTO, text("runs"), reserve::runsText).bindLevel(reserve::runsLevel));
        return node;
    }

    private static FlowNode inputNode(FlowChart chart, Status status) {
        var node = chart.node(0, 1).bindState(status::inputState).bindDetail(status::inputDetail);
        node.addChildren(FlowParts.header(ItemView.of(GTMachines.ITEM_IMPORT_BUS[GTValues.LV].asStack()), text("input")),
                new IssueLine(LayoutStyle.AUTO, null, status::inputView),
                StatusLine.of(LayoutStyle.AUTO, text("input_units"), status::inputUnitsText));
        return node;
    }

    private static FlowNode overclockNode(FlowChart chart, Status status) {
        var node = chart.node(1, 0).bindState(status::overclockState).bindDetail(status::overclockDetail);
        node.addChildren(FlowParts.header(ItemView.of(GTItems.PROGRAMMED_CIRCUIT.asStack()), text("overclock")),
                new IssueLine(LayoutStyle.AUTO, null, status::overclockView),
                StatusLine.of(LayoutStyle.AUTO, text("circuit"), status::circuitText),
                StatusLine.of(LayoutStyle.AUTO, text("duration"), status::durationText),
                StatusLine.of(LayoutStyle.AUTO, text("energy_factor"), status::energyFactorText));
        return node;
    }

    private static FlowNode recipeNode(FlowChart chart, ArcanicAstrographMachine machine, Status status) {
        var node = chart.node(1, 1).bindState(status::recipeState).bindDetail(status::recipeDetail);
        node.addChildren(FlowParts.header(ItemView.of(machine.getDefinition().asStack()), text("simulation")),
                new IssueLine(LayoutStyle.AUTO, text("state"), status::recipeView),
                ProgressBar.of(LayoutStyle.AUTO, text("progress"), UITheme.FLOW_CYAN_LIGHT, status::progress),
                StatusLine.of(LayoutStyle.AUTO, text("recipe_tier"), status::recipeTierText),
                StatusLine.of(LayoutStyle.AUTO, text("run_cost"), status::runEnergyText));
        return node;
    }

    private static FlowNode energyNode(FlowChart chart, Status status) {
        var node = chart.node(1, 2).bindState(status::energyState).bindDetail(status::energyDetail);
        node.addChildren(FlowParts.header(ItemView.of(FlowParts.energyIcon(node)), text("energy")),
                new IssueLine(LayoutStyle.AUTO, null, status::energyView),
                StatusLine.of(LayoutStyle.AUTO, text("owner"), status::ownerText),
                StatusLine.of(LayoutStyle.AUTO, text("stored"), status::storedText).bindLevel(status::storedLevel),
                StatusLine.of(LayoutStyle.AUTO, text("startup"), status::startupText));
        return node;
    }

    private static FlowNode tierNode(FlowChart chart, Status status) {
        var node = chart.node(2, 0).bindState(status::tierState).bindDetail(status::tierDetail);
        node.addChildren(FlowParts.header(ItemView.of(new ItemStack(Items.EXPERIENCE_BOTTLE)), text("tier")),
                new IssueLine(LayoutStyle.AUTO, null, status::tierView),
                ProgressBar.of(LayoutStyle.AUTO, text("advance"), UITheme.STATUS_ONLINE, status::advance),
                StatusLine.of(LayoutStyle.AUTO, text("allowed"), status::allowedText));
        return node;
    }

    private static FlowNode outputNode(FlowChart chart, Status status) {
        var node = chart.node(2, 1).bindState(status::outputState).bindDetail(status::outputDetail);
        var header = UIElement.centeredRow(UISizes.SLOT_SIZE);
        header.addChildren(ItemView.of(GTMachines.ITEM_EXPORT_BUS[GTValues.LV].asStack()),
                TextLine.of(0, status::outputTitle).layout(layout -> layout.flex(1)));
        node.addChildren(header,
                new IssueLine(LayoutStyle.AUTO, null, status::outputView),
                StatusLine.of(LayoutStyle.AUTO, text("output_units"), status::outputUnitsText),
                StatusLine.sentence(LayoutStyle.AUTO, status::outputSummary));
        return node;
    }

    private static Component text(String key, Object... arguments) {
        String translationKey = switch (key) {
            case "hydrogen", "helium", "input", "overclock", "energy", "tier", "output", "state",
                    "stock", "runs", "input_units", "circuit", "duration", "energy_factor", "progress",
                    "recipe_tier", "owner", "stored", "startup", "advance", "allowed", "output_units",
                    "input_loaded", "input_waiting", "circuit_value", "tier_value", "tier_remaining",
                    "tier_rule_count", "tier_rule_advance", "recipe_rule_tier" ->
                    HARMONY_FLOW_KEY + key;
            case "simulation", "simulation_mode" -> HARMONY_FLOW_KEY + "recipe";
            case "run_cost" -> HARMONY_FLOW_KEY + "run_energy";
            case "fluid_ready" -> HARMONY_FLOW_KEY + "fluid_ok";
            case "fluid_short" -> HARMONY_FLOW_KEY + "fluid_short";
            case "fluid_rule" -> HARMONY_FLOW_KEY + "fluid_rule_cost";
            case "duration_value" -> HARMONY_FLOW_KEY + "fraction";
            case "circuit_required" -> HARMONY_FLOW_KEY + "oc_none";
            case "low_power" -> HARMONY_FLOW_KEY + "eu_short";
            case "energy_rule" -> HARMONY_FLOW_KEY + "eu_rule_draw";
            case "energy_rule_strict" -> HARMONY_FLOW_KEY + "eu_rule_strict";
            case "hydrogen_short" -> HARMONY_FLOW_KEY + "recipe_h_short";
            case "helium_short" -> HARMONY_FLOW_KEY + "recipe_he_short";
            case "tier_limit" -> HARMONY_FLOW_KEY + "tier_min";
            case "output_ready" -> HARMONY_FLOW_KEY + "output_idle";
            case "owner_unbound" -> "gtocore.issue.no_owner";
            default -> KEY + key;
        };
        return Component.translatable(translationKey, arguments);
    }

    private static Component gray(Component component) {
        return component.copy().withStyle(ChatFormatting.GRAY);
    }

    private static Component energy(BigInteger amount) {
        return ElectricText.energyExact(amount);
    }

    private static final class FluidReserve {
        private final ArcanicAstrographMachine machine;
        private final boolean hydrogen;
        private boolean refreshed;
        private long refreshedAt;
        private long amount;
        private IssueView view = RecipeIssue.OFFLINE.view();
        private ProgressBar.Progress progress = ProgressBar.Progress.EMPTY;
        private Component runsText = NONE;
        private Level runsLevel = Level.NORMAL;
        private List<Component> detail = Collections.emptyList();

        private FluidReserve(ArcanicAstrographMachine machine, boolean hydrogen) {
            this.machine = machine;
            this.hydrogen = hydrogen;
        }

        IssueView view() {
            refresh();
            return view;
        }

        FlowState state() {
            refresh();
            return view.state();
        }

        List<Component> detail() {
            refresh();
            return detail;
        }

        ProgressBar.Progress progress() {
            refresh();
            return progress;
        }

        Component runsText() {
            refresh();
            return runsText;
        }

        Level runsLevel() {
            refresh();
            return runsLevel;
        }

        private void refresh() {
            long now = machine.getOffsetTimer();
            if (refreshed && now >= refreshedAt && now - refreshedAt < REFRESH_TICKS) {
                return;
            }
            refreshed = true;
            refreshedAt = now;
            boolean formed = machine.isFormed();
            amount = hydrogen ? machine.getHydrogenReserve() : machine.getHeliumReserve();
            if (!formed) {
                view = RecipeIssue.OFFLINE.view();
                progress = ProgressBar.Progress.EMPTY;
                runsText = NONE;
                runsLevel = Level.NORMAL;
            } else {
                boolean enough = amount >= ArcanicAstrographMachine.FLUID_RESERVE;
                Component status = text(enough ? "fluid_ready" : "fluid_short");
                view = IssueView.of(enough ? RecipeIssue.OK : RecipeIssue.INPUT_SHORT, status);
                progress = new ProgressBar.Progress(amount / 1000,
                        ArcanicAstrographMachine.FLUID_RESERVE / 1000, 0);
                runsText = Component.literal(FormattingUtil.formatNumbers(
                        amount / ArcanicAstrographMachine.FLUID_RESERVE));
                runsLevel = enough ? Level.GOOD : Level.ERROR;
            }
            detail = List.of(text(hydrogen ? "hydrogen" : "helium"),
                    gray(text("fluid_rule")),
                    gray(text("stock").copy().append(": " + FormattingUtil.formatNumbers(amount) + " / "
                            + FormattingUtil.formatNumbers(ArcanicAstrographMachine.FLUID_RESERVE) + " mB")),
                    view.text());
        }
    }

    private static final class Status {
        private final ArcanicAstrographMachine machine;
        private final FluidReserve hydrogen;
        private final FluidReserve helium;
        private boolean refreshed;
        private long refreshedAt;
        private boolean progressRefreshed;
        private long progressAt;
        private int shownProgress = -1;
        private int shownMaxProgress = -1;
        private int shownTierCount = -1;
        private int shownTierNeeded = -1;
        private ProgressBar.Progress progress = ProgressBar.Progress.EMPTY;
        private ProgressBar.Progress advance = ProgressBar.Progress.EMPTY;
        private IssueView inputView = RecipeIssue.OFFLINE.view();
        private List<Component> inputDetail = Collections.emptyList();
        private Component inputUnitsText = NONE;
        private IssueView overclockView = RecipeIssue.OFFLINE.view();
        private List<Component> overclockDetail = Collections.emptyList();
        private Component circuitText = NONE;
        private Component durationText = NONE;
        private Component energyFactorText = NONE;
        private IssueView recipeView = RecipeIssue.OFFLINE.view();
        private List<Component> recipeDetail = Collections.emptyList();
        private Component recipeTierText = NONE;
        private Component runEnergyText = NONE;
        private IssueView energyView = RecipeIssue.OFFLINE.view();
        private List<Component> energyDetail = Collections.emptyList();
        private Component ownerText = NONE;
        private Component storedText = NONE;
        private Component startupText = NONE;
        private Level storedLevel = Level.NORMAL;
        private IssueView tierView = RecipeIssue.OFFLINE.view();
        private List<Component> tierDetail = Collections.emptyList();
        private Component allowedText = NONE;
        private IssueView outputView = RecipeIssue.OFFLINE.view();
        private List<Component> outputDetail = Collections.emptyList();
        private Component outputUnitsText = NONE;
        private Component outputTitle = NONE;
        private Component outputSummary = NONE;
        private boolean compressionMode;

        private Status(ArcanicAstrographMachine machine) {
            this.machine = machine;
            hydrogen = new FluidReserve(machine, true);
            helium = new FluidReserve(machine, false);
        }

        IssueView inputView() { refresh(); return inputView; }
        FlowState inputState() { refresh(); return inputView.state(); }
        List<Component> inputDetail() { refresh(); return inputDetail; }
        Component inputUnitsText() { refresh(); return inputUnitsText; }
        IssueView overclockView() { refresh(); return overclockView; }
        FlowState overclockState() { refresh(); return overclockView.state(); }
        List<Component> overclockDetail() { refresh(); return overclockDetail; }
        Component circuitText() { refresh(); return circuitText; }
        Component durationText() { refresh(); return durationText; }
        Component energyFactorText() { refresh(); return energyFactorText; }
        IssueView recipeView() { refresh(); return recipeView; }
        FlowState recipeState() { refresh(); return recipeView.state(); }
        List<Component> recipeDetail() { refresh(); return recipeDetail; }
        ProgressBar.Progress progress() { refresh(); return progress; }
        Component recipeTierText() { refresh(); return recipeTierText; }
        Component runEnergyText() { refresh(); return runEnergyText; }
        IssueView energyView() { refresh(); return energyView; }
        FlowState energyState() { refresh(); return energyView.state(); }
        List<Component> energyDetail() { refresh(); return energyDetail; }
        Component ownerText() { refresh(); return ownerText; }
        Component storedText() { refresh(); return storedText; }
        Component startupText() { refresh(); return startupText; }
        Level storedLevel() { refresh(); return storedLevel; }
        IssueView tierView() { refresh(); return tierView; }
        FlowState tierState() { refresh(); return tierView.state(); }
        List<Component> tierDetail() { refresh(); return tierDetail; }
        ProgressBar.Progress advance() { refresh(); return advance; }
        Component allowedText() { refresh(); return allowedText; }
        IssueView outputView() { refresh(); return outputView; }
        FlowState outputState() { refresh(); return outputView.state(); }
        List<Component> outputDetail() { refresh(); return outputDetail; }
        Component outputUnitsText() { refresh(); return outputUnitsText; }
        Component outputTitle() { refresh(); return outputTitle; }
        Component outputSummary() { refresh(); return outputSummary; }

        private void refresh() {
            long now = machine.getOffsetTimer();
            if (!progressRefreshed || now < progressAt || now - progressAt >= PROGRESS_TICKS) {
                progressRefreshed = true;
                progressAt = now;
                refreshProgress();
            }
            boolean selectedCompression = machine.isCompressionModeSelected();
            if (refreshed && compressionMode == selectedCompression
                    && now >= refreshedAt && now - refreshedAt < REFRESH_TICKS) {
                return;
            }
            refreshed = true;
            refreshedAt = now;
            compressionMode = selectedCompression;
            refreshStates();
        }

        private void refreshProgress() {
            var logic = machine.getRecipeLogic();
            int value = 0;
            int maximum = 0;
            if (logic.isActive() && logic.getMaxProgress() > 0) {
                value = logic.getProgress();
                maximum = logic.getMaxProgress();
            }
            if (value != shownProgress || maximum != shownMaxProgress) {
                shownProgress = value;
                shownMaxProgress = maximum;
                progress = maximum > 0 ? new ProgressBar.Progress(value, maximum, 0)
                        : new ProgressBar.Progress(0, 1, 0);
            }
        }

        private void refreshStates() {
            boolean formed = machine.isFormed();
            var logic = machine.getRecipeLogic();
            boolean working = logic.isWorking();
            GTRecipe running = logic.isActive() ? logic.getLastRecipe() : null;
            boolean runningCompression = ArcanicAstrographMachine.isCompression(running);
            boolean workingInSelectedMode = working && running != null && runningCompression == compressionMode;
            int stage = machine.getOverclockStage();
            UUID owner = machine.wirelessOwner();
            BigInteger stored = owner == null ? BigInteger.ZERO : machine.getWirelessStored();
            BigInteger startup = machine.startupCost(compressionMode);
            boolean energyEnough = owner != null && (compressionMode || stage > 0)
                    && stored.compareTo(startup) > 0;
            hydrogen.refresh();
            helium.refresh();
            refreshInput(formed, workingInSelectedMode, compressionMode);
            refreshOverclock(formed, compressionMode, stage, startup);
            refreshEnergy(formed, owner, stored, startup, stage, energyEnough);
            refreshRecipe(formed, working, running, runningCompression, stage, owner, energyEnough);
            refreshTier(formed, working && !runningCompression);
            refreshOutput(formed, workingInSelectedMode, compressionMode);
        }

        private void refreshInput(boolean formed, boolean working, boolean compression) {
            int units = formed ? machine.getInputUnits().size() : 0;
            if (!formed) {
                inputView = RecipeIssue.OFFLINE.view();
            } else if (compression) {
                inputView = IssueView.of(RecipeIssue.IDLE, text("compression_input"));
            } else if (units == 0) {
                inputView = RecipeIssue.NO_INPUT_HATCH.view();
            } else if (working) {
                inputView = IssueView.of(RecipeIssue.RUNNING, text("input_loaded"));
            } else if (machine.getRecipeLogic().isWaiting()) {
                inputView = IssueView.of(RecipeIssue.WAITING, text("input_waiting"));
            } else {
                inputView = IssueView.of(RecipeIssue.IDLE, text("input_waiting"));
            }
            inputUnitsText = formed ? Component.literal(Integer.toString(units)) : NONE;
            inputDetail = List.of(text("input"), gray(text("input_rule")), inputView.text());
        }

        private void refreshOverclock(boolean formed, boolean compression, int stage, BigInteger startup) {
            if (!formed) {
                overclockView = RecipeIssue.OFFLINE.view();
                circuitText = NONE;
                durationText = NONE;
                energyFactorText = NONE;
            } else if (compression) {
                overclockView = IssueView.of(RecipeIssue.IDLE, text("compression_no_circuit"));
                circuitText = NONE;
                durationText = NONE;
                energyFactorText = NONE;
            } else if (stage == 0) {
                overclockView = IssueView.of(RecipeIssue.CONDITION, text("circuit_required"));
                circuitText = NONE;
                durationText = NONE;
                energyFactorText = NONE;
            } else {
                overclockView = IssueView.of(RecipeIssue.OK, text("stage_value", stage));
                circuitText = text("circuit_value", stage);
                durationText = text("duration_value", 1 << stage);
                energyFactorText = Component.literal("×" + FormattingUtil.formatNumbers(
                        BigInteger.ONE.shiftLeft(3 * stage - 1)));
            }
            if (compression) {
                overclockDetail = List.of(text("overclock"), gray(text("compression_no_circuit")), overclockView.text());
            } else if (stage == 0) {
                overclockDetail = List.of(text("overclock"), gray(text("overclock_rule")),
                        gray(text("circuit_required")), overclockView.text());
            } else {
                overclockDetail = List.of(text("overclock"), gray(text("overclock_rule")),
                        gray(text("overclock_cost", energy(startup))), overclockView.text());
            }
        }

        private void refreshEnergy(boolean formed, @Nullable UUID owner, BigInteger stored,
                                   BigInteger startup, int stage, boolean enough) {
            if (!formed) {
                energyView = RecipeIssue.OFFLINE.view();
                storedLevel = Level.NORMAL;
            } else if (owner == null) {
                energyView = IssueView.of(RecipeIssue.CONDITION, text("owner_unbound"));
                storedLevel = Level.ERROR;
            } else if (!compressionMode && stage == 0) {
                energyView = IssueView.of(RecipeIssue.IDLE, text("circuit_required"));
                storedLevel = Level.NORMAL;
            } else if (enough) {
                energyView = IssueView.of(RecipeIssue.ENERGY_READY, text("power_ready"));
                storedLevel = Level.GOOD;
            } else {
                energyView = IssueView.of(RecipeIssue.LOW_POWER, text("low_power"));
                storedLevel = Level.ERROR;
            }
            storedText = formed && owner != null ? energy(stored) : NONE;
            ownerText = formed && owner != null
                    ? TeamUtil.getName(machine.getLevel(), owner) : NONE;
            startupText = !formed || (!compressionMode && stage == 0) ? NONE : energy(startup);
            Component cost = !compressionMode && stage == 0 ? text("circuit_required")
                    : text("energy_cost", energy(startup));
            energyDetail = List.of(text("energy"), gray(text("energy_rule")),
                    gray(text("energy_rule_strict")), gray(cost), energyView.text());
        }

        private void refreshRecipe(boolean formed, boolean working, @Nullable GTRecipe running, boolean runningCompression,
                                   int stage, @Nullable UUID owner, boolean energyEnough) {
            var logic = machine.getRecipeLogic();
            if (!formed) {
                recipeView = RecipeIssue.OFFLINE.view();
            } else if (!logic.isWorkingEnabled()) {
                recipeView = RecipeIssue.DISABLED.view();
            } else if (running != null && runningCompression != compressionMode) {
                recipeView = IssueView.of(RecipeIssue.WAITING, text("switch_after_cycle"));
            } else if (working) {
                recipeView = IssueView.of(RecipeIssue.RUNNING,
                        text(runningCompression ? "compression_running" : "simulation_running"));
            } else if (owner == null) {
                recipeView = IssueView.of(RecipeIssue.CONDITION, text("owner_unbound"));
            } else if (!compressionMode && stage == 0) {
                recipeView = IssueView.of(RecipeIssue.CONDITION, text("circuit_required"));
            } else if (machine.getHydrogenReserve() < ArcanicAstrographMachine.FLUID_RESERVE) {
                recipeView = IssueView.of(RecipeIssue.INPUT_SHORT, text("hydrogen_short"));
            } else if (machine.getHeliumReserve() < ArcanicAstrographMachine.FLUID_RESERVE) {
                recipeView = IssueView.of(RecipeIssue.INPUT_SHORT, text("helium_short"));
            } else if (compressionMode && machine.getPendingCompressedOutputs() > 0) {
                recipeView = IssueView.of(RecipeIssue.WAITING, text("pending_output", machine.getPendingCompressedOutputs()));
            } else if (!energyEnough) {
                recipeView = IssueView.of(RecipeIssue.LOW_POWER, text("low_power"));
            } else if (logic.isWaiting()) {
                recipeView = IssueView.of(RecipeIssue.WAITING, text("waiting_recipe"));
            } else if (logic.getIdleReason() != null) {
                recipeView = IssueView.of(RecipeIssue.IDLE, logic.getIdleReason());
            } else {
                recipeView = IssueView.of(RecipeIssue.IDLE, text("waiting_recipe"));
            }
            recipeTierText = running != null && !runningCompression
                    ? text("tier_value", running.data.getInt(GTORecipeDataKeys.TIER)) : NONE;
            runEnergyText = running != null ? energy(machine.startupCost(runningCompression)) : NONE;
            recipeDetail = compressionMode
                    ? List.of(text("compression_mode"), gray(text("compression_rule")),
                            gray(text("fluid_rule")), gray(text("energy_rule")),
                            gray(text("output_rule")), recipeView.text())
                    : List.of(text("simulation_mode"), gray(text("recipe_rule_tier")),
                            gray(text("fluid_rule")), gray(text("energy_rule")),
                            gray(text("array_rule")), recipeView.text());
        }

        private void refreshTier(boolean formed, boolean counting) {
            int tier = machine.getHarmonyTier();
            int maximumTier = ArcanicAstrographMachine.highestSimulationTier();
            int needed = machine.runsForUpgrade();
            int count = machine.getHarmonyRuns();
            if (count != shownTierCount || needed != shownTierNeeded) {
                shownTierCount = count;
                shownTierNeeded = needed;
                advance = new ProgressBar.Progress(count, needed, 0);
            }
            if (!formed) {
                tierView = RecipeIssue.OFFLINE.view();
            } else if (tier >= maximumTier) {
                tierView = IssueView.of(RecipeIssue.OK, text("tier_max_value", tier));
                advance = new ProgressBar.Progress(1, 1, 0);
            } else if (counting) {
                tierView = IssueView.of(RecipeIssue.RUNNING, text("tier_value", tier));
            } else {
                tierView = IssueView.of(RecipeIssue.OK, text("tier_value", tier));
            }
            allowedText = formed ? text("tier_limit", tier) : NONE;
            tierDetail = tier >= maximumTier
                    ? List.of(text("tier"), gray(text("tier_max_detail")),
                            gray(text("installed_arrays", FormattingUtil.formatNumbers(machine.getInstalledArrays()),
                                    FormattingUtil.formatNumbers(ArcanicAstrographMachine.ARRAY_LIMIT))),
                            gray(text("parallel", FormattingUtil.formatNumbers(machine.getConfiguredParallelLimit()))))
            : List.of(text("tier"), gray(text("tier_rule_count")),
                    gray(text("tier_rule_advance", needed)),
                            gray(text("tier_remaining", Math.max(0, needed - count))),
                            gray(text("installed_arrays", FormattingUtil.formatNumbers(machine.getInstalledArrays()),
                                    FormattingUtil.formatNumbers(ArcanicAstrographMachine.ARRAY_LIMIT))),
                            gray(text("parallel", FormattingUtil.formatNumbers(machine.getConfiguredParallelLimit()))));
        }

        private void refreshOutput(boolean formed, boolean working, boolean compression) {
            int units = formed ? machine.getOutputUnits().size() : 0;
            int pending = machine.getPendingCompressedOutputs();
            if (!formed) {
                outputView = RecipeIssue.OFFLINE.view();
            } else if (units == 0) {
                outputView = RecipeIssue.NO_OUTPUT_HATCH.view();
            } else if (compression && pending > 0) {
                outputView = IssueView.of(RecipeIssue.WAITING, text("pending_output", pending));
            } else if (working) {
                outputView = IssueView.of(RecipeIssue.RUNNING,
                        text(compression ? "compression_running" : "simulation_running"));
            } else {
                outputView = IssueView.of(RecipeIssue.IDLE, text("output_ready"));
            }
            outputUnitsText = formed ? Component.literal(Integer.toString(units)) : NONE;
            outputTitle = text(compression ? "compression_output_title" : "simulation_output_title");
            outputSummary = text(compression ? "compression_output_type" : "simulation_output_type");
            if (compression && formed) {
                outputSummary = text("buffer_value", FormattingUtil.formatNumbers(machine.getBufferedArrays()),
                        FormattingUtil.formatNumbers(pending));
            }
            outputDetail = compression
                    ? List.of(outputTitle, gray(text("output_rule")),
                            gray(text("compression_chance", String.format(Locale.ROOT,
                                    "%.2f%%", machine.compressionChance() * 100))), outputView.text())
                    : List.of(outputTitle, gray(text("simulation_output_rule")), outputView.text());
        }
    }
}
