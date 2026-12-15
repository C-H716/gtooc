package com.gtooc.mixin.ae2;

import com.gtooc.compat.ae2.GtoocInterfaceInsertAccess;
import com.gtooc.compat.ae2.GtoocInterfaceInsertSupport;
import appeng.api.stacks.AEKeyType;
import appeng.api.storage.MEStorage;
import appeng.api.storage.StorageAccess;
import appeng.api.storage.StorageTargetResolver;
import appeng.helpers.InterfaceLogic;
import appeng.helpers.InterfaceLogicHost;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * dev33 的 AE2 GTO 在 StorageAccess.INSERT 下直接解析出 ME 接口的 NetworkStorage，网络无法接纳时不会回退到本地槽。
 * 此处在解析入口为 INSERT 访问提供带回退的接口写入视图；检测到上游已修复的版本时不介入。
 */
@Mixin(value = StorageTargetResolver.class, remap = false)
public abstract class StorageTargetResolverMixin {
    @Shadow
    private StorageTargetResolver.Tier tier;

    @Shadow
    private Object raw;

    @Inject(method = "resolve", at = @At("HEAD"), cancellable = true, require = 1)
    private void gtooc$resolveInterfaceInsert(
            @Nullable BlockEntity blockEntity,
            @Nullable Direction targetSide,
            AEKeyType<?> type,
            StorageAccess access,
            CallbackInfoReturnable<StorageTargetResolver.Tier> callbackInfo) {
        if (GtoocInterfaceInsertSupport.hasAccessAwareHost()
                || access != StorageAccess.INSERT
                || blockEntity == null
                || blockEntity.isRemoved()) {
            return;
        }
        InterfaceLogicHost interfaceHost = GtoocInterfaceInsertSupport.findInterfaceHost(blockEntity, targetSide);
        if (interfaceHost == null) {
            return;
        }
        InterfaceLogic logic = interfaceHost.getInterfaceLogic();
        if (!(logic instanceof GtoocInterfaceInsertAccess insertAccess)) {
            return;
        }
        MEStorage insertStorage = insertAccess.gtooc$getInsertStorage();
        this.tier = StorageTargetResolver.Tier.STORAGE;
        this.raw = insertStorage;
        callbackInfo.setReturnValue(StorageTargetResolver.Tier.STORAGE);
    }
}
