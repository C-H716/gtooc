package com.gtooc.ae2subnettest;

import appeng.api.config.AccessRestriction;
import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEFluidKey;
import appeng.api.stacks.AEItemKey;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.stacks.KeyCounter;
import appeng.api.storage.MEStorage;
import appeng.me.storage.NetworkStorage;
import appeng.me.storage.NullInventory;
import appeng.parts.storagebus.StorageBusPart.StorageBusInventory;
import appeng.util.prioritylist.PrecisePriorityList;
import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLLoadCompleteEvent;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.registries.ForgeRegistries;
import org.slf4j.Logger;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

@Mod(Ae2SubnetRegressionTest.MOD_ID)
@Mod.EventBusSubscriber(modid = Ae2SubnetRegressionTest.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public final class Ae2SubnetRegressionTest {
    public static final String MOD_ID = "gtooc_ae2_subnet_test";
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String LOG_PREFIX = "[AE2 subnet #2292]";
    private static final IActionSource SOURCE = IActionSource.empty();

    @SubscribeEvent
    public static void onLoadComplete(FMLLoadCompleteEvent event) {
        event.enqueueWork(Ae2SubnetRegressionTest::runTests);
    }

    private static void runTests() {
        var report = new ArrayList<String>();
        boolean items = runCase(report, "bidirectional item extraction", () ->
                checkBidirectionalExtraction(report, item("iron_ingot"), item("gold_ingot"), item("copper_ingot"), 64));
        boolean fluids = runCase(report, "bidirectional fluid extraction", () ->
                checkBidirectionalExtraction(report, fluid("water"), fluid("lava"), fluid("flowing_water"), 4_600));
        boolean shared = runCase(report, "shared subnet simulation", () -> checkSharedSubnet(report, item("iron_ingot")));
        report.add(items && fluids && shared ? "result=PASS" : "result=FAIL");
        var file = FMLPaths.GAMEDIR.get().resolve("logs/gtooc-ae2-subnet-test.log");
        try {
            Files.write(file, report);
        } catch (IOException error) {
            throw new UncheckedIOException("无法写入 AE2 子网回归测试结果 " + file, error);
        }
    }

    private static boolean runCase(List<String> report, String name, Runnable test) {
        try {
            test.run();
            report.add("PASS " + name);
            return true;
        } catch (RuntimeException | AssertionError | StackOverflowError error) {
            report.add("FAIL " + name + " " + error);
            LOGGER.error("{} FAIL {}", LOG_PREFIX, name, error);
            return false;
        }
    }

    private static void checkBidirectionalExtraction(List<String> report, AEKey allowed, AEKey blocked, AEKey childKey, long amount) {
        var main = new NetworkStorage();
        var child = new NetworkStorage();
        var mainStorage = new TestStorage(allowed, amount);
        main.mount(0, mainStorage);
        main.mount(0, new TestStorage(blocked, amount));
        child.mount(0, new TestStorage(childKey, amount));
        main.mount(10, readOnlyBus(child));
        child.mount(10, readOnlyBus(main, allowed));

        // 从主网发起类型查询，使子网的类型检查经过指向主网的回路。
        requireAmount("主网支持的类型", 1, main.supportsKeyType(allowed.getType()) ? 1 : 0);
        var visible = new KeyCounter();
        child.getAvailableStacks(visible);
        requireAmount("子网可见的主网库存", amount, visible.get(allowed));
        requireAmount("子网不可见的过滤项", 0, visible.get(blocked));
        requireAmount("主网模拟取出子网库存", amount, main.extract(childKey, amount, Actionable.SIMULATE, SOURCE));
        requireAmount("子网取出过滤项", 0, child.extract(blocked, amount, Actionable.MODULATE, SOURCE));
        requireAmount("子网向只读总线存入", 0, child.insert(allowed, 1, Actionable.MODULATE, SOURCE));

        long simulated = child.extract(allowed, amount, Actionable.SIMULATE, SOURCE);
        long before = mainStorage.amount;
        long extracted = child.extract(allowed, amount, Actionable.MODULATE, SOURCE);
        report.add("%s visible=%d simulated=%d extracted=%d remaining=%d".formatted(
                allowed.getType().getId(), visible.get(allowed), simulated, extracted, mainStorage.amount));
        requireAmount("模拟取出", amount, simulated);
        requireAmount("模拟取出后主网库存", amount, before);
        requireAmount("实际取出", amount, extracted);
        requireAmount("实际取出后主网库存", 0, mainStorage.amount);
        requireAmount("再次实际取出", 0, child.extract(allowed, amount, Actionable.MODULATE, SOURCE));
    }

    private static void checkSharedSubnet(List<String> report, AEKey key) {
        var main = new NetworkStorage();
        var child = new NetworkStorage();
        var leaf = new TestStorage(key, 64);
        main.mount(0, leaf);
        main.mount(10, readOnlyBus(child));
        child.mount(10, readOnlyBus(main, key));
        child.mount(20, readOnlyBus(main, key));

        requireAmount("主网支持的类型", 1, main.supportsKeyType(key.getType()) ? 1 : 0);
        var visible = new KeyCounter();
        child.getAvailableStacks(visible);
        long simulated = child.extract(key, 128, Actionable.SIMULATE, SOURCE);
        long before = leaf.amount;
        long extracted = child.extract(key, 128, Actionable.MODULATE, SOURCE);
        report.add("shared visible=%d simulated=%d extracted=%d remaining=%d".formatted(
                visible.get(key), simulated, extracted, leaf.amount));
        requireAmount("多条总线可见库存", 64, visible.get(key));
        requireAmount("多条总线模拟取出", 64, simulated);
        requireAmount("多条总线模拟后库存", 64, before);
        requireAmount("多条总线实际取出", 64, extracted);
        requireAmount("多条总线实际取出后库存", 0, leaf.amount);
    }

    private static StorageBusInventory readOnlyBus(NetworkStorage target, AEKey... allowed) {
        var bus = new StorageBusInventory(target);
        bus.setAccessRestriction(AccessRestriction.READ);
        if (allowed.length > 0) {
            var filter = new KeyCounter();
            for (var key : allowed) {
                filter.add(key, 1);
            }
            bus.setPartitionList(new PrecisePriorityList(filter));
            bus.setExtractFiltering(true, true);
        }
        return bus;
    }

    private static AEItemKey item(String id) {
        return Objects.requireNonNull(AEItemKey.of(Objects.requireNonNull(
                ForgeRegistries.ITEMS.getValue(new ResourceLocation("minecraft", id)))));
    }

    private static AEFluidKey fluid(String id) {
        return Objects.requireNonNull(AEFluidKey.of(Objects.requireNonNull(
                ForgeRegistries.FLUIDS.getValue(new ResourceLocation("minecraft", id)))));
    }

    private static void requireAmount(String step, long expected, long actual) {
        if (expected != actual) {
            throw new AssertionError(step + " expected=" + expected + " actual=" + actual);
        }
    }

    private static final class TestStorage implements MEStorage {
        private final AEKey key;
        private long amount;

        private TestStorage(AEKey key, long amount) {
            this.key = key;
            this.amount = amount;
        }

        @Override
        public boolean supportsKeyType(AEKeyType<?> type) {
            return key.getType() == type;
        }

        @Override
        public int operationTime() {
            return 0;
        }

        @Override
        public long insert(AEKey what, long requested, Actionable mode, IActionSource source) {
            if (what != key) {
                return 0;
            }
            if (mode == Actionable.MODULATE) {
                amount += requested;
            }
            return requested;
        }

        @Override
        public long extract(AEKey what, long requested, Actionable mode, IActionSource source) {
            if (what != key) {
                return 0;
            }
            long extracted = Math.min(amount, requested);
            if (mode == Actionable.MODULATE) {
                amount -= extracted;
            }
            return extracted;
        }

        @Override
        public void getAvailableStacks(KeyCounter out) {
            if (amount > 0) {
                out.add(key, amount);
            }
        }

        @Override
        public Component getDescription() {
            return NullInventory.INSTANCE.getDescription();
        }
    }
}
