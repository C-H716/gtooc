package com.gtooc.client.mixin;

import com.gtooc.common.config.GTOOCConfig;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Player.class)
public abstract class PlayerFlyingSpeedMixin {
    @Inject(method = "getFlyingSpeed", at = @At("RETURN"), cancellable = true)
    private void gtooc$applyFlightSpeedPercent(CallbackInfoReturnable<Float> callbackInfo) {
        Player player = (Player) (Object) this;
        if (!player.getAbilities().flying || player.isPassenger()) {
            return;
        }
        callbackInfo.setReturnValue((float) (callbackInfo.getReturnValueF() * GTOOCConfig.flightSpeedMultiplier()));
    }
}
