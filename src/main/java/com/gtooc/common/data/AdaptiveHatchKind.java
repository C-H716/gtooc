package com.gtooc.common.data;

import com.gregtechceu.gtceu.api.GTValues;
import com.gregtechceu.gtceu.api.item.MetaMachineItem;
import com.gregtechceu.gtceu.api.machine.MachineDefinition;
import com.gregtechceu.gtceu.api.machine.multiblock.PartAbility;
import com.gregtechceu.gtceu.utils.FormattingUtil;
import com.gtocore.common.block.BlockMap;
import com.gtocore.common.data.GTOMachines;
import com.gtooc.GtoocMod;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public enum AdaptiveHatchKind {
    PARALLEL("parallel", "Adaptive Parallel Hatch", hatchFront("gtceu", "parallel_hatch"), 64, 0),
    OVERCLOCK("overclock", "Adaptive Overclock Hatch",
            hatchFront("gtocore", "overclock_hatch/overclock_hatch_mk7"), 16, 2),
    THREAD("thread", "Adaptive Thread Hatch",
            hatchFront("gtocore", "thread_hatch/thread_hatch_mk7"), 16, 1),
    ACCELERATE("accelerate", "Adaptive Acceleration Hatch",
            hatchFront("gtocore", "accelerate_hatch/accelerate_hatch_mk14"), 16, 100),
    INTEGRAL_FRAMEWORK("integral_framework", "Adaptive Integral Framework",
            ResourceLocation.fromNamespaceAndPath("gtocore", "block/integral_framework_max"), 16, 0);

    private final String name;
    private final String displayName;
    private final ResourceLocation front;
    private final int templateCount;
    private final int fallback;
    private PartAbility ability;
    private MachineDefinition definition;

    AdaptiveHatchKind(String name, String displayName, ResourceLocation front, int templateCount, int fallback) {
        this.name = name;
        this.displayName = displayName;
        this.front = front;
        this.templateCount = templateCount;
        this.fallback = fallback;
    }

    public String id() {
        return this == INTEGRAL_FRAMEWORK ? "adaptive_integral_framework" : "adaptive_" + name + "_hatch";
    }

    public PartAbility resolveAbility() {
        if (this == INTEGRAL_FRAMEWORK) return null;
        if (this == PARALLEL) return PartAbility.PARALLEL_HATCH;
        String key = "gtocore.part_ability." + name + "_hatch";
        return PartAbility.getAll().stream()
                .filter(candidate -> candidate.getTranslationKey().equals(key))
                .findFirst()
                .orElseThrow(() -> new IllegalStateException("Missing dev33 part ability " + key));
    }

    public int templateTier(ItemStack stack) {
        if (this == INTEGRAL_FRAMEWORK) return integralFrameworkTier(stack);
        if (!(stack.getItem() instanceof MetaMachineItem item)) return -1;
        MachineDefinition candidate = item.getDefinition();
        boolean superParallelTemplate = this == PARALLEL && candidate == GTOOCMachines.superParallelHatchDefinition();
        if ((GtoocMod.MOD_ID.equals(candidate.getId().getNamespace()) && !superParallelTemplate)
                || !ability.isApplicable(candidate.get())) return -1;
        return candidate.getTier();
    }

    public long value(ItemStack template, int tier) {
        if (tier < 0 || template.getCount() < templateCount) return fallback;
        return switch (this) {
            case PARALLEL -> template.is(GTOMachines.INFINITE_PARALLEL_HATCH.asItem())
                    || template.getItem() instanceof MetaMachineItem item
                    && item.getDefinition().getId().getPath().equals("super_parallel_hatch")
                    ? Integer.MAX_VALUE : 64L << Math.clamp(tier - GTValues.IV, 0, GTValues.MAX - GTValues.IV);
            case OVERCLOCK -> Math.clamp(tier - GTValues.LuV, 2, GTValues.MAX - GTValues.LuV);
            case THREAD -> 1L << Math.clamp(tier - GTValues.LuV, 0, GTValues.MAX - GTValues.LuV);
            case ACCELERATE -> 52 - 2L * Math.clamp(tier, GTValues.ULV, GTValues.MAX);
            case INTEGRAL_FRAMEWORK -> Math.clamp((long) tier, GTValues.ULV, GTValues.MAX);
        };
    }

    public Component displayValue(long value) {
        if (this != INTEGRAL_FRAMEWORK) return Component.literal(FormattingUtil.formatNumbers(value));
        int tier = (int) Math.clamp(value, GTValues.ULV, GTValues.MAX);
        return Component.literal(GTValues.VN[tier]);
    }

    public String labelKey() {
        return "gtooc.adaptive_hatch." + name;
    }

    public Component label() {
        return Component.translatable(labelKey());
    }

    public String displayName() {
        return displayName;
    }

    public String kindName() {
        return name;
    }

    public static AdaptiveHatchKind byName(String name) {
        for (AdaptiveHatchKind kind : values()) {
            if (kind.name.equals(name)) return kind;
        }
        return null;
    }

    public ResourceLocation front() {
        return front;
    }

    public int templateCount() {
        return templateCount;
    }

    public int fallback() {
        return fallback;
    }

    public PartAbility ability() {
        return ability;
    }

    public MachineDefinition definition() {
        return definition;
    }

    void setAbility(PartAbility ability) {
        this.ability = ability;
    }

    void setDefinition(MachineDefinition definition) {
        this.definition = definition;
    }

    private static ResourceLocation hatchFront(String namespace, String path) {
        return ResourceLocation.fromNamespaceAndPath(namespace, "block/machines/" + path);
    }

    private static int integralFrameworkTier(ItemStack stack) {
        for (var entry : BlockMap.INTEGRALFRAMEWORKMAP.int2ObjectEntrySet()) {
            if (entry.getValue().get() instanceof Block block && stack.is(block.asItem())) {
                return entry.getIntKey();
            }
        }
        return -1;
    }
}
