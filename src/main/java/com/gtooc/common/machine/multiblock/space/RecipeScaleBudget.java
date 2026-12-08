package com.gtooc.common.machine.multiblock.space;

import java.math.BigInteger;

final class RecipeScaleBudget {
    private RecipeScaleBudget() {
    }

    static long limit(long maximum, long amount, long maximumAmount) {
        if (maximum <= 0 || amount < 0 || maximumAmount < 0) {
            return 0;
        }
        return amount == 0 ? maximum : Math.min(maximum, maximumAmount / amount);
    }

    static long reserve(long available, long requestedParallel, long existingParallel) {
        if (available <= 0 || requestedParallel <= 0 || existingParallel <= 0) {
            return 0;
        }
        long remaining = available / requestedParallel;
        if (remaining > Long.MAX_VALUE / existingParallel) {
            return Long.MAX_VALUE;
        }
        return remaining * existingParallel;
    }

    static long limitChancedOutput(long maximum, long amount, long unitAmount, int boostedChance) {
        if (maximum <= 0 || amount < 0 || unitAmount <= 0) {
            return 0;
        }
        if (amount == 0 || boostedChance <= 0) {
            return maximum;
        }
        long successes = (Long.MAX_VALUE / unitAmount) / 2;
        if (successes == 0) {
            return 0;
        }
        // 为概率抽样的浮点舍入、随机偏移和产物数量乘法保留余量。
        BigInteger chanceBudget = BigInteger.valueOf(successes).multiply(BigInteger.valueOf(10_000))
                .min(BigInteger.ONE.shiftLeft(61));
        BigInteger numerator = chanceBudget.multiply(BigInteger.valueOf(unitAmount));
        BigInteger denominator = BigInteger.valueOf(amount).multiply(BigInteger.valueOf(boostedChance));
        BigInteger multiplier = numerator.divide(denominator);
        return multiplier.compareTo(BigInteger.valueOf(maximum)) >= 0 ? maximum : multiplier.longValue();
    }

    static long saturatedAdd(long left, long right) {
        return left > Long.MAX_VALUE - right ? Long.MAX_VALUE : left + right;
    }

    static long saturatedMultiply(long left, long right) {
        if (left <= 0 || right <= 0) {
            return 0;
        }
        return left > Long.MAX_VALUE / right ? Long.MAX_VALUE : left * right;
    }

    static long safeOverclockVoltage(long recipeVoltage, long maximumVoltage) {
        if (recipeVoltage <= 0 || recipeVoltage > maximumVoltage) {
            return 0;
        }
        long voltage = recipeVoltage;
        while (voltage <= maximumVoltage / 4) {
            long nextVoltage = voltage * 4;
            if (nextVoltage > Long.MAX_VALUE / 4 && (nextVoltage << 2) >= 0) {
                return voltage;
            }
            voltage = nextVoltage;
        }
        if (voltage > Long.MAX_VALUE / 4 && (voltage << 2) >= 0) {
            return 0;
        }
        return maximumVoltage;
    }
}
