package com.gtooc.compat.ae2;

import appeng.api.storage.MEStorageHost;
import appeng.api.storage.StorageAccess;
import appeng.blockentity.networking.CableBusBlockEntity;
import appeng.helpers.InterfaceLogic;
import appeng.helpers.InterfaceLogicHost;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;

public final class GtoocInterfaceInsertSupport {
    private static final boolean ACCESS_AWARE_HOST = detectAccessAwareHost();

    private GtoocInterfaceInsertSupport() {
    }

    public static boolean hasAccessAwareHost() {
        return ACCESS_AWARE_HOST;
    }

    @Nullable
    public static InterfaceLogicHost findInterfaceHost(BlockEntity blockEntity, @Nullable Direction targetSide) {
        if (blockEntity instanceof InterfaceLogicHost interfaceHost) {
            return interfaceHost;
        }
        if (targetSide != null
                && blockEntity instanceof CableBusBlockEntity cableBus
                && cableBus.getPart(targetSide) instanceof InterfaceLogicHost interfaceHost) {
            return interfaceHost;
        }
        return null;
    }

    /**
     * 检测 AE2 GTO 是否已包含单向写入优先入网与本地回退的上游实现，避免在已修复版本上重复接管解析。
     */
    private static boolean detectAccessAwareHost() {
        try {
            MEStorageHost.class.getMethod("getMEStorage", Direction.class, StorageAccess.class);
            return true;
        } catch (NoSuchMethodException ignored) {
        }
        try {
            InterfaceLogic.class.getMethod("getInsertInventory");
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }
}
