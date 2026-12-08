package com.gtooc.common.machine.multiblock.space;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.capability.IEnergyContainer;
import com.gregtechceu.gtceu.api.misc.EnergyContainerList;
import com.gregtechceu.gtceu.config.ConfigHolder;

import java.util.List;

final class SaturatingEnergyContainerList extends EnergyContainerList {
    private final List<IEnergyContainer> containers;

    SaturatingEnergyContainerList(List<IEnergyContainer> containers) {
        super(containers);
        this.containers = List.copyOf(containers);
    }

    private long inputPower() {
        long input = 0;
        for (var container : containers) {
            long voltage = container.getInputVoltage();
            long amperage = container.getInputAmperage();
            if (voltage > 0 && amperage > 0) {
                input = RecipeScaleBudget.saturatedAdd(input, RecipeScaleBudget.saturatedMultiply(voltage, amperage));
            }
        }
        return input;
    }

    private long outputPower() {
        long output = 0;
        for (var container : containers) {
            if (container.getInputVoltage() <= 0 || container.getInputAmperage() <= 0) {
                output = RecipeScaleBudget.saturatedAdd(output, RecipeScaleBudget.saturatedMultiply(
                        container.getOutputVoltage(), container.getOutputAmperage()));
            }
        }
        return output;
    }

    @Override
    public long getInputVoltage() {
        return inputPower();
    }

    @Override
    public long getInputAmperage() {
        return inputPower() > 0 ? 1 : 0;
    }

    @Override
    public long getOutputVoltage() {
        return outputPower();
    }

    @Override
    public long getOutputAmperage() {
        return outputPower() > 0 ? 1 : 0;
    }

    @Override
    public long getOverclockVoltage() {
        long output = outputPower();
        return output > 0 ? output : inputPower();
    }

    @Override
    public long getMaxVoltage() {
        long maximum = 0;
        long minimum = containers.isEmpty() ? 0 : GTValues.V[GTValues.MAX];
        int count = 0;
        for (var container : containers) {
            long voltage = container.getInputVoltage();
            if (voltage > 0 && container.getInputAmperage() > 0) {
                maximum = Math.max(maximum, voltage);
                minimum = Math.min(minimum, voltage);
                count++;
            }
        }
        int maximumCount = 0;
        for (var container : containers) {
            if (container.getInputVoltage() == maximum) {
                maximumCount++;
            }
        }
        int mode = ConfigHolder.INSTANCE.machines.dualChamberPressurizationMode;
        long voltage = switch (mode) {
            case 1 -> maximumCount > 1 ? RecipeScaleBudget.saturatedMultiply(maximum, 4) : maximum;
            case 2 -> maximum == minimum && maximumCount > 1
                    ? RecipeScaleBudget.saturatedMultiply(maximum, 4) : maximum;
            default -> count > 1 ? RecipeScaleBudget.saturatedMultiply(minimum, 4) : minimum;
        };
        long output = outputPower();
        return Math.min(GTValues.V[GTValues.MAX], output > 0 ? output : voltage);
    }

    @Override
    public long getEnergyCapacity() {
        long capacity = 0;
        for (var container : containers) {
            capacity = RecipeScaleBudget.saturatedAdd(capacity, container.getEnergyCapacity());
        }
        return capacity;
    }

    @Override
    public long getEnergyStored() {
        long stored = 0;
        for (var container : containers) {
            stored = RecipeScaleBudget.saturatedAdd(stored, container.getEnergyStored());
        }
        return stored;
    }
}
