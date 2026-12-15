package com.gtooc.mixin.ae2;

import com.gtooc.compat.ae2.GtoocInterfaceInsertAccess;
import com.gtooc.compat.ae2.InterfaceInsertStorage;
import appeng.api.networking.IManagedGridNode;
import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import appeng.helpers.InterfaceLogic;
import appeng.helpers.InterfaceLogicHost;
import appeng.util.ConfigInventory;
import java.util.OptionalInt;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;

/**
 * 为 ME 接口提供外部单向写入视图的访问入口，使 dev33 的 StorageAccess.INSERT 解析可在网络不可接纳时回退本地缓存槽。
 */
@Mixin(value = InterfaceLogic.class, remap = false)
public abstract class InterfaceLogicMixin implements GtoocInterfaceInsertAccess {
    @Shadow
    private boolean hasConfig;

    @Shadow
    @Nullable
    private MEStorage networkStorage;

    @Shadow
    @Final
    private ConfigInventory storage;

    @Shadow
    @Final
    protected InterfaceLogicHost host;

    @Shadow
    @Final
    protected IManagedGridNode mainNode;

    @Shadow
    @Final
    protected IActionSource interfaceRequestSource;

    @Unique
    private MEStorage gtooc$insertStorage;

    @Shadow
    protected abstract OptionalInt getRequestInterfacePriority(IActionSource source);

    @Shadow
    protected abstract boolean isSameGrid(IActionSource source);

    @Override
    public MEStorage gtooc$getInsertStorage() {
        if (this.gtooc$insertStorage == null) {
            this.gtooc$insertStorage = new InterfaceInsertStorage(this);
        }
        return this.gtooc$insertStorage;
    }

    @Override
    public boolean gtooc$hasStockConfig() {
        return this.hasConfig;
    }

    @Override
    @Nullable
    public MEStorage gtooc$getNetworkStorage() {
        return this.networkStorage;
    }

    @Override
    public ConfigInventory gtooc$getLocalStorage() {
        return this.storage;
    }

    @Override
    public boolean gtooc$isInterfaceActive() {
        return this.mainNode.isActive();
    }

    @Override
    public InterfaceLogicHost gtooc$getInterfaceHost() {
        return this.host;
    }

    @Override
    public IActionSource gtooc$getInterfaceRequestSource() {
        return this.interfaceRequestSource;
    }

    @Override
    public boolean gtooc$isSameGridInterfaceRequest(IActionSource source) {
        return this.getRequestInterfacePriority(source).isPresent() && this.isSameGrid(source);
    }
}
