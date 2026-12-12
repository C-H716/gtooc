package com.gtooc.common.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class GTOOCCommonConfig {
    public static final ForgeConfigSpec SPEC;
    public static final ForgeConfigSpec.BooleanValue REQUESTER_TICK_FIX;

    static {
        ForgeConfigSpec.Builder builder = new ForgeConfigSpec.Builder();
        REQUESTER_TICK_FIX = builder
                .comment("恢复 ME 请求器的 5-20 tick 轮询间隔，覆盖 GTOCore 的 100-200 tick 覆写。",
                        "默认开启；关闭后保持 GTOCore 的原始轮询间隔。")
                .define("requesterTickFix", true);
        SPEC = builder.build();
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
