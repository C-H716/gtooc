package com.gtooc.common.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GTOOCConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.IntValue FLIGHT_SPEED_PERCENT;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        FLIGHT_SPEED_PERCENT = builder
                .comment("飞行速度百分比修正。最终飞行速度取 GTOCore、GTOLib 及其他来源设定值的该百分比。",
                        "100 表示保持原速；50 表示减半；200 表示加倍。")
                .defineInRange("flightSpeedPercent", 100, 1, 1000);
        SPEC = builder.build();
    }

    public static double flightSpeedMultiplier() {
        return FLIGHT_SPEED_PERCENT.get() / 100.0D;
    }

    private GTOOCConfig() {
    }
}
