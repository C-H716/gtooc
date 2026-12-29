package com.gtooc.common.recipe;

import com.gtocore.config.GTORules;

public final class RecipeDurationRules {
    private RecipeDurationRules() {}

    // GTOCore 将规则读取器保留为混淆成员；集中在此封装，避免调用点重复依赖同一签名。
    public static double recipeDurationMultiplier() {
        return GTORules.RECIPE_DURATION.\u3164\u08f6\u08fd\u08f0();
    }
}
