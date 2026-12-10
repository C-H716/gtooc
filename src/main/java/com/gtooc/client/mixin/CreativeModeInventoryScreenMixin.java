package com.gtooc.client.mixin;

import com.gtooc.client.CreativeTabSectionScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.CreativeModeTab;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collection;

@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeModeInventoryScreenMixin {
    @Inject(method = "selectTab", at = @At("TAIL"))
    private void gtooc$selectTab(CreativeModeTab tab, CallbackInfo callbackInfo) {
        CreativeTabSectionScreen.selectTab((CreativeModeInventoryScreen) (Object) this);
    }

    @ModifyVariable(
            method = "refreshCurrentTabContents(Ljava/util/Collection;)V",
            at = @At("HEAD"),
            argsOnly = true)
    private Collection<ItemStack> gtooc$insertSectionRows(Collection<ItemStack> items) {
        return CreativeTabSectionScreen.insertRows((CreativeModeInventoryScreen) (Object) this, items);
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void gtooc$renderSectionHeaders(
            GuiGraphics graphics,
            int mouseX,
            int mouseY,
            float partialTick,
            CallbackInfo callbackInfo) {
        CreativeTabSectionScreen.render((CreativeModeInventoryScreen) (Object) this, graphics);
    }
}
