package com.gtooc.compat.ae2;

import appeng.api.networking.security.IActionSource;
import appeng.api.storage.MEStorage;
import appeng.helpers.InterfaceLogicHost;
import appeng.util.ConfigInventory;
import org.jetbrains.annotations.Nullable;

public interface GtoocInterfaceInsertAccess {
    MEStorage gtooc$getInsertStorage();

    boolean gtooc$hasStockConfig();

    @Nullable
    MEStorage gtooc$getNetworkStorage();

    ConfigInventory gtooc$getLocalStorage();

    boolean gtooc$isInterfaceActive();

    InterfaceLogicHost gtooc$getInterfaceHost();

    IActionSource gtooc$getInterfaceRequestSource();

    boolean gtooc$isSameGridInterfaceRequest(IActionSource source);
}
