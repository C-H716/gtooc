package com.gtooc.mixin.ae2;

import appeng.api.stacks.AEKeyType;
import appeng.api.storage.MEStorage;
import appeng.me.storage.NetworkStorage;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(value = NetworkStorage.class, remap = false)
public abstract class NetworkStorageMixin {
    @Shadow
    @Final
    private ReferenceOpenHashSet<MEStorage> networkLinks;

    @Redirect(method = "scanTypeMounts",
            at = @At(value = "INVOKE", target = "Lappeng/api/storage/MEStorage;supportsKeyType(Lappeng/api/stacks/AEKeyType;)Z"),
            require = 1)
    private boolean gtooc$includeNetworkLinks(MEStorage storage, AEKeyType<?> type) {
        // 类型检查沿网络回路重入时会返回 false。保留已登记的网络连接，由实际存取流程处理权限和循环。
        return networkLinks.contains(storage) || storage.supportsKeyType(type);
    }
}
