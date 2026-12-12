package com.gtooc.common.machine.multiblock;

import com.gregtechceu.gtceu.api.gui.fancy.FancyMachineUIWidget;
import com.gregtechceu.gtceu.uipro.LayoutStyle;
import com.gregtechceu.gtceu.uipro.UIElement;
import com.gregtechceu.gtceu.uipro.elements.ItemView;
import com.gregtechceu.gtceu.uipro.elements.ProgressBar;
import com.gregtechceu.gtceu.uipro.elements.StatusLine;
import com.gregtechceu.gtceu.uipro.flow.FlowChart;
import com.gregtechceu.gtceu.uipro.flow.FlowParts;
import com.gregtechceu.gtceu.uipro.styletemplate.UITheme;
import com.gregtechceu.gtceu.uiwidgets.flow.IssueLine;
import com.gregtechceu.gtceu.uiwidgets.flow.IssueView;
import com.gregtechceu.gtceu.uiwidgets.flow.RecipeIssue;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gtooc.data.recipe.LightningSpireRecipes;
import com.lowdragmc.lowdraglib.gui.widget.Widget;
import net.minecraft.network.chat.Component;

final class LightningSpireFlowPage {
    private static final String KEY = "gui.gtooc.lightning_spire.flow.";

    private LightningSpireFlowPage() {}

    static Widget create(LightningSpireMachine machine, FancyMachineUIWidget window) {
        var chart = new FlowChart(0, new int[] { 104, 160 });
        var rods = chart.node(0, 0).bindState(() -> rodsIssue(machine).state());
        rods.addChildren(FlowParts.header(ItemView.of(LightningSpireRecipes.rod().asStack()), text("rods")),
                new IssueLine(LayoutStyle.AUTO, null, () -> rodsIssue(machine)),
                StatusLine.of(LayoutStyle.AUTO, text("installed"), () -> Component.literal(
                        machine.installedRods() + " / " + LightningSpireMachine.MAX_RODS)),
                ProgressBar.of(LayoutStyle.AUTO, text("capacity"), UITheme.FLOW_CYAN_LIGHT,
                        () -> new ProgressBar.Progress(machine.installedRods(), LightningSpireMachine.MAX_RODS, 0)),
                StatusLine.of(LayoutStyle.AUTO, text("iron_per_strike"),
                        () -> energy((long) machine.installedRods() * LightningSpireRecipes.IRON_PER_ROD, " mB")),
                StatusLine.of(LayoutStyle.AUTO, text("nitrogen_per_strike"),
                        () -> energy(LightningSpireRecipes.COOLANT_PER_STRIKE, " mB")));

        var strike = chart.node(0, 1).bindState(() -> strikeIssue(machine).state());
        strike.addChildren(FlowParts.header(ItemView.of(machine.getDefinition().asStack()), text("strike")),
                new IssueLine(LayoutStyle.AUTO, null, () -> strikeIssue(machine)),
                StatusLine.of(LayoutStyle.AUTO, text("mode"),
                        () -> LightningSpireMachine.modeName(machine.operationMode())),
                ProgressBar.of(LayoutStyle.AUTO, text("cycle"), UITheme.FLOW_CYAN_LIGHT, () -> {
                    var logic = machine.getRecipeLogic();
                    return logic.isActive() && logic.getMaxProgress() > 0
                            ? new ProgressBar.Progress(logic.getProgress(), logic.getMaxProgress(), 0)
                            : new ProgressBar.Progress(0, 1, 0);
                }),
                StatusLine.of(LayoutStyle.AUTO, text("per_strike"),
                        () -> energy(machine.energyPerStrike(), " EU")),
                StatusLine.of(LayoutStyle.AUTO, text("cycle_average"),
                        () -> energy(machine.energyPerStrike() / LightningSpireMachine.CYCLE_TICKS, " EU/t")),
                new IssueLine(LayoutStyle.AUTO, null, () -> bufferIssue(machine)),
                StatusLine.of(LayoutStyle.AUTO, text("stored"), () -> energy(machine.getEnergyBuffer(), " EU")),
                StatusLine.of(LayoutStyle.AUTO, text("buffer_capacity"), () -> energy(machine.getEnergyBufferCapacity(), " EU")),
                StatusLine.of(LayoutStyle.AUTO, text("output"), () -> energy(machine.outputRate(), " EU/t")));

        chart.link(rods, strike).follow(strike);
        return UIElement.column(LayoutStyle.AUTO).addChild(
                chart.toView(window, false, machine.getDefinition().getId().toString()));
    }

    private static IssueView rodsIssue(LightningSpireMachine machine) {
        if (!machine.isFormed()) return RecipeIssue.OFFLINE.view();
        return machine.installedRods() == 0
                ? IssueView.of(RecipeIssue.INPUT_SHORT, text("no_rods"))
                : IssueView.of(RecipeIssue.OK, text("rods_ready"));
    }

    private static IssueView strikeIssue(LightningSpireMachine machine) {
        if (!machine.isFormed()) return RecipeIssue.OFFLINE.view();
        var logic = machine.getRecipeLogic();
        if (!logic.isWorkingEnabled()) return RecipeIssue.DISABLED.view();
        if (logic.isWorking()) return RecipeIssue.RUNNING.view();
        if (machine.operationMode() != LightningSpireMachine.GENERATE) return IssueView.of(RecipeIssue.IDLE, text("transfer_mode"));
        if (machine.installedRods() == 0) return IssueView.of(RecipeIssue.INPUT_SHORT, text("no_rods"));
        if (machine.isCoolingDown()) return IssueView.of(RecipeIssue.WAITING, text("cooldown"));
        if (machine.getEnergyBufferCapacity() - machine.getEnergyBuffer() < machine.energyPerStrike()) {
            return IssueView.of(RecipeIssue.WAITING, text("buffer_full"));
        }
        return logic.getIdleReason() == null ? IssueView.of(RecipeIssue.IDLE, text("waiting"))
                : IssueView.of(RecipeIssue.IDLE, logic.getIdleReason());
    }

    private static IssueView bufferIssue(LightningSpireMachine machine) {
        if (!machine.isFormed()) return RecipeIssue.OFFLINE.view();
        if (machine.operationMode() == LightningSpireMachine.REMOVE && machine.getEnergyBuffer() > 0) {
            return IssueView.of(RecipeIssue.WAITING, text("draining"));
        }
        if (machine.installedRods() == 0) return IssueView.of(RecipeIssue.IDLE, text("no_rods"));
        if (machine.getEnergyBufferCapacity() - machine.getEnergyBuffer() < machine.energyPerStrike()) {
            return IssueView.of(RecipeIssue.WAITING, text("buffer_full"));
        }
        return IssueView.of(RecipeIssue.OK, text("buffer_ready"));
    }

    private static Component energy(long value, String unit) {
        return Component.literal(FormattingUtil.formatNumbers(value) + unit);
    }

    private static Component text(String suffix) {
        return Component.translatable(KEY + suffix);
    }
}
