package com.gtooc.mixin.ae2;

import appeng.api.config.Actionable;
import appeng.api.stacks.AEKey;
import appeng.api.stacks.GenericStack;
import appeng.helpers.externalstorage.GenericStackInv;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * 修复 dev33 的 GenericStackInv 在已有存量且写入数量接近 Long.MAX_VALUE 时的加法溢出，
 * 避免超级箱等大容量来源写入 ME 接口本地缓存槽时返回 0。
 */
@Mixin(value = GenericStackInv.class, remap = false)
public abstract class GenericStackInvMixin {
    @Shadow
    public abstract boolean canInsert();

    @Shadow
    public abstract boolean isAllowed(AEKey what);

    @Shadow
    @Nullable
    public abstract AEKey getKey(int slot);

    @Shadow
    public abstract long getAmount(int slot);

    @Shadow
    public abstract long getMaxAmount(AEKey key);

    @Shadow
    public abstract void setStack(int slot, @Nullable GenericStack stack);

    @Inject(method = "insert(ILappeng/api/stacks/AEKey;JLappeng/api/config/Actionable;)J",
            at = @At("HEAD"),
            cancellable = true,
            require = 1)
    private void gtooc$avoidLongOverflow(
            int slot,
            AEKey what,
            long amount,
            Actionable mode,
            CallbackInfoReturnable<Long> callbackInfo) {
        if (amount <= 0 || !this.canInsert() || !this.isAllowed(what)) {
            return;
        }
        long currentAmount = this.getAmount(slot);
        if (currentAmount <= 0 || amount <= Long.MAX_VALUE - currentAmount) {
            return;
        }
        AEKey currentWhat = this.getKey(slot);
        if (currentWhat != null && currentWhat != what) {
            callbackInfo.setReturnValue(0L);
            return;
        }
        long toInsert = Math.min(amount, this.getMaxAmount(what) - currentAmount);
        if (toInsert <= 0) {
            callbackInfo.setReturnValue(0L);
            return;
        }
        if (mode == Actionable.MODULATE) {
            this.setStack(slot, new GenericStack(what, currentAmount + toInsert));
            callbackInfo.setReturnValue(this.getAmount(slot) - currentAmount);
            return;
        }
        callbackInfo.setReturnValue(toInsert);
    }
}
