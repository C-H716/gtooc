package com.gtooc.compat.ae2;

import appeng.api.config.Actionable;
import appeng.api.networking.security.IActionSource;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.MEStorage;
import net.minecraft.network.chat.Component;

/**
 * ME 接口的外部单向写入视图。接口未配置备货槽且处于活跃状态时优先写入网络存储，
 * 网络拒收、离线或已配置备货槽时回退到接口本地缓存槽。
 */
public final class InterfaceInsertStorage implements MEStorage {
    private final GtoocInterfaceInsertAccess logic;

    public InterfaceInsertStorage(GtoocInterfaceInsertAccess logic) {
        this.logic = logic;
    }

    @Override
    public boolean supportsKeyType(AEKeyType<?> type) {
        return true;
    }

    @Override
    public int operationTime() {
        MEStorage network = this.logic.gtooc$getNetworkStorage();
        if (!this.logic.gtooc$hasStockConfig() && this.logic.gtooc$isInterfaceActive() && network != null) {
            return network.operationTime() + 1;
        }
        return this.logic.gtooc$getLocalStorage().operationTime() + 2;
    }

    @Override
    public long insert(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || this.logic.gtooc$isSameGridInterfaceRequest(source)) {
            return 0;
        }
        long networkInserted = 0;
        if (!this.logic.gtooc$hasStockConfig() && this.logic.gtooc$isInterfaceActive()) {
            MEStorage network = this.logic.gtooc$getNetworkStorage();
            if (network != null) {
                networkInserted = network.insert(what, amount, mode, this.logic.gtooc$getInterfaceRequestSource());
            }
        }
        long remaining = amount - networkInserted;
        if (remaining > 0) {
            return networkInserted + this.logic.gtooc$getLocalStorage().insert(what, remaining, mode, source);
        }
        return networkInserted;
    }

    @Override
    public long extract(AEKey what, long amount, Actionable mode, IActionSource source) {
        if (amount <= 0 || mode != Actionable.SIMULATE) {
            return 0;
        }
        long total = 0;
        if (!this.logic.gtooc$hasStockConfig() && this.logic.gtooc$isInterfaceActive()) {
            MEStorage network = this.logic.gtooc$getNetworkStorage();
            if (network != null) {
                total = network.extract(what, amount, Actionable.SIMULATE, source);
            }
        }
        if (total < amount) {
            total += this.logic.gtooc$getLocalStorage().extract(what, amount - total, Actionable.SIMULATE, source);
        }
        return total;
    }

    @Override
    public Component getDescription() {
        return this.logic.gtooc$getInterfaceHost().getMainMenuIcon().getHoverName();
    }
}
