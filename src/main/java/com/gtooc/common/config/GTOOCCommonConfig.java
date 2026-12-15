package com.gtooc.common.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GTOOCCommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue REQUESTER_TICK_FIX;
    public static final ForgeConfigSpec.IntValue MATRIX_CLEANROOM_REPLACEMENT_PERCENTAGE;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        REQUESTER_TICK_FIX = builder
                .comment("恢复 ME 请求器的 5-20 tick 轮询间隔，覆盖 GTOCore 的 100-200 tick 覆写。",
                        "默认开启；关闭后保持 GTOCore 的原始轮询间隔。")
                .define("requesterTickFix", true);
        MATRIX_CLEANROOM_REPLACEMENT_PERCENTAGE = builder
                .comment("矩阵超净间中其他合法外壳方块的最大占比。",
                        "使用整数百分比计算；默认值为 30。")
                .defineInRange("matrixCleanroomReplacementPercentage", 30, 0, 100);
        SPEC = builder.build();
    }

    public static int matrixCleanroomReplacementPercentage() {
        try {
            return MATRIX_CLEANROOM_REPLACEMENT_PERCENTAGE.get();
        } catch (IllegalStateException exception) {
            return 30;
        }
    }

    public static int minTickRate() {
        return requesterTickFixEnabled() ? 5 : 100;
    }

    public static int maxTickRate() {
        return requesterTickFixEnabled() ? 20 : 200;
    }

    private static boolean requesterTickFixEnabled() {
        try {
            return REQUESTER_TICK_FIX.get();
        } catch (IllegalStateException exception) {
            // 配置尚未加载时按默认开启处理。
            return true;
        }
    }

    private GTOOCCommonConfig() {}
}
