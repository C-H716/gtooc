package com.gtooc.client.mixin;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface AbstractContainerScreenAccessor {
    @Accessor("leftPos")
    int gtooc$getLeftPos();

    @Accessor("topPos")
    int gtooc$getTopPos();

    @Accessor("menu")
    AbstractContainerMenu gtooc$getMenu();
}
